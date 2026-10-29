package com.music.persistance;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.music.entity.Song;
import com.music.entity.User;


@Repository 
public interface userRepo extends JpaRepository<User, Long>{
    @Query("SELECT u FROM User u WHERE u.userId = ?1")
    User findUserbyId(long id);

    @Modifying 
    @Query("DELETE FROM User u where u.userId =?1")
    void deleteUser(long id);

    @Query("SELECT u from User u WHERE u.email =?1")
    User findUserbyEmail(String email);

    // Genre Has Song
    @Query(value="SELECT u2.* FROM AppUser u2 INNER JOIN follows f ON u2.userId = f.followerId INNER JOIN AppUser u1 ON f.followedId = u1.userId WHERE f.followedId = ?1;", nativeQuery=true)
    List<User> getUsersFollowingUser(long followedId);

    @Query(value="SELECT s.* FROM Song s INNER JOIN listensto l ON s.songId = l.songId INNER JOIN AppUser a ON l.userId = a.userId WHERE l.userId = ?1;", nativeQuery=true)
    List<Song> getListenedSongs(long userId);
}
    

