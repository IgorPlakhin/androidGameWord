package com.plakhin.proj15.dao;


import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.plakhin.proj15.Question;

import java.util.List;

@Dao
    public interface QuestionDao {
        @Insert
        void insert(Question... questions);

        @Query("SELECT * FROM question WHERE difficulty = :diff AND category = :cat ORDER BY RANDOM() LIMIT 1")
        Question getRandomQuestion(String diff, String cat);
    @Query("SELECT COUNT(*) FROM question")
    int getCount();
    @Query("SELECT * FROM question WHERE difficulty = :difficulty AND category = :category")
    List<Question> getQuestions(String difficulty, String category);
    @Query("DELETE FROM question")
    void clearAll();

}

