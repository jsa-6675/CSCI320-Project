package com.music.persistance;

import com.music.entity.Playlist;
import com.music.entity.Song;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository 
public interface playlistRepo extends JpaRepository<Playlist, Long>{

    @Query("SELECT p FROM Playlist p WHERE p.playlistName = ?1")
    Playlist findPlaylistByName(String name);

    @Query("SELECT p FROM Playlist p WHERE p.playlistId = ?1")
    Playlist findPlaylistById(long id);

    @Modifying
    @Query("DELETE FROM Playlist p WHERE p.playlistId = ?1")
    void deletePlaylist(long id);

    @Modifying 
    @Query(value = "DELETE FROM playlistcontainssong WHERE playlistid = ?1",
            nativeQuery = true)
    void deletePlaylistSongs(long id);

    // PlaylistContainsSong

    @Query(value="SELECT s.* FROM Song s INNER JOIN PlaylistContainsSong pcs ON s.songId = pcs.songId INNER JOIN Playlist p ON pcs.playlistId = p.playlistId WHERE pcs.playlistId = ?1 ORDER BY s.songName ASC;", nativeQuery=true)
    List<Song> getSongsInPlaylist(long playListId);

    @Modifying
    @Query(value = "INSERT INTO PlaylistContainsSong (playlistId, songId) VALUES (?1, ?2)", nativeQuery=true)
    void addSongToPlaylist(long playlistId, long songId);

    @Modifying 
    @Query(value = "DELETE FROM PlaylistContainsSong pcs WHERE pcs.songId = ?2 AND pcs.playlistId = ?1", nativeQuery=true)
    void deleteSongFromPlaylist(long playlistId, long songId);    

}
