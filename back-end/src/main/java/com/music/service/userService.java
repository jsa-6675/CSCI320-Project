package com.music.service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import com.music.persistance.userRepo;

import jakarta.transaction.Transactional;

import com.music.entity.Song;
import com.music.entity.User;
import java.util.List;

@Service 
public class userService {
    private final userRepo userRepo;

    @Autowired
    public userService(userRepo userRepo){
        this.userRepo = userRepo;
    }

    public List<User> getUsers(){
        return userRepo.findAll();
    }
     
    public User getUser(Long id){
        return userRepo.findUserbyId(id);
    }

    @Transactional 
    public User deletUser(Long id){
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

    public User updateUser(User user){
        return userRepo.save(user);
    }

    public List<User> getUsersFollowingUser(Long id){
        if(userRepo.findById(id).isEmpty()){
            throw new IllegalStateException("user not found: "+ id);
        }
        return userRepo.getUsersFollowingUser(id);
    }

    public List<Song> getListenedSongs(Long id){
        if(userRepo.findById(id).isEmpty()){
            throw new IllegalStateException("user not found: "+ id);
        }
        return userRepo.getListenedSongs(id);
    }
}
