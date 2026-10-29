package com.music.entity;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
@Entity
@Table(name = "playlist")
public class Playlist{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false, name = "playlistid")
    private Long playlistId;

    @Column(nullable = false, name  = "userid")
    private Long userId;

    @Column(nullable = false, name = "playlistname")
    private String playlistName;

    public Playlist() {}

    public Playlist(Long playlistId, Long userId, String playlistName){
        this.playlistId = playlistId;
        this.userId = userId;
        this.playlistName = playlistName;
    }

    public Playlist(String playlistName, Long userId){
        this.playlistName = playlistName;
        this.userId = userId;
    }

    public Long getPlaylistId() {
        return playlistId;
    }

    public String getPlaylistName() {
        return playlistName;
    }

    public Long getUserId(){
        return userId;
    }

   
}
    
