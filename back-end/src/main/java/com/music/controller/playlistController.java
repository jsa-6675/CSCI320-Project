package com.music.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;

import com.music.service.PlaylistService;
import java.util.List;
import com.music.entity.Playlist;
import com.music.entity.Song;
import com.music.service.UserService;


@RestController 
@RequestMapping("/playlist")
public class PlaylistController{
    private final PlaylistService playlistService;


    @Autowired
    public PlaylistController(PlaylistService playlistService, UserService userService){
        this.playlistService = playlistService;
    }

    @GetMapping
    public List<Playlist> getPlaylists(){
        return playlistService.getPlaylists();
    }

    @GetMapping("/{id}")
    public Playlist getPlaylist(@PathVariable("id") long id){
        return playlistService.findPlaylistById(id);
    }

    @GetMapping("/search/{name}")
    public Playlist findPlaylistByName(@PathVariable("name") String name){
            return playlistService.findPlaylistbyName(name);
    }

    @DeleteMapping("/{id}")
    public Playlist deletePlaylist(@PathVariable("id") long id){
        return playlistService.deltePlaylist(id);
    }


    @PutMapping 
    public Playlist updatePlaylist(@RequestBody Playlist playlist){
        return(playlistService.updatePlaylist(playlist));
    }

    @PostMapping("/{id}/{name}")
    public Playlist createPlaylist(@PathVariable("id") long id, @PathVariable ("name") String name){
        return playlistService.createPlaylist(name, id);
    }

    // playlist conatains song

    @GetMapping("/song/{id}")
    public List<Song> getSongsInPlaylist(@PathVariable("id") Long id){
        return playlistService.getSongsOnPlaylist(id);
    }

    @PostMapping("/song/add/{playlistId}/{songId}")
    public Song addSongtoPlaylist(@PathVariable("playlistId") Long playlistId, @PathVariable("songId")Long songId){
        return playlistService.addSongToPlaylist(songId, playlistId);
    }

    @DeleteMapping("/song/delete/{playlistId}/{songId}")
    public Song removeSongFromSong(@PathVariable("playlistId") Long playlistId, @PathVariable("songId")Long songId){
        return playlistService.removeSongFromPlaylist(songId, playlistId);
    }
    
    
}
