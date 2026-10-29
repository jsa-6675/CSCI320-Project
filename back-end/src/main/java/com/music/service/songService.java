package com.music.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.music.entity.Genre;
import com.music.entity.Song;
import com.music.persistance.genreRepo;
import com.music.persistance.songRepo;

@Service
public class songService {
    private final songRepo songRepo;
    private final genreRepo genreRepo;

    @Autowired
    public songService(songRepo songRepo, genreRepo genreRepo) {
        this.songRepo = songRepo;
        this.genreRepo = genreRepo;
    }

    public List<Song> getSongs() {
        return songRepo.findAll();
    }

    public Song getSong(long id){
        return songRepo.findSongById(id);
    }

    @Transactional
    public Song deleteSong(Long id){
        Song song = songRepo.findSongById(id);
        if(song == null){
            throw new IllegalStateException("song not found: "+ id);
        }
        songRepo.deleteSong(id);
        return song;
    }

    public Song addSong(Song song){
        return songRepo.save(song);
    }

    public Song findSongByName(String name){
        return songRepo.findSongByName(name);
    }

    public Song updateSong(Song song){
        return songRepo.save(song);
    }
    // SongHasGenre

    public List<Genre> getGenreOfSong(Long id){
        if(songRepo.findById(id).isEmpty()){
            throw new IllegalStateException("Song not found: "+ id);
        }
        return songRepo.getGenresOfSong(id);
    }

    @Transactional 
    public Genre addGenreToSong(Long genreId, Long songId){
        Optional<Genre> genre = genreRepo.findById(genreId);
        Optional<Song> song = songRepo.findById(songId);
        if(genre.isEmpty()){
            throw new IllegalStateException("genre not found: "+ genreId);
        }else if(song.isEmpty()){
            throw new IllegalStateException("song not found: "+ songId);
        }
        songRepo.addGenreToSong(genreId, songId);
        return genre.get();
    }

    @Transactional 
    public Genre removeGenreFromSong(Long genreId, Long songId){
        Optional<Genre> genre = genreRepo.findById(genreId);
        Optional<Song> song = songRepo.findById(songId);
        if(genre.isEmpty()){
            throw new IllegalStateException("genre not found: "+ genreId);
        }else if(song.isEmpty()){
            throw new IllegalStateException("song not found: "+ songId);
        }
        songRepo.deleteGenreFromSong(genreId, songId);
        return genre.get();
    }


}
