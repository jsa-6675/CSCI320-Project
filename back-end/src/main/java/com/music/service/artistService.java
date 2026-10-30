package com.music.service;

import java.util.List;
import java.util.Optional;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.music.entity.Album;
import com.music.entity.Artist;
import com.music.entity.Song;
import com.music.persistance.albumRepo;
import com.music.persistance.artistRepo;
import com.music.persistance.songRepo;

@Service 
public class artistService {
    private final artistRepo artistRepository;
    private final albumRepo albumRepo;
    private final songRepo songRepo;

    @Autowired 
    public artistService(artistRepo artistRepository, albumRepo albumRepo, songRepo songRepo){
        this.artistRepository = artistRepository;
        this.albumRepo = albumRepo;
        this.songRepo = songRepo;
    }

    public List<Artist> getArtists() {
        return artistRepository.findAll();
    }

    public Optional<Artist> getArtist(long id){
        return artistRepository.findArtistById(id);
    }

    @Transactional
    public Optional<Artist> deleteArtist(Long id){
        Optional<Artist> artist = artistRepository.findArtistById(id);
        if(artist.isEmpty()){
            throw new IllegalStateException("artist not found: "+ id);
        }
        artistRepository.deleteArtist(id);
        return artist;
    }

    public Artist addArtist(Artist artist){
        return artistRepository.save(artist);
    }

    public List<Artist> findArtistByName(String name){
        return artistRepository.findArtistsWithName(name);
    }

    public Artist updateArtist(Artist artist){
        return artistRepository.save(artist);
    }

    // Authors Album

    public List<Album> getAlbumsOfArtist(Long id){
        if(artistRepository.findById(id).isEmpty()){
            throw new IllegalStateException("artist not found: "+ id);
        }
        return artistRepository.getAlbumssOfArtist(id);
    }

    @Transactional 
    public Album addAlbumToArtist(Long albumId, Long artistId){
        Optional<Album> album = albumRepo.findById(albumId);
        Optional<Artist> artist = artistRepository.findById(artistId);
        if(album.isEmpty()){
            throw new IllegalStateException("album not found: "+ albumId);
        }else if(artist.isEmpty()){
            throw new IllegalStateException("artist not found: "+ artistId);
        }
        artistRepository.addAlbumToArtist(albumId, artistId);
        return album.get();
    }

    @Transactional 
    public Album removeAlbumFromArtist(Long albumId, Long artistId){
        Optional<Album> album = albumRepo.findById(albumId);
        Optional<Artist> artist = artistRepository.findById(artistId);
        if(album.isEmpty()){
            throw new IllegalStateException("album not found: "+ albumId);
        }else if(artist.isEmpty()){
            throw new IllegalStateException("artist not found: "+ artistId);
        }
        artistRepository.deleteAlbumFromArtist(albumId, artistId);
        return album.get();
    }

    // Create Song

    public List<Song> getSongsByArtist(Long id){
        if(artistRepository.findById(id).isEmpty()){
            throw new IllegalStateException("artist not found: "+ id);
        }
        return artistRepository.getSongsOfArtist(id);
    }

    @Transactional 
    public Song addSongToArtist(Long songId, Long artistId){
        Optional<Song> song = songRepo.findById(songId);
        Optional<Artist> artist = artistRepository.findById(artistId);
        if(song.isEmpty()){
            throw new IllegalStateException("song not found: "+ songId);
        }else if(artist.isEmpty()){
            throw new IllegalStateException("artist not found: "+ artistId);
        }
        artistRepository.addSongToArtist(songId, artistId);
        return song.get();
    }

    @Transactional 
    public Song removeSongFronmArtist(Long songId, Long artistId){
        Optional<Song> song = songRepo.findById(songId);
        Optional<Artist> artist = artistRepository.findById(artistId);
        if(song.isEmpty()){
            throw new IllegalStateException("song not found: "+ songId);
        }else if(artist.isEmpty()){
            throw new IllegalStateException("artist not found: "+ artistId);
        }
        artistRepository.deleteSongFromArtist(songId, artistId);
        return song.get();
    }
}
