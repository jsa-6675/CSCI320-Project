package com.music.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.music.entity.User;
import com.music.persistance.userRepo;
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
}

 