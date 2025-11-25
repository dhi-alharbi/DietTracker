package com.example.diettracker;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.concurrent.Executors;

public class MealAdapter extends RecyclerView.Adapter<MealAdapter.MealViewHolder> {

    private ArrayList<Meal> mealsList;
    private Context context;
    private OnMealDeleteListener deleteListener;

    public interface OnMealDeleteListener {
        void onMealDeleted();
    }

    public MealAdapter(Context context, ArrayList<Meal> mealsList, OnMealDeleteListener listener) {
        this.context = context;
        this.mealsList = mealsList;
        this.deleteListener = listener;
    }

    @NonNull
    @Override
    public MealViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_meal, parent, false);
        return new MealViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MealViewHolder holder, int position) {
        Meal meal = mealsList.get(position);

        holder.tvMealName.setText(meal.name);
        holder.tvMealDescription.setText(meal.description);
        holder.tvMealCalories.setText(String.valueOf(meal.calories));

        // Set meal icon based on name
        if (meal.name.toLowerCase().contains("breakfast")) {
            holder.tvMealIcon.setText("🍳");
        } else if (meal.name.toLowerCase().contains("lunch")) {
            holder.tvMealIcon.setText("🍗");
        } else if (meal.name.toLowerCase().contains("dinner")) {
            holder.tvMealIcon.setText("🍝");
        } else {
            holder.tvMealIcon.setText("🍽️");
        }

        // Delete button click - DIALOG WINDOW HERE
        holder.btnDeleteMeal.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Delete Meal");
            builder.setMessage("Are you sure you want to delete " + meal.name + "?");

            builder.setPositiveButton("Delete", (dialog, which) -> {
                // Delete from database
                AppDatabase db = AppDatabase.getDatabase(context);
                Executors.newSingleThreadExecutor().execute(() -> {
                    db.mealDao().deleteMeal(meal);

                    ((MainActivity) context).runOnUiThread(() -> {
                        mealsList.remove(position);
                        notifyItemRemoved(position);
                        notifyItemRangeChanged(position, mealsList.size());
                        Toast.makeText(context, "Meal deleted successfully", Toast.LENGTH_SHORT).show();

                        if (deleteListener != null) {
                            deleteListener.onMealDeleted();
                        }
                    });
                });
            });

            builder.setNegativeButton("Cancel", (dialog, which) -> {
                dialog.dismiss();
                Toast.makeText(context, "Delete cancelled", Toast.LENGTH_SHORT).show();
            });

            builder.show();
        });
    }

    @Override
    public int getItemCount() {
        return mealsList.size();
    }

    public static class MealViewHolder extends RecyclerView.ViewHolder {
        TextView tvMealIcon, tvMealName, tvMealDescription, tvMealCalories;
        ImageView btnDeleteMeal;

        public MealViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMealIcon = itemView.findViewById(R.id.tvMealIcon);
            tvMealName = itemView.findViewById(R.id.tvMealName);
            tvMealDescription = itemView.findViewById(R.id.tvMealDescription);
            tvMealCalories = itemView.findViewById(R.id.tvMealCalories);
            btnDeleteMeal = itemView.findViewById(R.id.btnDeleteMeal);
        }
    }
}