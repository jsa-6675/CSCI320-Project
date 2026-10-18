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
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(nullable=false, name="artistid")
    long artistID;
    
    @Column(nullable=false, name="artistname")
    String artistName;

    public Artist(long artistID, String artistName){
        this.artistID = artistID;
        this.artistName = artistName;
    }
    
    public Artist(String artistName){
        this.artistName = artistName;
    }

    public Artist(){

    }

    public long getID() { return this.artistID; }
    public String getArtistName() { return this.artistName; }
}
