package com.music.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.music.entity.Album;
import com.music.persistance.albumRepo;

@Service
public class albumService {
    private final albumRepo albumRepo;

    @Autowired
    public albumService(albumRepo albumRepo) {
        this.albumRepo = albumRepo;
    }

    public List<Album> getAlbums() {
        return albumRepo.findAll();
    }

    public Album getAlbum(long id){
        return albumRepo.findAlbumById(id);
    }

    @Transactional
    public Album deleteAlbum(Long id){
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

    public Album findAlbumByName(String name){
        return albumRepo.findAlbumByName(name);
    }

    public Album updateAlbum(Album album){
        return albumRepo.save(album);
    }
}
