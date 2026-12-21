package com.plakhin.proj15.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.plakhin.proj15.Role;

@Dao
public interface RoleDao {

    @Insert
    void insert(Role... roles);

    @Query("SELECT COUNT(*) FROM roles")
    int count();
}
