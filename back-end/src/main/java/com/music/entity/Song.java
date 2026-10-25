package com.music.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "song")
public class Song {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false, name = "songid")
    private Long songId;
    
    @Column(nullable = false, name = "songname")
    private String songName;

    @Column(nullable = false, name = "length")
    private LocalTime length;

    @Column(nullable = false, name = "songreleasedate")
    private LocalDate songReleaseDate;

    public Song() {
    }

    public Song(Long songId, String songName, LocalTime length,
                LocalDate songReleaseDate) {
        this.songId = songId;
        this.songName = songName;
        this.length = length;
        this.songReleaseDate = songReleaseDate;
    }

    public Long getSongId() {
        return songId;
    }

    public String getSongName() {
        return songName;
    }

    public LocalTime getLength() {
        return length;
    }

    public LocalDate getSongReleaseDate() {
        return songReleaseDate;
    }

    public void setSongName(String songName){
        this.songName = songName;
    }

    public void setLength(LocalTime length){
        this.length = length;
    }

    public void setSongReleaseDate(LocalDate songReleaseDate){
        this.songReleaseDate = songReleaseDate;
    }
}
