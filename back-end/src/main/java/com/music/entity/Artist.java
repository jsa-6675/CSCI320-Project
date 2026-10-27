package com.music.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity 
@Table(name="artist")
public class Artist {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable=false, name="artistid")
    Long artistId;
    
    @Column(nullable=false, name="artistname")
    String artistName;

    public Artist(Long artistID, String artistName){
        this.artistId = artistID;
        this.artistName = artistName;
    }

    public Artist(){

    }

    public Long getID() { return this.artistId; }
    public String getArtistName() { return this.artistName; }

    public void setArtistName(String name){ this.artistName = name; }
    public void setID(Long id) { this.artistId = id; }
}
