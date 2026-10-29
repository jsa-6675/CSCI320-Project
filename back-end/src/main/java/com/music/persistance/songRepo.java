package com.music.persistance;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.music.entity.Genre;
import com.music.entity.Song;

@Repository
public interface songRepo extends JpaRepository<Song, Long> {

    @Query("SELECT s FROM Song s WHERE s.songId = ?1")
    Song findSongById(long id);

    @Query("SELECT s FROM Song s WHERE LOWER(s.songName) LIKE LOWER(CONCAT('%', ?1, '%'))")
    Song findSongByName(String name);

    @Modifying
    @Query("DELETE FROM Song s WHERE s.songId = ?1")
    void deleteSong(long id);

    // Song Has Genre
    
    // Genre Has Song
    @Query(value="SELECT g.* FROM Genre g INNER JOIN SongHasGenre sg ON g.genreId = sg.genreId INNER JOIN Song s ON sg.songId = s.songId WHERE sg.songId = ?1;", nativeQuery=true)
    List<Genre> getGenresOfSong(long songId);

    @Modifying
    @Query(value = "INSERT INTO SongHasGenre (genreId, songId) VALUES (?1, ?2)", nativeQuery=true)
    void addGenreToSong(long genreId, long songId);

    @Modifying 
    @Query(value = "DELETE FROM SongHasGenre sg WHERE sg.genreId = ?1 AND sg.songId = ?2", nativeQuery=true)
    void deleteGenreFromSong(long genreId, long songId);
}
