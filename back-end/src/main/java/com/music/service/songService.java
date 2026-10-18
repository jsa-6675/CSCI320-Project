package com.music.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
}
