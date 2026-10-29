package com.music.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.music.entity.Album;
import com.music.entity.Artist;
import com.music.entity.Genre;
import com.music.entity.Song;
import com.music.persistance.albumRepo;
import com.music.persistance.artistRepo;
import com.music.persistance.genreRepo;
import com.music.persistance.songRepo;

import jakarta.transaction.Transactional;

@Service 
public class albumService {
    
    private final albumRepo albumRepo;
    private final genreRepo genreRepo;
    private final songRepo songRepo;
    private final artistRepo artistRepo;

    @Autowired 
    public albumService(albumRepo albumRepo, genreRepo genreRepo, songRepo songRepo, artistRepo artistRepo){
        this.albumRepo = albumRepo;
        this.genreRepo = genreRepo;
        this.songRepo = songRepo;
        this.artistRepo = artistRepo;
    }

    public List<Album> getAll() {
        return albumRepo.findAll();
    }

    public Album getAlbum(long id){
        return albumRepo.findAlbumById(id);
    }

    @Transactional
    public Album deleteALbum(Long id){
        Album album = albumRepo.findAlbumById(id);
        if(album == null){
            throw new IllegalStateException("album not found: "+ id);
        }
        albumRepo.deleteAlbum(id);
        return album;
    }

    public Album addAlbum(Album album){
        return albumRepo.save(album);
    }

    public List<Album> findAlbumByName(String name){
        return albumRepo.findAlbumByName(name);
    }

    public Album updateAlbum(Album album){
        return albumRepo.save(album);
    }

    // Album Has Genre

    public List<Genre> getGenreOfAlbum(Long id){
        if(albumRepo.findById(id).isEmpty()){
            throw new IllegalStateException("album not found: "+ id);
        }
        return albumRepo.getGenresOfAlbum(id);
    }

    @Transactional 
    public Genre addGenreToAlbum(Long genreId, Long albumId){
        Optional<Genre> genre = genreRepo.findById(genreId);
        Optional<Album> album = albumRepo.findById(albumId);
        if(genre.isEmpty()){
            throw new IllegalStateException("genre not found: "+ genreId);
        }else if(album.isEmpty()){
            throw new IllegalStateException("album not found: "+ albumId);
        }
        albumRepo.addGenreToAlbum(genreId, albumId);
        return genre.get();
    }

    @Transactional 
    public Genre removeGenreFromAlbum(Long genreId, Long albumId){
        Optional<Genre> genre = genreRepo.findById(genreId);
        Optional<Album> album = albumRepo.findById(albumId);
        if(genre.isEmpty()){
            throw new IllegalStateException("genre not found: "+ genreId);
        }else if(album.isEmpty()){
            throw new IllegalStateException("album not found: "+ albumId);
        }
        albumRepo.deleteGenreFromAlbum(genreId, albumId);
        return genre.get();
    }

    // Song on Album

    public List<Song> getSongsOnALbum(Long id){
        if(albumRepo.findById(id).isEmpty()){
            throw new IllegalStateException("album not found: "+ id);
        }
        return albumRepo.getSongsOnAlbum(id);
    }

    @Transactional 
    public Song addSongsToAlbum(Long albumId, Long songId){
        Optional<Album> album = albumRepo.findById(albumId);
        Optional<Song> song = songRepo.findById(songId);
        if(album.isEmpty()){
            throw new IllegalStateException("album not found: "+ albumId);
        }else if(song.isEmpty()){
            throw new IllegalStateException("song not found: "+ songId);
        }
        albumRepo.addSongToAlbum(albumId, songId);
        return song.get();
    }

    @Transactional 
    public Song removeSongFromAlbum(Long albumId, Long songId){
        Optional<Album> album = albumRepo.findById(albumId);
        Optional<Song> song = songRepo.findById(songId);
        if(album.isEmpty()){
            throw new IllegalStateException("album not found: "+ albumId);
        }else if(song.isEmpty()){
            throw new IllegalStateException("song not found: "+ songId);
        }
        albumRepo.deleteSongFromAlbum(albumId, songId);
        return song.get();
    }

    // Authors Album

    public List<Artist> getArtistsOfALbum(Long id){
        if(albumRepo.findById(id).isEmpty()){
            throw new IllegalStateException("album not found: "+ id);
        }
        return albumRepo.getArtistsOfAlbum(id);
    }

    @Transactional 
    public Artist addArtistToAlbum(Long albumId, Long artistId){
        Optional<Album> album = albumRepo.findById(albumId);
        Optional<Artist> artist = artistRepo.findById(artistId);
        if(album.isEmpty()){
            throw new IllegalStateException("album not found: "+ albumId);
        }else if(artist.isEmpty()){
            throw new IllegalStateException("artist not found: "+ artistId);
        }
        albumRepo.addArtistToAlbum(albumId, artistId);
        return artist.get();
    }

    @Transactional 
    public Artist removeArtistFromAlbum(Long albumId, Long artistId){
        Optional<Album> album = albumRepo.findById(albumId);
        Optional<Artist> artist = artistRepo.findById(artistId);
        if(album.isEmpty()){
            throw new IllegalStateException("album not found: "+ albumId);
        }else if(artist.isEmpty()){
            throw new IllegalStateException("artist not found: "+ artistId);
        }
        albumRepo.deleteArtistFromAlbum(albumId, artistId);
        return artist.get();
    }

}
