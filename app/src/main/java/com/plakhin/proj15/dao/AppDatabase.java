package com.plakhin.proj15.dao;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.plakhin.proj15.Role;
import com.plakhin.proj15.Question;
import com.plakhin.proj15.User;

@Database(
        entities = {User.class, Role.class, Question.class},
        version = 7,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    public abstract UserDao userDao();
    public abstract RoleDao roleDao();
    public abstract QuestionDao questionDao();

    public static synchronized AppDatabase getDatabase(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "proj15_db")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}
