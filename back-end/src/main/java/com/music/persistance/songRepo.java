package com.music.persistance;

import com.music.entity.Song;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface songRepo extends JpaRepository<Song, Long> {

    @Query("SELECT s FROM Song s WHERE s.songId = ?1")
    Song findSongById(long id);

    @Query("SELECT s FROM Song s WHERE s.songName = ?1")
    Song findSongByName(String name);

    @Modifying
    @Query("DELETE FROM Song s WHERE s.songId = ?1")
    void deleteSong(long id);

    
}
