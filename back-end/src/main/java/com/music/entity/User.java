package com.music.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.List;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.music.service.userService;

import jakarta.persistence.PrePersist;

@Entity
@Table(name = "appuser")
public class User{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column (nullable =  false, name = "userid")
    private Long userId;

    @Column(nullable =  false, name = "firstname")
    private String firstName;

    @Column(nullable = false, name = "lastname")
    private String lastName;

    @Column(nullable = false, name = "username")
    private String username;

    @Column(nullable = false, name = "lastaccesseddate")
    private LocalDate lastAccessDate;

    @Column(nullable = false , name = "createdate")
    private LocalDate createDate;

    @Column(nullable = false , name = "userpassword")
    private String userPassword;

    @Column(nullable = false, name = "email")
    private String email;

    protected User() {
    }

    public User(Long userId, String firstName, String lastName, String username,
        LocalDate lastAccessDate, LocalDate createDate, String userPassword, String email) {
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.lastAccessDate = lastAccessDate;
        this.createDate = createDate;
        this.userPassword = hashPassword(userPassword);
        this.email = email;
    }

    public User(Long userId, String firstName, String lastName, String username, String userPassword, String email) {
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.lastAccessDate = LocalDate.now();
        this.createDate = LocalDate.now();
        this.userPassword = hashPassword(userPassword);
        this.email = email;
    }

    @PrePersist
    private void setDefaultDates() {
        LocalDate today = LocalDate.now();
        if (lastAccessDate == null) {
            lastAccessDate = today;
        }
        if (createDate == null) {
            createDate = today;
        }
    }

    public Long getUserId() {
        return userId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getUsername() {
        return username;
    }

    public LocalDate getLastAccessDate() {
        return lastAccessDate;
    }

    public LocalDate getCreateDate() {
        return createDate;
    }

    public String getUserPassword() {
        return userPassword;
    }

    public String getEmail() {
        return email;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setLastAccessDate(LocalDate lastAccessDate) {
        this.lastAccessDate = lastAccessDate;
    }

    public void setCreateDate(LocalDate createDate) {
        this.createDate = createDate;
    }

    public void setUserPassword(String userPassword) {
        this.userPassword = hashPassword(userPassword);
    }

    public void setEmail(String email) {
        this.email = email;
    }

    static BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(10);
    public static String hashPassword(String password) {
        return encoder.encode(password);
    }

    public static boolean checkPassword(String password, String hashedPassword) {
        return encoder.matches(password, hashedPassword);
    }

    

}
