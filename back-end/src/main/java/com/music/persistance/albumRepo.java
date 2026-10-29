package com.music.persistance;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.music.entity.Album;

@Repository
public interface albumRepo extends JpaRepository<Album, Long>{

    @Query("SELECT a FROM Album a WHERE a.albumId = ?1")
    Album findAlbumById(long id);

    @Query("SELECT a FROM Album a WHERE LOWER(a.albumName) LIKE LOWER(CONCAT('%', ?1, '%'))")
    List<Album> findAlbumByName(String name);

    @Modifying
    @Query("DELETE FROM Album a WHERE a.albumId = ?1")
    void deleteAlbum(long id);

}
