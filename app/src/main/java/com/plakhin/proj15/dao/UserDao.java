package com.plakhin.proj15.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.plakhin.proj15.User;

@Dao
public interface UserDao {

    @Insert
    void insertUser(User user);

    @Query("SELECT * FROM users WHERE email = :email AND password_hash = :passwordHash LIMIT 1")
    User getUserByCredentials(String email, String passwordHash);

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    User getUserByEmail(String email);

    @Query("UPDATE users SET password_hash = :passwordHash WHERE id = :userId")
    void updatePassword(int userId, String passwordHash);
}
