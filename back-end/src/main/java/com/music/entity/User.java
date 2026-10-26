package com.music.entity;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;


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

    protected User() {
    }

    public User(Long userId, String firstName, String lastName, String username,
        LocalDate lastAccessDate, LocalDate createDate, String userPassword) {
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.lastAccessDate = lastAccessDate;
        this.createDate = createDate;
        this.userPassword = userPassword;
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

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    public String getUserPassword() {
        return userPassword;
    }
}
