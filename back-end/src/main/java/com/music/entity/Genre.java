package com.music.entity;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "genre")
public class Genre {
    @Id 
    @GeneratedValue
    @JsonProperty("genreId")
    @Column(nullable = false, name = "genreid")
    private long genreId;

    @JsonProperty("genreName")
    @Column(nullable = false, name = "genrename")
    private String genreName;

    public Genre(){
    }

    public Genre(Long genreId, String genreName){
        this.genreId = genreId;
        this.genreName = genreName;
    }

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