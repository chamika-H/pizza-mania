package com.example.pizzamania;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pizzamania.R;

public class UserOrderActivity extends AppCompatActivity {

    Button btnActiveOrder, btnOrderHistory;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_order);

        btnActiveOrder = findViewById(R.id.btnActiveOrder);
        btnOrderHistory = findViewById(R.id.btnOrderHistory);

        // get user_id from intent
        userId = getIntent().getIntExtra("user_id", -1);

        btnActiveOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(UserOrderActivity.this, TrackingActivity.class);
                intent.putExtra("user_id", userId);
                startActivity(intent);
            }
        });

        btnOrderHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(UserOrderActivity.this, HistoryActivity.class);
                intent.putExtra("user_id", userId);
                startActivity(intent);
            }
        });
    }
}
