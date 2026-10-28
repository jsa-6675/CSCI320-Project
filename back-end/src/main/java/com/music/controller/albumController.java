package com.music.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.music.entity.Album;
import com.music.service.albumService;

@RestController 
@RequestMapping("/album")
public class albumController {
   private albumService albumService;

    public albumController(albumService albumService){
        this.albumService = albumService;
    }

    @GetMapping 
    public List<Album> getAlbums() {
        return albumService.getAlbums();
    }

    @GetMapping("/{id}")
    public Album getAlbum(@PathVariable("id") long id){
        return albumService.getAlbum(id);
    }

    @DeleteMapping("/{id}")
    public Album deleteAlbum(@PathVariable("id") long id){
        return albumService.deleteAlbum(id);
    }

    @PostMapping
    public Album addAlbum(@RequestBody Album album){
        return albumService.addAlbum(album);
    }

    @GetMapping("/name/{name}")
    public Album findAlbumByName(@PathVariable("name") String name){
        return albumService.findAlbumByName(name);
    }

    @PutMapping
    public Album updateAlbum(@RequestBody Album album){
        return(albumService.updateAlbum(album));
    }

}

 