package com.music.persistance;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.music.entity.Album;
import com.music.entity.Artist;
import com.music.entity.FullSongInfo;
import com.music.entity.Genre;
import com.music.entity.Playlist;
import com.music.entity.Song;

@Repository
public interface songRepo extends JpaRepository<Song, Long> {

    @Query("SELECT s FROM Song s WHERE s.songId = ?1")
    Song findSongById(long id);

    @Query("SELECT s FROM Song s WHERE LOWER(s.songName) LIKE LOWER(CONCAT('%', ?1, '%'))")
    List<Song> findSongByName(String name);

    @Query(value = """
            SELECT DISTINCT s.*
            FROM Song s
            INNER JOIN CreateSong cs ON s.songId = cs.songId
            INNER JOIN Artist a ON cs.artistId = a.artistId
            WHERE LOWER(a.artistName) LIKE LOWER(CONCAT('%', :authorName, '%'))
            """, nativeQuery = true)
    List<Song> findSongsByAuthorName(@Param("authorName") String authorName);

    @Modifying
    @Query("DELETE FROM Song s WHERE s.songId = ?1")
    void deleteSong(long id);

    // Song Has Genre
    
    @Query(value="SELECT g.* FROM Genre g INNER JOIN SongHasGenre sg ON g.genreId = sg.genreId INNER JOIN Song s ON sg.songId = s.songId WHERE sg.songId = ?1;", nativeQuery=true)
    List<Genre> getGenresOfSong(long songId);

    @Modifying
    @Query(value = "INSERT INTO SongHasGenre (genreId, songId) VALUES (?1, ?2)", nativeQuery=true)
    void addGenreToSong(long genreId, long songId);

    @Modifying 
    @Query(value = "DELETE FROM SongHasGenre sg WHERE sg.genreId = ?1 AND sg.songId = ?2", nativeQuery=true)
    void deleteGenreFromSong(long genreId, long songId);

    // Song On Album

    @Query(value="SELECT a.* FROM Album a INNER JOIN SongOnAlbum SOA ON a.albumId = SOA.albumId INNER JOIN Song s ON SOA.songId = s.songId WHERE SOA.songId = ?1;", nativeQuery=true)
    List<Album> getAlbumsWithSong(long songId);

    @Modifying
    @Query(value = "INSERT INTO SongOnAlbum (songId, albumId, trackNumber) SELECT ?2, ?1, COALESCE(MAX(trackNumber), 0) + 1 FROM SongOnAlbum WHERE albumId = ?1;", nativeQuery=true)
    void addAlbumToSong(long albumId, long songId);

    @Modifying 
    @Query(value = "DELETE FROM SongOnALbum SOA WHERE SOA.albumId = ?1 AND SOA.songId = ?2", nativeQuery=true)
    void deleteAlbumFromSong(long albumId, long songId);

    // CreateSong

    @Query(value="SELECT a.* FROM Artist a INNER JOIN CreateSong sha ON a.artistId = sha.artistId INNER JOIN Song s ON sha.songId = s.songId WHERE sha.songId = ?1;", nativeQuery=true)
    List<Artist> getArtistsOfSong(long songId);

    @Modifying
    @Query(value = "INSERT INTO CreateSong (artistId, songId) VALUES (?2, ?1)", nativeQuery=true)
    void addArtistToSong(long songId, long artistId);

    @Modifying 
    @Query(value = "DELETE FROM CreateSong cs WHERE cs.artistId = ?2 AND cs.songId = ?1", nativeQuery=true)
    void deleteSongFromArtist(long songId, long artistId);

    // PlaylistContainsSong

    @Query(value="SELECT p.* FROM Playlist p INNER JOIN PlaylistContainsSong pcs ON p.playlistId = pcs.playlistId INNER JOIN Song s ON pcs.songId = s.songId WHERE pcs.songId = ?1;", nativeQuery=true)
    List<Playlist> getPlaylistsContainingSong(long songId);

    @Modifying
    @Query(value = "INSERT INTO PlaylistContainsSong (playlistId, songId) VALUES (?1, ?2)", nativeQuery=true)
    void addPlaylistToSong(long playlistId, long songId);

    @Modifying 
    @Query(value = "DELETE FROM PlaylistContainsSong pcs WHERE pcs.songId = ?2 AND pcs.playlistId = ?1", nativeQuery=true)
    void deletePlaylistFromSong(long playlistId, long songId);
    
    @Query(value = """
    SELECT s.songId AS "songId",
           art.artistId AS "artistId",
           album.albumId AS "albumId",
           g.genreId AS "genreId",
           s.songName AS "songName",
           art.artistName AS "artistName",
           album.albumName AS "albumName",
           g.genreName AS "genreName",
           s.length AS "length",
           s.songReleaseDate AS "songReleaseDate",
           (
               SELECT COUNT(*)
               FROM ListensTo l
               WHERE l.songId = s.songId
           ) AS "listensCount"
    FROM Song s
    INNER JOIN CreateSong cs ON cs.songId = s.songId
    INNER JOIN Artist art ON art.artistId = cs.artistId
    INNER JOIN SongOnAlbum sa ON sa.songId = s.songId
    INNER JOIN Album album ON album.albumId = sa.albumId
    INNER JOIN SongHasGenre sg ON sg.songId = s.songId
    INNER JOIN Genre g ON g.genreId = sg.genreId
    WHERE
        (LOWER(?1) = 'song'
            AND LOWER(s.songName) LIKE LOWER(CONCAT('%', ?2, '%')))
        OR (LOWER(?1) = 'artist'
            AND LOWER(art.artistName) LIKE LOWER(CONCAT('%', ?2, '%')))
        OR (LOWER(?1) = 'album'
            AND LOWER(album.albumName) LIKE LOWER(CONCAT('%', ?2, '%')))
        OR (LOWER(?1) = 'genre'
            AND LOWER(g.genreName) LIKE LOWER(CONCAT('%', ?2, '%')))
    ORDER BY
        CASE WHEN LOWER(?3) = 'default' THEN s.songName END ASC,
        CASE WHEN LOWER(?3) = 'default' THEN art.artistName END ASC,
        CASE WHEN LOWER(?3) = 'song' AND UPPER(?4) = 'ASC' THEN s.songName END ASC,
        CASE WHEN LOWER(?3) = 'song' AND UPPER(?4) = 'DESC' THEN s.songName END DESC,
        CASE WHEN LOWER(?3) = 'artist' AND UPPER(?4) = 'ASC' THEN art.artistName END ASC,
        CASE WHEN LOWER(?3) = 'artist' AND UPPER(?4) = 'DESC' THEN art.artistName END DESC,
        CASE WHEN LOWER(?3) = 'genre' AND UPPER(?4) = 'ASC' THEN g.genreName END ASC,
        CASE WHEN LOWER(?3) = 'genre' AND UPPER(?4) = 'DESC' THEN g.genreName END DESC,
        CASE WHEN LOWER(?3) = 'releasedate' AND UPPER(?4) = 'ASC' THEN s.songReleaseDate END ASC,
        CASE WHEN LOWER(?3) = 'releasedate' AND UPPER(?4) = 'DESC' THEN s.songReleaseDate END DESC
    """, nativeQuery = true)
    List<FullSongInfo> getFullInfo(String searchType, String searchKeyword, String sortBy, String sortDirection);

    @Query(value="""
        SELECT distinct song.*, count(listensto.songid) AS listenCount
        FROM song LEFT JOIN listensto ON song.songid = listensto.songid
        where listensto.listendate > (CURRENT_DATE - INTERVAL '30 days')
        group by song.songid, song.songname, song.length, song.songreleasedate, listensto.userid, listensto.songid, listensto.listendate 
        order by listenCount DESC
        LIMIT 50
    """, nativeQuery=true)
    List<Song> getPopularSongs();
}
