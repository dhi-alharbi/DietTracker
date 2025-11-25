package com.example.diettracker;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.Executors;

public class AddMealActivity extends AppCompatActivity {

    private EditText etMealName, etMealDescription, etCalories, etProtein, etCarbs, etFats;
    private Button btnSaveMeal, btnCancel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_meal);

        etMealName = findViewById(R.id.etMealName);
        etMealDescription = findViewById(R.id.etMealDescription);
        etCalories = findViewById(R.id.etCalories);
        etProtein = findViewById(R.id.etProtein);
        etCarbs = findViewById(R.id.etCarbs);
        etFats = findViewById(R.id.etFats);
        btnSaveMeal = findViewById(R.id.btnSaveMeal);
        btnCancel = findViewById(R.id.btnCancel);

        AppDatabase db = AppDatabase.getDatabase(getApplicationContext());

        btnSaveMeal.setOnClickListener(v -> {
            String mealName = etMealName.getText().toString().trim();
            String description = etMealDescription.getText().toString().trim();
            String caloriesStr = etCalories.getText().toString().trim();
            String proteinStr = etProtein.getText().toString().trim();
            String carbsStr = etCarbs.getText().toString().trim();
            String fatsStr = etFats.getText().toString().trim();

            if (mealName.isEmpty() || caloriesStr.isEmpty()) {
                Toast.makeText(this, "Please enter at least the meal name and calories", Toast.LENGTH_SHORT).show();
                return;
            }

            Meal meal = new Meal();
            meal.name = mealName;
            meal.description = description;
            meal.calories = Integer.parseInt(caloriesStr);
            meal.protein = proteinStr.isEmpty() ? 0 : Integer.parseInt(proteinStr);
            meal.carbs = carbsStr.isEmpty() ? 0 : Integer.parseInt(carbsStr);
            meal.fats = fatsStr.isEmpty() ? 0 : Integer.parseInt(fatsStr);

            Executors.newSingleThreadExecutor().execute(() -> {
                db.mealDao().insertMeal(meal);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Meal saved!", Toast.LENGTH_SHORT).show();
                    finish();
                });
            });
        });

        btnCancel.setOnClickListener(v -> finish());
    }
}
