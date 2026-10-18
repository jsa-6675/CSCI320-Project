package com.music.controller;

import java.io.IOException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import com.music.entity.Artist;
import com.music.service.artistService;
// import com.music.controller.artistController;



@RestController
@RequestMapping (path = "api/artist")
public class artistController {
    private final artistService artistService;
    
    @Autowired
    public artistController(artistService artistService) {
        this.artistService = artistService;
    }

    // @GetMapping(value = "/{id}", produces = APPLICATION_JSON_VALUE)
    // public ResponseEntity<Artist> get(@PathVariable long id) {
    //     Need need = cupboardService.getNeed(id);
    //     if (need == null) {
    //         return ResponseEntity.notFound().build();
    //     }
    //     return ResponseEntity.ok(need);
    // }

    @GetMapping(produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Artist>> list(@RequestParam(required = false) String name) {
        List<Artist> needs = artistService.getArtist();
        System.out.println(needs.size());
        return ResponseEntity.ok(needs);
    }
    
    // @GetMapping (path = "allStudents")
    // public List<Artist> getAllStudents() { return this.artistService.getArtist(); }
}