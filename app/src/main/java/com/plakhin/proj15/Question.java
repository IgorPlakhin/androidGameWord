package com.plakhin.proj15;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;



    @Entity(tableName = "question")
    public class Question {
        @PrimaryKey(autoGenerate = true)
        public int id;

        @NonNull
        @ColumnInfo(name = "difficulty")
        public String difficulty; // храним как String, ENUM в Room нет

        @NonNull
        @ColumnInfo(name = "category")
        public String category;

        @NonNull
        @ColumnInfo(name = "phrase")
        public String phrase;

        public Question(String difficulty, String category, String phrase) {
            this.difficulty = difficulty;
            this.category = category;
            this.phrase = phrase;
            // id не задаём — Room сам поставит
        }
    }







