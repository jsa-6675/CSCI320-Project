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

    @PutMapping
    public Genre updateGenre(@RequestBody Genre genre){
        return(genreService.updateGenre(genre));
    }

    @GetMapping("/search")
    public List<Genre> searchGenre(@RequestParam("name") String name){
        return genreService.searchGenre(name);
    }

    // SongHasGenre

    @GetMapping("/song/{id}")
    public List<Song> getSongsInGenre(@PathVariable("id") Long id){
        return genreService.getSongOfGenre(id);
    }

    @PostMapping("/song/add/{genreId}/{songId}")
    public Song addSongToGenre(@PathVariable("genreId") Long genreId, @PathVariable("songId")Long songId){
        return genreService.addSongToGenre(genreId, songId);
    }

    @DeleteMapping("/song/delete/{genreId}/{songId}")
    public Song removeSongfromGenre(@PathVariable("genreId") Long genreId, @PathVariable("songId")Long songId){
        return genreService.removeSongFromGenre(genreId, songId);
    }

    // AlbumHasGenre

    @GetMapping("/album/{id}")
    public List<Album> getAlbumsInGenre(@PathVariable("id") Long id){
        return genreService.getAlbumOfGenre(id);
    }

    @PostMapping("/album/add/{genreId}/{albumId}")
    public Album addAlbumToGenre(@PathVariable("genreId") Long genreId, @PathVariable("albumId")Long albumId){
        return genreService.addAlbumToGenre(genreId, albumId);
    }

    @DeleteMapping("/album/delete/{genreId}/{albumId}")
    public Album removeAlbumfromGenre(@PathVariable("genreId") Long genreId, @PathVariable("albumId")Long albumId){
        return genreService.removeAlbumFromGenre(genreId, albumId);
    }

    @GetMapping("/popular")
    public List<Genre> getPopularGenres(){
        return genreService.getPopularGenre();
    }

}
