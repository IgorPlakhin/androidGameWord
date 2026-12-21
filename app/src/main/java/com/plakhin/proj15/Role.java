package com.plakhin.proj15;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "roles")
public class Role {

    @PrimaryKey
    public int id;

    @NonNull
    public String name;

    @NonNull
    public String title;

    public Role() {}

    public Role(int id, @NonNull String name, @NonNull String title) {
        this.id = id;
        this.name = name;
        this.title = title;
    }
}
