package com.music.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.music.entity.Artist;
import com.music.persistance.artistRepo;

@Service 
public class artistService {
    private final artistRepo artistRepository;

    @Autowired 
    public artistService(artistRepo artistRepository){
        this.artistRepository = artistRepository;
    }

    public List<Artist> getArtist() { return this.artistRepository.findAll(); }
}
