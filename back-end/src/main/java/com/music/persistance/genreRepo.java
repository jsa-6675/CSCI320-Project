package com.music.persistance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.music.entity.Genre;

@Repository 
public interface genreRepo extends JpaRepository<Genre,Long>{
    
    @Query("SELECT g FROM Genre g WHERE g.genreId = ?1")
    Genre findGenreById(long id);

    @Query("SELECT g FROM Genre g WHERE g.genreName = ?1")
    Genre findGenreByName(String name);

    @Modifying 
    @Query("DELETE FROM Genre g WHERE g.genreId = ?1")
    void deleteGenre(long genreId);       
}
