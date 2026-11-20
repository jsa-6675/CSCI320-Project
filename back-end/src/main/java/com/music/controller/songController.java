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
import com.music.entity.FullSongInfo;
import com.music.entity.Genre;
import com.music.entity.Playlist;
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
    public Song addSong(@RequestBody Song song){
        return SongService.addSong(song);
    }

    @DeleteMapping("/{id}")
    public Song deleteSong(@PathVariable("id") long id){
        return SongService.deleteSong(id);
    }

    @GetMapping("/search/{name}")
    public List<Song> findSongByName(@PathVariable ("name") String name){
        return SongService.findSongByName(name);
    }

    @GetMapping("/search/author")
    public List<Song> findSongsByAuthorName(@RequestParam("name") String authorName){
        return SongService.findSongsByAuthorName(authorName);
    }

    @PutMapping
    public Song updateSong(@RequestBody Song song){
        return(SongService.updateSong(song));
    }

    // SongHasGenre

    @GetMapping("/genre/{id}")
    public List<Genre> getGenresOfSong(@PathVariable("id") Long id){
        return SongService.getGenreOfSong(id);
    }

    @PostMapping("/genre/add/{songId}/{genreId}")
    public Genre addGenreToSong(@PathVariable("songId") Long songId, @PathVariable("genreId")Long genreId){
        return SongService.addGenreToSong(genreId, songId);
    }

    @DeleteMapping("/genre/delete/{songId}/{genreId}")
    public Genre removeGenreFromSong(@PathVariable("songId") Long songId, @PathVariable("genreId")Long genreId){
        return SongService.removeGenreFromSong(genreId, songId);
    }

    // Song On Album

    @GetMapping("/album/{id}")
    public List<Album> getAlbumsOfSong(@PathVariable("id") Long id){
        return SongService.getAlbumsOfSong(id);
    }

    @PostMapping("/album/add/{songId}/{albumId}")
    public Album addAlbumToSong(@PathVariable("songId") Long songId, @PathVariable("albumId")Long albumId){
        return SongService.addAlbumToSong(albumId, songId);
    }

    @DeleteMapping("/album/delete/{songId}/{albumId}")
    public Album removeAlbumFromSong(@PathVariable("songId") Long songId, @PathVariable("albumId")Long albumId){
        return SongService.removeAlbumFromSong(albumId, songId);
    }

    // Create Song

    @GetMapping("/artist/{id}")
    public List<Artist> getArtistsOfSong(@PathVariable("id") Long id){
        return SongService.getArtistsOfSong(id);
    }

    @PostMapping("/artist/add/{songId}/{artistId}")
    public Artist addArtistToSong(@PathVariable("artistId") Long artistId, @PathVariable("songId")Long songId){
        return SongService.addArtistToSong(songId, artistId);
    }

    @DeleteMapping("/artist/delete/{songId}/{artistId}")
    public Artist removeArtistFromSong(@PathVariable("artistId") Long artistId, @PathVariable("songId")Long songId){
        return SongService.removeArtistFromSong(songId, artistId);
    }

    // playlist conatains song

    @GetMapping("/playlist/{id}")
    public List<Playlist> getPlaylistInSong(@PathVariable("id") Long id){
        return SongService.getPlayistsOfSong(id);
    }

    @PostMapping("/playlist/add/{songId}/{playlistId}")
    public Playlist addPlaylistToSong(@PathVariable("playlistId") Long playlistId, @PathVariable("songId")Long songId){
        return SongService.addPlaylistToSong(songId, playlistId);
    }

    @DeleteMapping("/playlist/delete/{songId}/{playlistId}")
    public Playlist removePlaylistToSong(@PathVariable("playlistId") Long playlistId, @PathVariable("songId")Long songId){
        return SongService.removePlaylistFromSong(songId, playlistId);
    }

    @GetMapping("/fullinfo")
    public List<FullSongInfo> getFullInfo(
        @RequestParam("searchType") String searchType,
        @RequestParam("searchKeyword") String searchKeyword,
        @RequestParam("sortBy") String sortBy,
        @RequestParam("sortDirection") String sortDirection
    ) {
        return SongService.getFullInfo(searchType, searchKeyword, sortBy, sortDirection);
    }
    
    @GetMapping("/popular")
    public List<Song> getPopularSongs(){
        return SongService.getPopularSongs();
    }
}
