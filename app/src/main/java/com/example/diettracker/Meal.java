package com.example.diettracker;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "meals")
public class Meal {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    public String description;
    public String date;

    public int calories;
    public int protein;
    public int carbs;
    public int fats;
}
