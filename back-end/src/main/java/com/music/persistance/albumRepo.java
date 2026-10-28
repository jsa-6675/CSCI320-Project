package com.music.persistance;

import com.music.entity.Album;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface albumRepo extends JpaRepository<Album, Long> {

    @Query("SELECT a FROM Album a WHERE a.albumId = ?1")
    Album findAlbumById(long id);

    @Query("SELECT a FROM Album a WHERE a.albumName = ?1")
    Album findAlbumByName(String name);

    @Modifying
    @Query("DELETE FROM Album a WHERE a.albumId = ?1")
    void deleteAlbum(long id);

    
}
