package com.music.persistance;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.music.entity.Album;
import com.music.entity.Genre;
import com.music.entity.Song;

@Repository 
public interface genreRepo extends JpaRepository<Genre,Long>{
    
    // Main Genre

    @Query("SELECT g FROM Genre g WHERE g.genreId = ?1")
    Genre findGenreById(long id);

    @Query("SELECT g FROM Genre g WHERE LOWER(g.genreName) LIKE LOWER(CONCAT('%', ?1, '%'))")
    List<Genre> findGenreByName(String name);

    @Modifying 
    @Query("DELETE FROM Genre g WHERE g.genreId = ?1")
    void deleteGenre(long genreId);   

    // Genre Has Song
    @Query(value="SELECT s.* FROM Song s INNER JOIN SongHasGenre sg ON s.songId = sg.songId INNER JOIN Genre g ON sg.genreId = g.genreId WHERE sg.genreId = ?1;", nativeQuery=true)
    List<Song> getSongsInGenre(long genreId);

    @Modifying
    @Query(value = "INSERT INTO SongHasGenre (genreId, songId) VALUES (?1, ?2)", nativeQuery=true)
    void addSongToGenre(long genreId, long songId);

    @Modifying 
    @Query(value = "DELETE FROM SongHasGenre sg WHERE sg.genreId = ?1 AND sg.songId = ?2", nativeQuery=true)
    void deleteSongFromGenre(long genreId, long songId);

    // Genre Has Album

    @Query(value="SELECT a.* FROM Album a INNER JOIN AlbumHasGenre ag ON a.albumId = ag.albumId INNER JOIN Genre g ON ag.genreId = g.genreId WHERE ag.genreId = ?1;", nativeQuery=true)
    List<Album> getAlbumsInGenre(long albumId);

    @Modifying
    @Query(value = "INSERT INTO AlbumHasGenre (genreId, albumId) VALUES (?1, ?2)", nativeQuery=true)
    void addAlbumToGenre(long genreId, long albumId);

    @Modifying 
    @Query(value = "DELETE FROM AlbumHasGenre ag WHERE ag.genreId = ?1 AND ag.albumId = ?2", nativeQuery=true)
    void deleteAlbumFromGenre(long genreId, long albumId);

    @Modifying 
    @Query(value="""
        SELECT g.*
        FROM Genre g
        INNER JOIN songhasgenre shg ON g.genreid = shg.genreid
        INNER JOIN listensto lt ON lt.songid = shg.songid
        WHERE EXTRACT(MONTH FROM lt.listendate) = EXTRACT(MONTH FROM CURRENT_DATE)
        GROUP BY g.genreid
        ORDER BY COUNT(lt.songid) DESC
        LIMIT 10
        """, nativeQuery=true)
    List<Genre> getPopularGenres();
}
