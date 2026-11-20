package com.music.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.music.entity.Album;
import com.music.entity.Artist;
import com.music.entity.FullSongInfo;
import com.music.entity.Genre;
import com.music.entity.Playlist;
import com.music.entity.Song;
import com.music.persistance.albumRepo;
import com.music.persistance.artistRepo;
import com.music.persistance.genreRepo;
import com.music.persistance.playlistRepo;
import com.music.persistance.songRepo;

@Service
public class songService {
    private final songRepo songRepo;
    private final genreRepo genreRepo;
    private final albumRepo albumRepo;
    private final artistRepo artistRepo;
    private final playlistRepo playlistRepo;

    @Autowired
    public songService(songRepo songRepo, genreRepo genreRepo, albumRepo albumRepo, artistRepo artistRepo, playlistRepo playlistRepo) {
        this.songRepo = songRepo;
        this.genreRepo = genreRepo;
        this.albumRepo = albumRepo;
        this.artistRepo = artistRepo;
        this.playlistRepo = playlistRepo;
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

    public List<Song> findSongByName(String name){
        return songRepo.findSongByName(name);
    }

    public List<Song> findSongsByAuthorName(String authorName){
        return songRepo.findSongsByAuthorName(authorName);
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

    // Song on Album

    public List<Album> getAlbumsOfSong(Long id){
        if(songRepo.findById(id).isEmpty()){
            throw new IllegalStateException("Song not found: "+ id);
        }
        return songRepo.getAlbumsWithSong(id);
    }

    @Transactional 
    public Album addAlbumToSong(Long albumId, Long songId){
        Optional<Album> album = albumRepo.findById(albumId);
        Optional<Song> song = songRepo.findById(songId);
        if(album.isEmpty()){
            throw new IllegalStateException("album not found: "+ albumId);
        }else if(song.isEmpty()){
            throw new IllegalStateException("song not found: "+ songId);
        }
        songRepo.addAlbumToSong(albumId, songId);
        return album.get();
    }

    @Transactional 
    public Album removeAlbumFromSong(Long albumId, Long songId){
        Optional<Album> album = albumRepo.findById(albumId);
        Optional<Song> song = songRepo.findById(songId);
        if(album.isEmpty()){
            throw new IllegalStateException("album not found: "+ albumId);
        }else if(song.isEmpty()){
            throw new IllegalStateException("song not found: "+ songId);
        }
        songRepo.deleteAlbumFromSong(albumId, songId);
        return album.get();
    }

     // Create Song

    public List<Artist> getArtistsOfSong(Long id){
        if(songRepo.findById(id).isEmpty()){
            throw new IllegalStateException("song not found: "+ id);
        }
        return songRepo.getArtistsOfSong(id);
    }

    @Transactional 
    public Artist addArtistToSong(Long songId, Long artistId){
        Optional<Song> song = songRepo.findById(songId);
        Optional<Artist> artist = artistRepo.findById(artistId);
        if(song.isEmpty()){
            throw new IllegalStateException("song not found: "+ songId);
        }else if(artist.isEmpty()){
            throw new IllegalStateException("artist not found: "+ artistId);
        }
        songRepo.addArtistToSong(songId, artistId);
        return artist.get();
    }

    @Transactional 
    public Artist removeArtistFromSong(Long songId, Long artistId){
        Optional<Song> song = songRepo.findById(songId);
        Optional<Artist> artist = artistRepo.findById(artistId);
        if(song.isEmpty()){
            throw new IllegalStateException("song not found: "+ songId);
        }else if(artist.isEmpty()){
            throw new IllegalStateException("artist not found: "+ artistId);
        }
        songRepo.deleteSongFromArtist(songId, artistId);
        return artist.get();
    }

    // Playlist Contains Song

    public List<Playlist> getPlayistsOfSong(Long id){
        if(songRepo.findById(id).isEmpty()){
            throw new IllegalStateException("song not found: "+ id);
        }
        return songRepo.getPlaylistsContainingSong(id);
    }

    @Transactional 
    public Playlist addPlaylistToSong(Long songId, Long playlistId){
        Optional<Song> song = songRepo.findById(songId);
        Optional<Playlist> playlist = playlistRepo.findById(playlistId);
        if(song.isEmpty()){
            throw new IllegalStateException("song not found: "+ songId);
        }else if(playlist.isEmpty()){
            throw new IllegalStateException("playlist not found: "+ playlistId);
        }
        songRepo.addPlaylistToSong(playlistId, songId);
        return playlist.get();
    }

    @Transactional 
    public Playlist removePlaylistFromSong(Long songId, Long playlistId){
        Optional<Song> song = songRepo.findById(songId);
        Optional<Playlist> playlist = playlistRepo.findById(playlistId);
        if(song.isEmpty()){
            throw new IllegalStateException("song not found: "+ songId);
        }else if(playlist.isEmpty()){
            throw new IllegalStateException("playlist not found: "+ playlistId);
        }
        songRepo.deletePlaylistFromSong(playlistId, songId);
        return playlist.get();
    }

    public List<FullSongInfo> getFullInfo(String searchType, String searchKeyword, String sortBy, String sortDirection){
        if (!(searchType.toLowerCase().equals("song") 
            || searchType.toLowerCase().equals("artist") 
            || searchType.toLowerCase().equals("album") 
            || searchType.toLowerCase().equals("genre"))){
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "not valid search type: " + searchType);
        } else if (!(sortBy.toLowerCase().equals("default")
            || sortBy.toLowerCase().equals("song")
            || sortBy.toLowerCase().equals("artist")
            || sortBy.toLowerCase().equals("genre") 
            || sortBy.toLowerCase().equals("releasedate"))){
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "not valid sort type: " + sortBy);
        } else if ((!(sortDirection.toUpperCase().equals("ASC") 
            || sortDirection.toUpperCase().equals("DESC"))
        )){
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "not valid sort type: " + sortBy);
        }

        return songRepo.getFullInfo(searchType, searchKeyword, sortBy, sortDirection);
    }
    
    // get ppopular songs

    public List<Song> getPopularSongs(){
        return songRepo.getPopularSongs();
    }
}
