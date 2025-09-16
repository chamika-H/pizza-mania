package com.example.pizzamania;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class OrderDetailsActivity extends AppCompatActivity {

    private RecyclerView rvOrderItems;
    private TextView tvNoItems;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_details);

        rvOrderItems = findViewById(R.id.rvOrderItems);
        tvNoItems = findViewById(R.id.tvNoItems);
        rvOrderItems.setLayoutManager(new LinearLayoutManager(this));

        db = new DatabaseHelper(this);

        long orderId = getIntent().getLongExtra("order_id", -1);

        if (orderId != -1) {
            Cursor cursor = db.getOrderItems(orderId);
            if (cursor != null && cursor.getCount() > 0) {
                OrderItemAdapter adapter = new OrderItemAdapter(this, cursor);
                rvOrderItems.setAdapter(adapter);
                tvNoItems.setVisibility(View.GONE);
            } else {
                tvNoItems.setVisibility(View.VISIBLE);
            }
        } else {
            tvNoItems.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) db.close();
    }
}
