package com.music.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.music.entity.Album;
import com.music.entity.Genre;
import com.music.entity.Song;
import com.music.persistance.albumRepo;
import com.music.persistance.genreRepo;
import com.music.persistance.songRepo;

import jakarta.transaction.Transactional;

@Service 
public class genreService {
    
    private final genreRepo genreRepo;
    private final songRepo songRepo;
    private final albumRepo albumRepo;

    @Autowired 
    public genreService(genreRepo genreRepo, songRepo songRepo, albumRepo albumRepo){
        this.genreRepo = genreRepo;
        this.songRepo = songRepo;
        this.albumRepo = albumRepo;
    }

    public List<Genre> getGenres(){
        return genreRepo.findAll();
    }

    public Genre getGenre(long id){
        Optional<Genre> genre = genreRepo.findById(id);
        if(genre.isEmpty()){
            throw new IllegalStateException("genre not found: "+ id);
        }else{
            return genre.get();
        }
        
    }

    public List<Genre> searchGenre(String name){
        return genreRepo.findGenreByName(name);
    }

    @Transactional 
    public Genre deleteGenre(Long id){
        Optional<Genre> genre = genreRepo.findById(id);
        if(genre.isEmpty()){
            throw new IllegalStateException("genre not found: "+ id);
        }else{
            genreRepo.delete(genre.get());
            return genre.get();
        }   
    }

    public Genre addGenre(Genre genre){
        if(genre.getGenreName().isEmpty() || genre.getGenreName().isBlank()){
            throw new IllegalStateException("genre name not given");
        }
        return genreRepo.save(genre);
    }

    public Genre updateGenre(Genre genre){
        Optional<Genre> exists = genreRepo.findById(genre.getGenreId());
        if(exists.isEmpty()){
            throw new IllegalStateException("genre not found: "+ genre.getGenreId());
        }
        return genreRepo.save(genre);
    }

    // SongHasGenre

    public List<Song> getSongOfGenre(Long id){
        if(genreRepo.findById(id).isEmpty()){
            throw new IllegalStateException("genre not found: "+ id);
        }
        return genreRepo.getSongsInGenre(id);
    }

    @Transactional 
    public Song addSongToGenre(Long genreId, Long songId){
        Optional<Genre> genre = genreRepo.findById(genreId);
        Optional<Song> song = songRepo.findById(songId);
        if(genre.isEmpty()){
            throw new IllegalStateException("genre not found: "+ genreId);
        }else if(song.isEmpty()){
            throw new IllegalStateException("song not found: "+ songId);
        }
        genreRepo.addSongToGenre(genreId, songId);
        return song.get();
    }

    @Transactional 
    public Song removeSongFromGenre(Long genreId, Long songId){
        Optional<Genre> genre = genreRepo.findById(genreId);
        Optional<Song> song = songRepo.findById(songId);
        if(genre.isEmpty()){
            throw new IllegalStateException("genre not found: "+ genreId);
        }else if(song.isEmpty()){
            throw new IllegalStateException("song not found: "+ songId);
        }
        genreRepo.deleteSongFromGenre(genreId, songId);
        return song.get();
    }

    // AlbumHasGenre

    public List<Album> getAlbumOfGenre(Long id){
        if(genreRepo.findById(id).isEmpty()){
            throw new IllegalStateException("genre not found: "+ id);
        }
        return genreRepo.getAlbumsInGenre(id);
    }

    @Transactional 
    public Album addAlbumToGenre(Long genreId, Long albumId){
        Optional<Genre> genre = genreRepo.findById(genreId);
        Optional<Album> album = albumRepo.findById(albumId);
        if(genre.isEmpty()){
            throw new IllegalStateException("genre not found: "+ genreId);
        }else if(album.isEmpty()){
            throw new IllegalStateException("album not found: "+ albumId);
        }
        genreRepo.addAlbumToGenre(genreId, albumId);
        return album.get();
    }

    @Transactional 
    public Album removeAlbumFromGenre(Long genreId, Long albumId){
        Optional<Genre> genre = genreRepo.findById(genreId);
        Optional<Album> album = albumRepo.findById(albumId);
        if(genre.isEmpty()){
            throw new IllegalStateException("genre not found: "+ genreId);
        }else if(album.isEmpty()){
            throw new IllegalStateException("album not found: "+ albumId);
        }
        genreRepo.deleteAlbumFromGenre(genreId, albumId);
        return album.get();
    }

    public List<Genre> getPopularGenre(){
        return genreRepo.getPopularGenres();
    }
}