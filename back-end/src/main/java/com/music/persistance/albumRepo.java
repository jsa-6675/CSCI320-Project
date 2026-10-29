package com.music.persistance;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.music.entity.Album;
import com.music.entity.Genre;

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

}
