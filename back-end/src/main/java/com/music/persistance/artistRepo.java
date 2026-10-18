package com.music.persistance;
import com.music.entity.Artist;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface artistRepo extends JpaRepository<Artist, Long>{
    @Query("SELECT a FROM Artist a")
    List<Artist> findArtists();
}
