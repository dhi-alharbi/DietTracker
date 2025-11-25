package com.example.diettracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity implements MealAdapter.OnMealDeleteListener {

    private RecyclerView recyclerViewMeals;
    private MealAdapter mealAdapter;
    private ArrayList<Meal> mealsList;

    private TextView tvGreeting, tvDate, tvCaloriesConsumed, tvCaloriesGoal, tvCaloriesRemaining;
    private TextView tvProtein, tvCarbs, tvFats;
    private ProgressBar progressCalories;
    private Button btnAddMeal;
    private ImageView imgProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        tvGreeting = findViewById(R.id.tvGreeting);
        tvDate = findViewById(R.id.tvDate);
        tvCaloriesConsumed = findViewById(R.id.tvCaloriesConsumed);
        tvCaloriesGoal = findViewById(R.id.tvCaloriesGoal);
        tvCaloriesRemaining = findViewById(R.id.tvCaloriesRemaining);
        tvProtein = findViewById(R.id.tvProtein);
        tvCarbs = findViewById(R.id.tvCarbs);
        tvFats = findViewById(R.id.tvFats);
        progressCalories = findViewById(R.id.progressCalories);
        btnAddMeal = findViewById(R.id.btnAddMeal);
        imgProfile = findViewById(R.id.imgProfile);
        recyclerViewMeals = findViewById(R.id.recyclerViewMeals);

        // Set date
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.ENGLISH);
        tvDate.setText(sdf.format(new Date()));

        // Setup RecyclerView
        mealsList = new ArrayList<>();
        recyclerViewMeals.setLayoutManager(new LinearLayoutManager(this));
        mealAdapter = new MealAdapter(this, mealsList, this);
        recyclerViewMeals.setAdapter(mealAdapter);

        // Load meals from database
        loadMeals();

        // Add Meal button
        btnAddMeal.setOnClickListener(v -> {
            Toast.makeText(this, "Opening Add Meal screen", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(MainActivity.this, AddMealActivity.class));
        });

        // Profile button
        imgProfile.setOnClickListener(v -> {
            Toast.makeText(this, "Opening Profile", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(MainActivity.this, ProfileActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload meals when returning to this activity
        loadMeals();
    }

    private void loadMeals() {
        AppDatabase db = AppDatabase.getDatabase(getApplicationContext());

        Executors.newSingleThreadExecutor().execute(() -> {
            List<Meal> meals = db.mealDao().getAllMeals();

            runOnUiThread(() -> {
                mealsList.clear();
                mealsList.addAll(meals);
                mealAdapter.notifyDataSetChanged();

                // Calculate totals
                calculateTotals();

                if (mealsList.isEmpty()) {
                    Toast.makeText(this, "No meals added yet. Add your first meal!", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void calculateTotals() {
        int totalCalories = 0;
        int totalProtein = 0;
        int totalCarbs = 0;
        int totalFats = 0;

        for (Meal meal : mealsList) {
            totalCalories += meal.calories;
            totalProtein += meal.protein;
            totalCarbs += meal.carbs;
            totalFats += meal.fats;
        }

        // Update UI
        tvCaloriesConsumed.setText(String.valueOf(totalCalories));
        tvProtein.setText(totalProtein + "g");
        tvCarbs.setText(totalCarbs + "g");
        tvFats.setText(totalFats + "g");

        // Calculate remaining calories (goal is 2000)
        int caloriesGoal = 2000;
        int remaining = caloriesGoal - totalCalories;
        tvCaloriesRemaining.setText(remaining + " kcal remaining");

        // Update progress bar
        int progress = (int) ((totalCalories / (float) caloriesGoal) * 100);
        progressCalories.setProgress(Math.min(progress, 100));
    }

    @Override
    public void onMealDeleted() {
        // Reload meals after deletion
        loadMeals();
        Toast.makeText(this, "Totals updated", Toast.LENGTH_SHORT).show();
    }
}