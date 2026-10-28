package com.music.persistance;
import com.music.entity.Artist;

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
}
