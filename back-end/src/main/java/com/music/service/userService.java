package com.music.service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import com.music.persistance.userRepo;

import jakarta.transaction.Transactional;

import com.music.entity.User;

import java.time.LocalDate;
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
        return  userRepo.save(user);
    }

    
    public User findUserByUsername(String username){
        return userRepo.findUserByUsername(username);
    }

    @Transactional
    public boolean login(String username, String password) {
        if (username == null || password == null) {
            return false;
        }

        User user = userRepo.findUserByUsername(username);

        if (user == null || !password.equals(user.getUserPassword())) {
            return false;
        }

        user.setLastAccessDate(LocalDate.now());
        userRepo.save(user);

        return true;
    }
}
