package com.music.persistance;

import com.music.entity.Playlist;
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

}
