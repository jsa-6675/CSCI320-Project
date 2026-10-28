package com.music.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.music.entity.Genre;
import com.music.entity.Song;
import com.music.service.genreService;

@RestController 
@RequestMapping("/genre")
public class genreController {
    private final genreService genreService;

    @Autowired 
    public genreController(genreService genreService){
        this.genreService = genreService;
    }

    @GetMapping 
    public List<Genre> getGenres(){
        return genreService.getGenres();
    }

    @GetMapping("/{id}")
    public Genre getGenre(@PathVariable ("id") long id){
        return genreService.getGenre(id);
    }

    @PostMapping
    public Genre addGenre(@RequestBody Genre genre){
        if(genre.getGenreName().isEmpty() || genre.getGenreName().isBlank()){
            throw new IllegalStateException("Genre name not found");
        }
        return genreService.addGenre(genre);
    }

    @DeleteMapping("/{id}")
    public Genre deleteGenre(@PathVariable("id") long id){
        return genreService.deleteGenre(id);
    } 

    @GetMapping("/search/{name}")
    public Genre searchGenre(@PathVariable("name") String name){
        return genreService.searchGenre(name);
    }

    @GetMapping("/songs/{id}")
    public List<Song> getSongsInGenre(@PathVariable("id") Long id){
        return genreService.getSongOfGenre(id);
    }

}
