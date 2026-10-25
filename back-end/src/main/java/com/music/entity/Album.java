package com.music.entity;
//im gonna try and do this later (logan)

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "album") 
public class Album {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(nullable = false, name = "albumid")
    private Long albumId;

    @Column(nullable = false, name = "albumname")
    private String albumName;

    @Column(nullable = false, name = "albumreleasedate")
    private String albumReleaseDate;

    public Album() {
    }

    public Album(Long albumId, String albumName, String albumReleaseDate) {
        this.albumId = albumId;
        this.albumName = albumName;
        this.albumReleaseDate = albumReleaseDate;
    }

    public Long getAlbumId() {
        return albumId;
    }

    public String getAlbumName() {
        return albumName;
    }

    public String getAlbumReleaseDate() {
        return albumReleaseDate;
    }

}
