package com.music.service;

import com.music.entity.Playlist;
import com.music.entity.Song;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

import com.music.persistance.playlistRepo;
import com.music.persistance.songRepo;

import jakarta.transaction.Transactional;
import com.music.persistance.userRepo;
import com.music.entity.User;

@Service 
public class playlistService {
    private final playlistRepo playlistRepo;
    private userRepo userRepo;
    private songRepo songRepo;

    @Autowired 
    public playlistService(playlistRepo playlistRepo, userRepo userRepo, songRepo songRepo){
        this.playlistRepo = playlistRepo;
        this.userRepo = userRepo;
        this.songRepo = songRepo;
    }

    public List<Playlist> getPlaylists(){
        return playlistRepo.findAll();
    }

    public Playlist findPlaylistById(long id){
        return playlistRepo.findPlaylistById(id);
    }

    public Playlist findPlaylistbyName(String name){
        return playlistRepo.findPlaylistByName(name);
    }

 
    
    @Transactional 
     public Playlist deltePlaylist(long id) {
      Playlist playlist = playlistRepo.findPlaylistById(id);

      if (playlist == null) {
          throw new org.springframework.web.server.ResponseStatusException(
              org.springframework.http.HttpStatus.NOT_FOUND,
              "Playlist not found: " + id
          );
      }
      
      playlistRepo.deletePlaylistSongs(id);
      playlistRepo.deletePlaylist(id);
      return playlist;

    }


    @Transactional 
    public Playlist createPlaylist(String name, long id){
        User user = userRepo.findUserbyId(id);
        if( user == null){
            throw new IllegalStateException("User not found: " + id);
        }
        Playlist playlist = new Playlist(name, id);
        return playlistRepo.save(playlist);
    }

    public Playlist updatePlaylist(Playlist playlist){
        return playlistRepo.save(playlist);
    }

    // Playlist Contains Song

    public List<Song> getSongsOnPlaylist(Long id){
        if(playlistRepo.findById(id).isEmpty()){
            throw new IllegalStateException("playlist not found: "+ id);
        }
        return playlistRepo.getSongsInPlaylist(id);
    }

    @Transactional 
    public Song addSongToPlaylist(Long songId, Long playlistId){
        Optional<Song> song = songRepo.findById(songId);
        Optional<Playlist> playlist = playlistRepo.findById(playlistId);
        if(song.isEmpty()){
            throw new IllegalStateException("song not found: "+ songId);
        }else if(playlist.isEmpty()){
            throw new IllegalStateException("playlist not found: "+ playlistId);
        }
        playlistRepo.addSongToPlaylist(playlistId, songId);
        return song.get();
    }

    @Transactional 
    public Song removeSongFromPlaylist(Long songId, Long playlistId){
        Optional<Song> song = songRepo.findById(songId);
        Optional<Playlist> playlist = playlistRepo.findById(playlistId);
        if(song.isEmpty()){
            throw new IllegalStateException("song not found: "+ songId);
        }else if(playlist.isEmpty()){
            throw new IllegalStateException("playlist not found: "+ playlistId);
        }
        playlistRepo.deleteSongFromPlaylist(playlistId, songId);
        return song.get();
    }
}