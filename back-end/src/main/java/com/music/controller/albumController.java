package com.music.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.music.entity.Album;
import com.music.service.albumService;

@RestController 
@RequestMapping("/album")
public class albumController {
    private final albumService albumService;

    @Autowired 
    public albumController(albumService albumService){
        this.albumService = albumService;
    }

    @GetMapping
    public List<Album> getAlbums() {
        return albumService.getAll();
    }

    @GetMapping("/{id}")
    public Album getAlbum(@PathVariable("id") long id) {
        return albumService.getAlbum(id);
    }

    @PostMapping
    public Album addAlbum(@RequestBody Album album){
        return albumService.addAlbum(album);
    }

    @DeleteMapping("/{id}")
    public Album deleteAlbum(@PathVariable("id") long id){
        return albumService.deleteALbum(id);
    }

    @GetMapping("/search")
    public List<Album> findSongByName(@RequestParam("name") String name){
        return albumService.findAlbumByName(name);
    }

    @PutMapping
    public Album updateSong(@RequestBody Album album){
        return(albumService.updateAlbum(album));
    }

}

 