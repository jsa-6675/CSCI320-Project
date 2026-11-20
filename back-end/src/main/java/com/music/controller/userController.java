package com.music.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.music.entity.Artist;
import com.music.entity.ListensTo;
import com.music.entity.Playlist;
import com.music.entity.Rates;
import com.music.entity.Song;
import com.music.entity.User;
import com.music.service.userService;

@RestController 
@RequestMapping("/user")
public class userController {
   private userService userService;

    public userController(userService userService){
        this.userService = userService;
    }

    @GetMapping 
    public List<User> getUsers() {
        return userService.getUsers();
    }

    @GetMapping("/{id}")
    public User getUser(@PathVariable("id") Long id){
        return userService.getUser(id);
    }

    @DeleteMapping("/{id}")
    public User deleteUser(@PathVariable("id") Long id){
        return userService.deleteUser(id);
    }

    @PostMapping
    public User addUser(@RequestBody User user){
        return userService.addUser(user);
    }

    @GetMapping("/email/{email}")
    public User findUserByEmail(@PathVariable("email") String email){
        return userService.findUserByEmail(email);
    }

    @GetMapping("/search")
    public List<User> findEmailContaining(@RequestParam("name") String email){
        return userService.findEmailContaining(email);
    }

    @PutMapping
    public User updateUser(@RequestBody User user){
        return(userService.updateUser(user));
    }

    // Follows
    @GetMapping("/user/{id}")
    public List<User> getUsersFollowingUser(@PathVariable("id") Long id){
        return userService.getUsersFollowingUser(id);
    }

    @PostMapping("/user/add/{followedId}/{followerId}")
    public User addFollower(@PathVariable("followedId") Long followedId, @PathVariable("followerId")Long followerId){
        return userService.addFollower(followedId, followerId);
    }

    @DeleteMapping("/user/delete/{followedId}/{followerId}")
    public User deleteFollower(@PathVariable("followedId") Long followedId, @PathVariable("followerId")Long followerId){
        return userService.deleteFollower(followedId, followerId);
    }

    @GetMapping ("/follows/{id}")
    public Integer getNumberOfFollowing(@PathVariable ("id") Long id){
        return userService.getNumberOfFollowing(id);
    }

    @GetMapping ("/followers/{id}")
    public Integer getNumberOfFollowers(@PathVariable ("id") Long id){
        return userService.getNumberOfFollowers(id);
    }

    // ListensTo
    @GetMapping("/song/listens/{id}")
    public List<ListensTo> getListenedSongs(@PathVariable("id") Long id){
        return userService.getListenedSongs(id);
    }

    @PostMapping("/song/add/{userId}/{songId}")
    public Song addListenedSong(@PathVariable("userId") Long userId, @PathVariable("songId")Long songId){
        return userService.addListenedSong(userId, songId);
    }

    @DeleteMapping("/song/listens/{userId}/{songId}")
    public Song deleteListenedSong(@PathVariable("userId") Long userId, @PathVariable("songId")Long songId){
        return userService.deleteListenedSong(userId, songId);
    }

    // Rates
    @GetMapping("/song/rates/{id}")
    public List<Rates> getRatedSongs(@PathVariable("id") Long id){
        return userService.getRatedSongs(id);
    }

    @PostMapping("/song/add/{userId}/{songId}/{rating}")
    public Song addRatedSong(@PathVariable("userId") Long userId, @PathVariable("songId")Long songId, @PathVariable("rating") Long rating){
        return userService.addRatedSong(userId, songId, rating.shortValue());
    }

    @DeleteMapping("/song/rates/{userId}/{songId}")
    public Song deleteRatedSong(@PathVariable("userId") Long userId, @PathVariable("songId")Long songId){
        return userService.deleteRatedSong(userId, songId);
    }
    
    @GetMapping("/username/{username}")
    public User findUserByUsername(@PathVariable("username") String username){
        return userService.findUserByUsername(username);
    }

    // Login
    // Updates User's lastAccessDate
    @PutMapping("/login")
    public User login(@RequestParam("username") String username, @RequestParam("password") String password){
        return userService.login(username, password);
    }

   // user playlist

    @GetMapping("/playlist/{id}")
    public List<Playlist> getUserPlaylists(@PathVariable ("id") long id){
        return userService.getPlaylistsByUser(id);
    }

    @PostMapping("/hashpasswords")
    public void hashExistingPasswords() {
        userService.hasExisitngPasswords();
    }

    // Top 10 Artists of User
    @GetMapping("/top-artists/{id}")    
    public List<Artist> getTop10Artists(@PathVariable ("id") long id){
        return userService.getTop10Artists(id);
    }

    // Top 50 Songs of Followers
    @GetMapping("/top-follower-songs/{id}")    
    public List<Song> getTop50SongsOfFollowers(@PathVariable ("id") long id){
        return userService.getTop50SongsOfFollowers(id);
    }

    // recomended songs
    @GetMapping("/recomended/{id}")
    public List<Song> getRecomendedSongs(@PathVariable ("id") long id){
        return userService.getReccomendedSongs(id);
    }
}

 