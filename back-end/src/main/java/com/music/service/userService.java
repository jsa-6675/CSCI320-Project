package com.music.service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.music.persistance.userRepo;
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
     

}
