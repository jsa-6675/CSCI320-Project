package com.music.persistance;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.music.entity.Album;
import com.music.entity.Artist;
import com.music.entity.Genre;
import com.music.entity.Song;

@Repository
public interface albumRepo extends JpaRepository<Album, Long>{

    @Query("SELECT a FROM Album a WHERE a.albumId = ?1")
    Album findAlbumById(long id);

    @Query("SELECT a FROM Album a WHERE LOWER(a.albumName) LIKE LOWER(CONCAT('%', ?1, '%'))")
    List<Album> findAlbumByName(String name);

    @Modifying
    @Query("DELETE FROM Album a WHERE a.albumId = ?1")
    void deleteAlbum(long id);

    // Album has Genre

    @Query(value="SELECT g.* FROM Genre g INNER JOIN AlbumHasGenre ag ON g.genreId = ag.genreId INNER JOIN Album a ON ag.albumId = a.albumId WHERE ag.albumId = ?1;", nativeQuery=true)
    List<Genre> getGenresOfAlbum(long songId);

    @Modifying
    @Query(value = "INSERT INTO AlbumHasGenre (genreId, albumId) VALUES (?1, ?2)", nativeQuery=true)
    void addGenreToAlbum(long genreId, long albumId);

    @Modifying 
    @Query(value = "DELETE FROM AlbumHasGenre ag WHERE ag.genreId = ?1 AND ag.albumId = ?2", nativeQuery=true)
    void deleteGenreFromAlbum(long genreId, long albumId);

    // Song On Album

    @Query(value="SELECT s.* FROM Song s INNER JOIN SongOnAlbum SOA ON s.songId = SOA.songId INNER JOIN Album a ON SOA.albumId = a.albumId WHERE SOA.albumId = ?1;", nativeQuery=true)
    List<Song> getSongsOnAlbum(long albumId);

    @Modifying
    @Query(value = "INSERT INTO SongOnAlbum (songId, albumId, trackNumber) SELECT ?2, ?1, COALESCE(MAX(trackNumber), 0) + 1 FROM SongOnAlbum WHERE albumId = ?1;", nativeQuery=true)
    void addSongToAlbum(long albumId, long songId);

    @Modifying 
    @Query(value = "DELETE FROM SongOnALbum SOA WHERE SOA.albumId = ?1 AND SOA.songId = ?2", nativeQuery=true)
    void deleteSongFromAlbum(long albumId, long songId);

    // Authors Album
    @Query(value="SELECT ar.* FROM Artist ar INNER JOIN AuthorsAlbum aa ON ar.artistId = aa.artistId INNER JOIN Album al ON aa.albumId = al.albumId WHERE aa.albumId = ?1;", nativeQuery=true)
    List<Artist> getArtistsOfAlbum(long albumId);

    @Modifying
    @Query(value = "INSERT INTO AuthorsAlbum (albumId, artistId) VALUES (?1, ?2)", nativeQuery=true)
    void addArtistToAlbum(long albumId, long artistId);

    @Modifying 
    @Query(value = "DELETE FROM AuthorsAlbum aa WHERE aa.artistId = ?2 AND aa.albumId = ?1", nativeQuery=true)
    void deleteArtistFromAlbum(long albumId, long artistId);

}
