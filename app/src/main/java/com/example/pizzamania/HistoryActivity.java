package com.example.pizzamania;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView rvOrders;
    private TextView tvNoOrders;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        rvOrders = findViewById(R.id.rvOrders);
        tvNoOrders = findViewById(R.id.tvNoOrders);
        rvOrders.setLayoutManager(new LinearLayoutManager(this));

        db = new DatabaseHelper(this);

        // Get logged-in user ID from the correct SharedPreferences
        SharedPreferences prefs = getSharedPreferences("PizzaManiaPrefs", MODE_PRIVATE);
        long userId = prefs.getLong("user_id", -1);

        if (userId == -1) {
            // User not logged in
            showEmptyState();
            return;
        }

        // Fetch orders for the currently logged-in user
        Cursor cursor = db.getOrdersByUser(userId);

        if (cursor != null && cursor.getCount() > 0) {
            OrderAdapter adapter = new OrderAdapter(cursor, orderId -> {
                Intent intent = new Intent(HistoryActivity.this, OrderDetailsActivity.class);
                intent.putExtra("order_id", orderId);
                startActivity(intent);
            });

            rvOrders.setAdapter(adapter);
            tvNoOrders.setVisibility(View.GONE);
            rvOrders.setVisibility(View.VISIBLE);
        } else {
            showEmptyState();
        }
    }

    private void showEmptyState() {
        tvNoOrders.setVisibility(View.VISIBLE);
        rvOrders.setVisibility(View.GONE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) db.close();
    }
}