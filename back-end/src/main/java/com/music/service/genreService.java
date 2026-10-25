package com.music.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.music.entity.Genre;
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

    public Optional<Genre> getGenre(long id){
        Optional<Genre> genre = genreRepo.findById(id);
        if(genre.isEmpty()){
            throw new IllegalStateException("song not found: "+ id);
        }else{
            return genre;
        }
        
    }

    @Transactional 
    public Optional<Genre> deleteGenre(Long id){
        Optional<Genre> genre = genreRepo.findById(id);
        if(genre.isEmpty()){
            throw new IllegalStateException("song not found: "+ id);
        }else{
            genreRepo.delete(genre.get());
            return genre;
        }   
    }
}
