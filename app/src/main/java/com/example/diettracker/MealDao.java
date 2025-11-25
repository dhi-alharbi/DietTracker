package com.example.diettracker;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface MealDao {

    @Insert
    void insertMeal(Meal meal);

    @Query("SELECT * FROM meals")
    List<Meal> getAllMeals();

    @Delete
    void deleteMeal(Meal meal);
}