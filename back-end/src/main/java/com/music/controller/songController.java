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

import com.music.entity.Genre;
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

    @GetMapping("/{id}")
    public Song getSong(@PathVariable("id") long id) {
        return SongService.getSong(id);
    }

    @PostMapping
    public Song addSong(@RequestBody  Song song){
        return SongService.addSong(song);
    }

    @DeleteMapping("/{id}")
    public Song deleteSong(@PathVariable("id") long id){
        return SongService.deleteSong(id);
    }

    @GetMapping("/search/{name}")
    public Song findSongByName(@PathVariable ("name") String name){
        return SongService.findSongByName(name);
    }

    @PutMapping
    public Song updateSong(@RequestBody Song song){
        return(SongService.updateSong(song));
    }

    // SongHasGenre

    @GetMapping("/genre/{id}")
    public List<Genre> getSongsInGenre(@PathVariable("id") Long id){
        return SongService.getGenreOfSong(id);
    }

    @PostMapping("/genre/add/{songId}/{genreId}")
    public Genre addGenreToSong(@PathVariable("songId") Long songId, @PathVariable("genreId")Long genreId){
        return SongService.addGenreToSong(genreId, songId);
    }

    @DeleteMapping("/genre/delete/{songId}/{genreId}")
    public Genre removeSongfromGenre(@PathVariable("songId") Long songId, @PathVariable("genreId")Long genreId){
        return SongService.removeGenreFromSong(genreId, songId);
    }
}
