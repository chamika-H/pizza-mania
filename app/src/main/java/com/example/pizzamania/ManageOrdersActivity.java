package com.example.pizzamania;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ManageOrdersActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private OrderAdapter adapter;
    private DatabaseHelper db;
    private String branch;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_order);

        db = new DatabaseHelper(this);

        // Get branch from intent
        branch = getIntent().getStringExtra("branch");
        if (branch == null) branch = "Galle"; // fallback

        recyclerView = findViewById(R.id.recyclerViewOrders);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadOrders();
    }

    private void loadOrders() {
        // Get all orders for this branch
        Cursor cursor = db.getOrdersByBranch(branch);

        // Create adapter using your existing constructor
        adapter = new OrderAdapter(cursor, orderId -> {
            // Open OrderDetailsActivity on item click
            Intent intent = new Intent(ManageOrdersActivity.this, OrderDetailsActivity.class);
            intent.putExtra("order_id", orderId);
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);
    }

    // Call this method if you want to update status programmatically
    private void updateOrderStatus(long orderId, String newStatus) {
        boolean success = db.updateOrderStatus((int) orderId, newStatus);
        if (success) {
            Toast.makeText(this, "Status updated to " + newStatus, Toast.LENGTH_SHORT).show();
            loadOrders(); // refresh list
        } else {
            Toast.makeText(this, "Failed to update status", Toast.LENGTH_SHORT).show();
        }
    }
}
