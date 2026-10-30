package com.music.controller;

import java.util.Optional;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.beans.factory.annotation.Autowired;

import com.music.entity.Album;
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

    // Authors Albums

    @GetMapping("/album/{id}")
    public List<Album> getAlbumsOfArtist(@PathVariable("id") Long id){
        return artistService.getAlbumsOfArtist(id);
    }

    @PostMapping("/album/add/{artistId}/{albumId}")
    public Album addAlbumToArtist(@PathVariable("artistId") Long artistId, @PathVariable("albumId")Long albumId){
        return artistService.addAlbumToArtist(albumId, artistId);
    }

    @DeleteMapping("/album/delete/{artistId}/{albumId}")
    public Album removeAlbumfromArtist(@PathVariable("artistId") Long artistId, @PathVariable("albumId")Long albumId){
        return artistService.removeAlbumFromArtist(albumId, artistId);
    }

    // Create Song

    @GetMapping("/song/{id}")
    public List<Song> getSongsOfArtist(@PathVariable("id") Long id){
        return artistService.getSongsByArtist(id);
    }

    @PostMapping("/song/add/{artistId}/{songId}")
    public Song addSongToArtist(@PathVariable("artistId") Long artistId, @PathVariable("songId")Long songId){
        return artistService.addSongToArtist(songId, artistId);
    }

    @DeleteMapping("/song/delete/{artistId}/{songId}")
    public Song removeSongfromArtist(@PathVariable("artistId") Long artistId, @PathVariable("songId")Long songId){
        return artistService.removeSongFronmArtist(songId, artistId);
    }

}