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
import com.music.entity.Artist;
import com.music.entity.Genre;
import com.music.entity.Song;
import com.music.service.AlbumService;

@RestController 
@RequestMapping("/album")
public class AlbumController {
    private final AlbumService albumService;

    @Autowired 
    public AlbumController(AlbumService albumService){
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

    // Album Has Genre
    @GetMapping("/genre/{id}")
    public List<Genre> getAlbumsInGenre(@PathVariable("id") Long id){
        return albumService.getGenreOfAlbum(id);
    }

    @PostMapping("/genre/add/{albumId}/{genreId}")
    public Genre addGenreToAlbum(@PathVariable("albumId") Long albumId, @PathVariable("genreId")Long genreId){
        return albumService.addGenreToAlbum(genreId, albumId);
    }

    @DeleteMapping("/genre/delete/{albumId}/{genreId}")
    public Genre removeGenrefromAlbum(@PathVariable("albumId") Long albumId, @PathVariable("genreId")Long genreId){
        return albumService.removeGenreFromAlbum(genreId, albumId);
    }

    // Song On Album

    @GetMapping("/song/{id}")
    public List<Song> getSongsOnAlbum(@PathVariable("id") Long id){
        return albumService.getSongsOnALbum(id);
    }

    @PostMapping("/song/add/{albumId}/{songId}")
    public Song addSongToAlbum(@PathVariable("songId") Long songId, @PathVariable("albumId")Long albumId){
        return albumService.addSongsToAlbum(albumId, songId);
    }

    @DeleteMapping("/song/delete/{albumId}/{songId}")
    public Song removeSongFromAlbum(@PathVariable("songId") Long songId, @PathVariable("albumId")Long albumId){
        return albumService.removeSongFromAlbum(albumId, songId);
    }

    // Authors Albums

    @GetMapping("/artist/{id}")
    public List<Artist> getArtistsOnAlbum(@PathVariable("id") Long id){
        return albumService.getArtistsOfALbum(id);
    }

    @PostMapping("/artist/add/{albumId}/{artistId}")
    public Artist addArtistToAlbum(@PathVariable("artistId") Long artistId, @PathVariable("albumId")Long albumId){
        return albumService.addArtistToAlbum(albumId, artistId);
    }

    @DeleteMapping("/artist/delete/{albumId}/{artistId}")
    public Artist removeArtistFromAlbum(@PathVariable("artistId") Long artistId, @PathVariable("albumId")Long albumId){
        return albumService.removeArtistFromAlbum(albumId, artistId);
    }
}

 