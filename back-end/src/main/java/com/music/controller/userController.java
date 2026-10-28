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
    public User getUser(@PathVariable("id") long id){
        return userService.getUser(id);
    }

    @DeleteMapping("/{id}")
    public User deleteUser(@PathVariable("id") long id){
        return userService.deletUser(id);
    }

    @PostMapping
    public User addUser(@RequestBody User user){
        return userService.addUser(user);
    }

    @GetMapping("/email/{email}")
    public User findUserByEmail(@PathVariable("email") String email){
        return userService.findUserByEmail(email);
    }

    @PutMapping
    public User updateUser(@RequestBody User user){
        return(userService.updateUser(user));
    }

    @GetMapping("/username/{username}")
    public User findUserByUsername(@PathVariable("username") String username){
        return userService.findUserByUsername(username);
    }

   @PostMapping("/login")
   public boolean login(@RequestParam("username") String username, @RequestParam("password") String password){
        return userService.login(username, password);
   }

}

 