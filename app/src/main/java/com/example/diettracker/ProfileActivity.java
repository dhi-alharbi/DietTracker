package com.example.diettracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {
    Button btnLogout, btnEditProfile, btnAddMeal, btnViewMeals;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        btnAddMeal = findViewById(R.id.btnAddMeal);
        btnLogout = findViewById(R.id.btnLogout);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnViewMeals = findViewById(R.id.btnViewMeals);

        btnAddMeal.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, AddMealActivity.class);
            startActivity(intent);
        });
        btnViewMeals.setOnClickListener(v -> {
            Toast.makeText(this, "Opening Meals Dashboard", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(ProfileActivity.this, MainActivity.class));
        });
        btnEditProfile.setOnClickListener(v ->
                Toast.makeText(this, "Edit Profile feature coming soon!", Toast.LENGTH_SHORT).show()
        );
        btnLogout.setOnClickListener(v -> {
            Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
            finish();
        });
    }
}
