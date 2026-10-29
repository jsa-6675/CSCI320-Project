package com.music.service;

import com.music.entity.Playlist;
import org.hibernate.boot.internal.Abstract;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.beans.Transient;
import java.util.List;

import com.music.persistance.playlistRepo;

import jakarta.transaction.Transactional;
import com.music.persistance.userRepo;
import com.music.entity.User;

@Service 
public class playlistService {
    private final playlistRepo playlistRepo;
    private userRepo userRepo;

    @Autowired 
    public playlistService(playlistRepo playlistRepo, userRepo userRepo){
        this.playlistRepo = playlistRepo;
        this.userRepo = userRepo;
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
}
