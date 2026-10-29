package com.music.persistance;
import com.music.entity.Artist;
import com.music.entity.Song;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface artistRepo extends JpaRepository<Artist, Long>{
    @Query("SELECT a FROM Artist a WHERE a.artistId = ?1")
    Optional<Artist> findArtistById(long id);

    @Query("SELECT a FROM Artist a WHERE LOWER(a.artistName) LIKE LOWER(CONCAT('%', ?1, '%'))")
    List<Artist> findArtistsWithName(String name);
    
    @Query("SELECT a FROM Artist a WHERE a.artistName = ?1")
    Optional<Artist> findArtistByName(String name);

    @Modifying
    @Query("DELETE FROM Artist a WHERE a.artistId = ?1")
    void deleteArtist(long id);

    // Artist Has Songs
    @Query(value="SELECT s.* FROM Song s INNER JOIN CreateSong sha ON s.songId = sha.songId INNER JOIN Artist a ON sha.artistId = a.artistId WHERE sha.artistId = ?1;", nativeQuery=true)
    List<Song> getSongsOfArtist(long artistId);

    //TODO: Add getAlbumsOfArtist once Album is implemented
}
