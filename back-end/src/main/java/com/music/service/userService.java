package com.music.service;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.music.entity.Artist;
import com.music.entity.ListensTo;
import com.music.entity.Playlist;
import com.music.entity.Rates;
import com.music.entity.Song;
import com.music.entity.User;
import com.music.persistance.songRepo;
import com.music.persistance.userRepo;

import jakarta.transaction.Transactional;
@Service 
public class userService {
    private final userRepo userRepo;
    private final songRepo songRepo;

    @Autowired
    public userService(userRepo userRepo, songRepo songRepo){
        this.userRepo = userRepo;
        this.songRepo = songRepo;
    }

    public List<User> getUsers(){
        return userRepo.findAll();
    }
     
    public User getUser(Long id){
        return userRepo.findUserbyId(id);
    }

    @Transactional 
    public User deleteUser(Long id){
       User u = userRepo.findUserbyId(id);
       if(u ==  null){
            throw new IllegalStateException("User not found:" + id);
       }
       userRepo.deleteUser(id);
       return u;
    }

    public User addUser( User u){
        return userRepo.save(u);
    }

    public User findUserByEmail(String email){
        return userRepo.findUserbyEmail(email);
    }

    public List<User> findEmailContaining(String email){
        return userRepo.findUserEmailsContaining(email);
    }

    public User updateUser(User user){
        return userRepo.save(user);
    }

    // Follows

    public List<User> getUsersFollowingUser(Long id){
        if(userRepo.findById(id).isEmpty()){
            throw new IllegalStateException("user not found: "+ id);
        }
        return userRepo.getUsersFollowingUser(id);
    }

    @Transactional 
    public User addFollower(Long followedId, Long followerId){
        Optional<User> followed = userRepo.findById(followedId);
        Optional<User> follower = userRepo.findById(followerId);
        
        if(followed.isEmpty()){
            throw new IllegalStateException("user not found: "+ followedId);
        }else if(follower.isEmpty()){
            throw new IllegalStateException("user not found: "+ followerId);
        }
        userRepo.addFollower(followedId, followerId);
        return follower.get();
    }

    @Transactional 
    public User deleteFollower(Long followedId, Long followerId){
        Optional<User> followed = userRepo.findById(followedId);
        Optional<User> follower = userRepo.findById(followerId);
        if(followed.isEmpty()){
            throw new IllegalStateException("user not found: "+ followedId);
        }else if(followed.isEmpty()){
            throw new IllegalStateException("user not found: "+ followerId);
        }
        userRepo.deleteFollower(followedId, followerId);
        return follower.get();
    }

    public int getNumberOfFollowers(Long followedId){
        Optional<User> followed = userRepo.findById(followedId);
        if (followed.isEmpty()){
            throw new IllegalStateException("user not found: "+ followedId);
        }
        int amount = userRepo.getNumberOfFollowers(followedId);
        return amount;
    }

    public int getNumberOfFollowing(Long followerId){
        Optional<User> follower = userRepo.findById(followerId);
        if (follower.isEmpty()){
            throw new IllegalStateException("user not found: "+ followerId);
        }
        int amount = userRepo.getNumberOfFollowing(followerId);
        return amount;
    }

    public List<ListensTo> getListenedSongs(Long id){
        if(userRepo.findById(id).isEmpty()){
            throw new IllegalStateException("user not found: "+ id);
        }
        return userRepo.getListenedSongs(id);
    }

    @Transactional 
    public Song addListenedSong(Long userId, Long songId){
        Optional<User> user = userRepo.findById(userId);
        Optional<Song> song = songRepo.findById(songId);
        LocalDate listenDate = LocalDate.now();
        if(user.isEmpty()){
            throw new IllegalStateException("user not found: "+ userId);
        }else if(song.isEmpty()){
            throw new IllegalStateException("song not found: "+ songId);
        }
        userRepo.addListenedSong(userId, songId, listenDate);
        return song.get();
    }

    @Transactional 
    public Song deleteListenedSong(Long userId, Long songId){
        Optional<User> user = userRepo.findById(userId);
        Optional<Song> song = songRepo.findById(songId);
        if(user.isEmpty()){
            throw new IllegalStateException("user not found: "+ userId);
        }else if(song.isEmpty()){
            throw new IllegalStateException("song not found: "+ songId);
        }
        userRepo.deleteListenedSong(userId, songId);
        return song.get();
    }

    public List<Rates> getRatedSongs(Long id){
        if(userRepo.findById(id).isEmpty()){
            throw new IllegalStateException("user not found: "+ id);
        }
        return userRepo.getRatedSongs(id);
    }

    @Transactional 
    public Song addRatedSong(Long userId, Long songId, Short rating){
        Optional<User> user = userRepo.findById(userId);
        Optional<Song> song = songRepo.findById(songId);
        if(user.isEmpty()){
            throw new IllegalStateException("user not found: "+ userId);
        }else if(song.isEmpty()){
            throw new IllegalStateException("song not found: "+ songId);
        }else if(rating > 5 || rating < 1){
            throw new IllegalStateException("rating '" + rating + "' not between 1-5");
        }
        userRepo.addRatedSong(userId, songId, rating);
        return song.get();
    }

    @Transactional 
    public Song deleteRatedSong(Long userId, Long songId){
        Optional<User> user = userRepo.findById(userId);
        Optional<Song> song = songRepo.findById(songId);
        if(user.isEmpty()){
            throw new IllegalStateException("user not found: "+ userId);
        }else if(song.isEmpty()){
            throw new IllegalStateException("song not found: "+ songId);
        }
        userRepo.deleteRatedSong(userId, songId);
        return song.get();
    }
    
    public User findUserByUsername(String username){
        return userRepo.findUserByUsername(username);
    }

    @Transactional
    public User login(String username, String password) {
        if (username == null || password == null) {
            throw new IllegalStateException("username or password is empty");
        }

        User user = userRepo.findUserByUsername(username);

        if (user == null || !User.checkPassword(password, user.getUserPassword())) {
            throw new IllegalStateException("user not found for this Username" + username);
        }

        user.setLastAccessDate(LocalDate.now());
        userRepo.save(user);

        return user;
    }

    public List<Playlist> getPlaylistsByUser(long id){
        if(userRepo.findById(id).isEmpty()){
            throw new IllegalStateException("user not found: "+ id);
        }
        return userRepo.findPlaylistsOfuser(id);
    }

    @Transactional
    public void hasExisitngPasswords(){
        List<User> users = userRepo.findAll();
        for (User user : users) {
            String password = user.getUserPassword();
            if (password == null || password.matches("\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}")) {
                continue;
            }
            String hashedPassword = User.hashPassword(password);
            userRepo.updateUserPassword(user.getUserId(), hashedPassword);
    
        }
    }

    public List<Artist> getTop10Artists(long id){
        if(userRepo.findById(id).isEmpty()){
            throw new IllegalStateException("user not found: "+ id);
        }
        return userRepo.getTop10Artists(id);
    }

    public List<Song> getTop50SongsOfFollowers(long id){
        if(userRepo.findById(id).isEmpty()){
            throw new IllegalStateException("user not found: "+ id);
        }
        return userRepo.getTop50SongsOfFollowers(id);
    }


    public List<Song> getReccomendedSongs(long id){
        if(userRepo.findById(id).isEmpty()){
            throw new IllegalStateException("user not found: "+ id);
        }
        return userRepo.getRecomendedSongs(id);
    }
}
