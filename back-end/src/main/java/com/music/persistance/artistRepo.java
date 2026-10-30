package com.music.persistance;
import com.music.entity.Album;
import com.music.entity.Artist;
import com.music.entity.Song;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface artistRepo extends JpaRepository<Artist, Long>{
    @Query("SELECT a FROM Artist a WHERE a.artistId = ?1")
    Optional<Artist> findArtistById(long id);

    @Query("SELECT a FROM Artist a WHERE LOWER(a.artistName) LIKE LOWER(CONCAT('%', ?1, '%'))")
    List<Artist> findArtistsWithName(String name);
    
    @Query("SELECT a FROM Artist a WHERE a.artistName = ?1")
    Optional<Artist> findArtistByName(String name);

    @Modifying
    @Query("DELETE FROM Artist a WHERE a.artistId = ?1")
    void deleteArtist(long id);

    // Create Song
    @Query(value="SELECT s.* FROM Song s INNER JOIN CreateSong sha ON s.songId = sha.songId INNER JOIN Artist a ON sha.artistId = a.artistId WHERE sha.artistId = ?1;", nativeQuery=true)
    List<Song> getSongsOfArtist(long artistId);

    @Modifying
    @Query(value = "INSERT INTO CreateSong (artistId, songId) VALUES (?2, ?1)", nativeQuery=true)
    void addSongToArtist(long songId, long artistId);

    @Modifying 
    @Query(value = "DELETE FROM CreateSong cs WHERE cs.artistId = ?2 AND cs.songId = ?1", nativeQuery=true)
    void deleteSongFromArtist(long songId, long artistId);

    
    // AuthorsAlbum
    
    @Query(value="SELECT al.* FROM Album al INNER JOIN AuthorsAlbum aa ON al.albumId = aa.albumId INNER JOIN Artist ar ON aa.artistId = ar.artistId WHERE aa.artistId = ?1;", nativeQuery=true)
    List<Album> getAlbumssOfArtist(long artistId);

    @Modifying
    @Query(value = "INSERT INTO AuthorsAlbum (albumId, artistId) VALUES (?1, ?2)", nativeQuery=true)
    void addAlbumToArtist(long albumId, long artistId);

    @Modifying 
    @Query(value = "DELETE FROM AuthorsAlbum aa WHERE aa.artistId = ?2 AND aa.albumId = ?1", nativeQuery=true)
    void deleteAlbumFromArtist(long albumId, long artistId);

}
