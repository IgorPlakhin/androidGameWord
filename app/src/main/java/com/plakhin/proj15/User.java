package com.plakhin.proj15;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import androidx.annotation.NonNull;

@Entity(
        tableName = "users",
        indices = {
                @Index(value = "email", unique = true),
                @Index(value = "role_id")
        },

        foreignKeys = @ForeignKey(
                entity = com.plakhin.proj15.Role.class,
                parentColumns = "id",
                childColumns = "role_id"
        )

)
public class User {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "email")
    @NonNull
    public String email;

    @ColumnInfo(name = "password_hash")
    @NonNull
    public String passwordHash;

    @ColumnInfo(name = "display_name")
    @NonNull
    public String displayName;

    @ColumnInfo(name = "role_id")
    public int roleId = 2; // 2 = user

    @ColumnInfo(name = "email_verified_at")
    public Long emailVerifiedAt;

    @ColumnInfo(name = "is_active")
    public boolean isActive = true;

    @ColumnInfo(name = "created_at")
    public long createdAt;

    @ColumnInfo(name = "updated_at")
    public long updatedAt;

    public User(@NonNull String email, @NonNull String passwordHash, @NonNull String displayName) {
        long now = System.currentTimeMillis();
        this.email = email;
        this.passwordHash = passwordHash;
        this.displayName = displayName;
        this.createdAt = now;
        this.updatedAt = now;
    }

    // пустой конструктор обязателен для Room
    public User() {}
}
