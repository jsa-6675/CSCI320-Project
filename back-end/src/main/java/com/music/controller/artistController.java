package com.music.controller;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import com.music.entity.Artist;
import com.music.entity.Song;
import com.music.service.artistService;



@RestController
@RequestMapping (path = "/artist")
public class artistController {
    private final artistService artistService;
    
    @Autowired
    public artistController(artistService artistService) {
        this.artistService = artistService;
    }

    @GetMapping
    public List<Artist> getArtist() {
        return artistService.getArtists();
    }

    @GetMapping("/{id}")
    public Optional<Artist> getArtist(@PathVariable("id") long id) {
        return artistService.getArtist(id);
    }

    @PostMapping
    public Artist addArtist(@RequestBody Artist artist){
        return artistService.addArtist(artist);
    }

    @DeleteMapping("/{id}")
    public Optional<Artist> deleteArtist(@PathVariable("id") long id){
        return artistService.deleteArtist(id);
    }

    @GetMapping("/search")
    public List<Artist> findArtistByName(@RequestParam("name") String name){
        return artistService.findArtistByName(name);
    }

    @PutMapping
    public Artist updateArtist(@RequestBody Artist artist){
        return(artistService.updateArtist(artist));
    }

    @GetMapping("/song/{id}")
    public List<Song> getSongsOfArtist(@PathVariable("id") Long id){
        return artistService.getSongOfArtist(id);
    }
}