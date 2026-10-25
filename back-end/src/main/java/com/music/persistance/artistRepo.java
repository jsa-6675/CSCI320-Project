package com.music.persistance;
import com.music.entity.Artist;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface artistRepo extends JpaRepository<Artist, Long>{
    @Query("SELECT a FROM Artist a")
    List<Artist> findArtists();

    @Query("Select a FROM Artist a WHERE a.artistID = ?1")
    Artist findArtistByID(long id);

    @Query("Select a FROM Artist a WHERE a.artistName = ?1")
    Artist findArtistByName(String name);

    @Modifying 
    @Query("DELETE FROM Artist a WHERE a.artistID = ?1")
    Artist deleteArtist(long id);
}
