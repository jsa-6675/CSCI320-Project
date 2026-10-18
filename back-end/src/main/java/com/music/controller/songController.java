package com.music.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;

import com.music.entity.Song;
import com.music.service.songService;

@RestController
@RequestMapping("/song")
public class songController {
    private final songService SongService;

    @Autowired
    public songController(songService SongService) {
        this.SongService = SongService;
    }

    @GetMapping
    public List<Song> getSongs() {
        return SongService.getSongs();
    }
}
