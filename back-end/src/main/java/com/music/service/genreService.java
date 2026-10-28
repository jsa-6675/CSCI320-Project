package com.music.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.music.entity.Genre;
import com.music.entity.Song;
import com.music.persistance.genreRepo;

import jakarta.transaction.Transactional;

@Service 
public class genreService {
    
    private final genreRepo genreRepo;

    @Autowired 
    public genreService(genreRepo genreRepo){
        this.genreRepo = genreRepo;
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

    public Genre searchGenre(String name){
        Optional<Genre> genre = Optional.of(genreRepo.findGenreByName(name));
        if(genre.isEmpty()){
            throw new IllegalStateException("genre not found: "+ name);
        }else{
            System.out.println(genre.get());
            return genre.get();
        }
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

    public List<Song> getSongOfGenre(Long id){
        if(genreRepo.findById(id).isEmpty()){
            throw new IllegalStateException("genre not found: "+ id);
        }
        return genreRepo.getSongsInGenre(id);
    }
}
