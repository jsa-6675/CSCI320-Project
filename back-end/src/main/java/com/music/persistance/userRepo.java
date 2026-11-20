package com.music.persistance;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.music.entity.Artist;
import com.music.entity.ListensTo;
import com.music.entity.Playlist;
import com.music.entity.Rates;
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

    @Query("SELECT u FROM User u WHERE LOWER(u.email) LIKE LOWER(CONCAT('%', ?1, '%'))")
    List<User> findUserEmailsContaining(String name);

    //Follows
    @Query(value="SELECT u2.* FROM AppUser u2 INNER JOIN Follows f ON u2.userId = f.followerId INNER JOIN AppUser u1 ON f.followedId = u1.userId WHERE f.followedId = ?1;", nativeQuery=true)
    List<User> getUsersFollowingUser(long followedId);

    @Modifying
    @Query(value = "INSERT INTO Follows (followedId, followerId) VALUES (?1, ?2)", nativeQuery=true)
    void addFollower(long followedId, long followerId);

    @Modifying 
    @Query(value = "DELETE FROM Follows f WHERE f.followedId = ?1 AND f.followerId = ?2", nativeQuery=true)
    void deleteFollower(long followedId, long followerId);

    @Query(value="SELECT COUNT(*) FROM Follows f WHERE f.followedId = ?1",nativeQuery=true)
    int getNumberOfFollowers(long followedId);

    @Query(value = "SELECT COUNT(*) FROM Follows f WHERE f.followerId = ?1", nativeQuery=true)
    int getNumberOfFollowing(long followerId);

    // Listens
    @Query(value = """
        SELECT l.userid AS "userId",
            l.songid AS "songId",
            l.listendate AS "listendate"
        FROM ListensTo l
        WHERE l.userid = ?1
        """, nativeQuery = true)
    List<ListensTo> getListenedSongs(long userId);    

    @Modifying
    @Query(value = "INSERT INTO ListensTo (userId, songId, listenDate) VALUES (?1, ?2, ?3)", nativeQuery=true)
    void addListenedSong(long userId, long songId, LocalDate listenDate);

    @Modifying 
    @Query(value = "DELETE FROM ListensTo l WHERE l.userId = ?1 AND l.songId = ?2", nativeQuery=true)
    void deleteListenedSong(long userId, long songId);

    // Rates
    @Query(value = """
    SELECT r.userid AS "userId",
           r.songid AS "songId",
           r.rating AS "rating"
    FROM Rates r
    WHERE r.userid = ?1
    """, nativeQuery = true)
    List<Rates> getRatedSongs(long userId);

    @Modifying
    @Query(value = "INSERT INTO Rates (userId, songId, rating) VALUES (?1, ?2, ?3)", nativeQuery=true)
    void addRatedSong(long userId, long songId, short rating);

    @Modifying 
    @Query(value = "DELETE FROM Rates l WHERE l.userId = ?1 AND l.songId = ?2", nativeQuery=true)
    void deleteRatedSong(long userId, long songId);
    @Query("SELECT u from User u WHERE u.username =?1")
    User findUserByUsername(String username);

    @Query(value = "SELECT userpassword FROM appuser WHERE username= :username", nativeQuery = true)
    String findPasswordByUsername(@Param ("username")String username);

    // get all Playlists of a user
    @Query(value = "SELECT p.* FROM Playlist p WHERE p.userId = ?1 ORDER BY p.playlistName ASC", nativeQuery = true)
    List<Playlist> findPlaylistsOfuser(long userId);
 
    // Reccomend songs
    @Query(value = """
        SELECT s.*
        from songhasgenre oshg
        LEFT JOIN Song s on oshg.songid = s.songid
        LEFT join rates r on s.songid = r.songid
        Left join appuser o on o.userid = r.userid
        left join follows fr on fr.followedid = o.userid
        left join appuser u on u.userid = fr.followedid
        left join rates ur on u.userid = ur.userid
        left join Song us on us.songid = ur.songid
        left join songhasgenre ushg on ushg.songid = us.songid
        where fr.followerid = ?1 and r.rating > 3 and ur.rating > 3 and oshg.genreid = ushg.genreid
        order by  r.rating desc
        limit 10
        """, nativeQuery = true)
    List<Song> getRecomendedSongs(long userId);

    //Hash all user passwords in the database
    @Modifying
    @Query(value = "UPDATE appuser SET userpassword = :hashedPassword WHERE userid = :userId", nativeQuery = true)
    void updateUserPassword(@Param("userId") Long userId, @Param("hashedPassword") String hashedPassword);
    
    
    @Query(value = """
        SELECT a.*
        FROM Artist a
        JOIN (
            SELECT cs.artistid, COUNT(*) AS listen_count
            FROM CreateSong cs
            JOIN Song s ON s.songid = cs.songid
            JOIN ListensTo l ON l.songid = s.songid
            WHERE l.userid = ?1
            GROUP BY cs.artistid
        ) artist_listens ON artist_listens.artistid = a.artistid
        ORDER BY artist_listens.listen_count DESC
        LIMIT 10
        """, nativeQuery = true)
    List<Artist> getTop10Artists(long userId);

    @Query(value = """
        SELECT s.*
        FROM Song s
        JOIN (
            SELECT l.songid, COUNT(*) AS listen_count
            FROM ListensTo l
            JOIN Follows f ON f.followedid = l.userid
            WHERE f.followerid = ?1
            GROUP BY l.songid
        ) song_listens ON song_listens.songid = s.songid
        ORDER BY song_listens.listen_count DESC
        LIMIT 50
        """, nativeQuery = true)
    List<Song> getTop50SongsOfFollowers(long userId);
}
    
