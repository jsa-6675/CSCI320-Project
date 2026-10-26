package com.music.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.music.entity.Song;
import com.music.persistance.songRepo;

@Service
public class songService {
    private final songRepo songRepo;

    @Autowired
    public songService(songRepo songRepo) {
        this.songRepo = songRepo;
    }

    public List<Song> getSongs() {
        return songRepo.findAll();
    }

    public Song getSong(long id){
        return songRepo.findSongById(id);
    }

    @Transactional
    public Song deleteSong(Long id){
        Song song = songRepo.findSongById(id);
        if(song == null){
            throw new IllegalStateException("song not found: "+ id);
        }
        songRepo.deleteSong(id);
        return song;
    }

    public Song addSong(Song song){
        return songRepo.save(song);
    }

    public Song findSongByName(String name){
        return songRepo.findSongByName(name);
    }

    public Song updateSong(Song song){
        return songRepo.save(song);
    }
}
