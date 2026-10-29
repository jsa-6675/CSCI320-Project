package com.music.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "genre")
public class Genre {
    @Id 
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    @Column(nullable = false, name = "genreid")
    private long genreId;

    @Column(nullable = false, name = "genrename")
    private String genreName;

    public Genre(){
    }

    public Genre(Long genreId, String genreName){
        this.genreId = genreId;
        this.genreName = genreName;
    }

    public Genre( String genreName){
        this.genreName = genreName;
    }

    // Main Table stuff

    public Long getGenreId(){
        return genreId;
    }

    public String getGenreName(){
        return genreName;
    }

    public void setGenreName(String genreName){
        this.genreName = genreName;
    }
}