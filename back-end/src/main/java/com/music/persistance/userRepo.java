package com.music.persistance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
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

    @Query("SELECT u from User u WHERE u.username =?1")
    User findUserByUsername(String username);

    @Query(value = "SELECT userpassword FROM appuser WHERE username= :username", nativeQuery = true)
    String findPasswordByUsername(@Param ("username")String username);

    
}
    

