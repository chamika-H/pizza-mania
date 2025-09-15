package com.example.pizzamania;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class CustomerOrdersActivity extends AppCompatActivity {

    private Button btnManageOrders, btnOrderHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_orders);

        // Initialize buttons
        btnManageOrders = findViewById(R.id.btnManageOrders);
        btnOrderHistory = findViewById(R.id.btnOrderHistory);

        // Go to Manage Orders page
        btnManageOrders.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CustomerOrdersActivity.this, ManageOrdersActivity.class);
                startActivity(intent);
            }
        });

        // Go to Order History page
        btnOrderHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CustomerOrdersActivity.this, OrderHistoryActivity.class);
                startActivity(intent);
            }
        });
    }
}
