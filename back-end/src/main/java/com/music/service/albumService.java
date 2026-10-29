package com.music.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.music.entity.Album;
import com.music.entity.Genre;
import com.music.persistance.albumRepo;
import com.music.persistance.genreRepo;

import jakarta.transaction.Transactional;

@Service 
public class albumService {
    
    private final albumRepo albumRepo;
    private final genreRepo genreRepo;

    @Autowired 
    public albumService(albumRepo albumRepo, genreRepo genreRepo){
        this.albumRepo = albumRepo;
        this.genreRepo = genreRepo;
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
}
