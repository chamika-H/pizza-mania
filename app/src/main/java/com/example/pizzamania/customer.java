package com.example.pizzamania;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextSwitcher;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class customer extends AppCompatActivity {

    private Button btnGoLogin;
    private Button btnAdminLogin;
    private TextSwitcher textSwitcher;
    private ImageView logoImage;

    private final String[] welcomeTexts = {
            "Get Ready for a Slice of Happiness! 🍕✨",
            "Your Pizza Adventure Starts Here! 🚀🍕",
            "Hot, Fresh & Delicious — Welcome! 🔥🍕",
            "Slice, Spice, and Everything Nice! 😎🍕",
            "Pizza Mania: Where Cravings Come Alive! 🎉🍕"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ✅ Check if user is already logged in
        SharedPreferences prefs = getSharedPreferences("PizzaManiaPrefs", MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);

        if (isLoggedIn) {
            // Skip this screen → go to MenuActivity
            Intent intent = new Intent(customer.this, MenuActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        // Otherwise show the intro screen
        setContentView(R.layout.activity_customer);

        btnGoLogin = findViewById(R.id.btnGoLogin);
        btnAdminLogin = findViewById(R.id.btnAdminLogin);
        textSwitcher = findViewById(R.id.textSwitcher);
        logoImage = findViewById(R.id.logoImage);

        // Set up TextSwitcher
        textSwitcher.setFactory(() -> {
            TextView tv = new TextView(customer.this);
            tv.setTextSize(24);
            tv.setTextColor(Color.WHITE);
            tv.setGravity(Gravity.CENTER);
            tv.setShadowLayer(6, 2, 2, Color.parseColor("#99000000"));
            return tv;
        });

        // Rotate texts every 3 seconds
        final Handler handler = new Handler();
        final int delay = 3000;
        final int[] index = {0};

        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                textSwitcher.setText(welcomeTexts[index[0]]);
                index[0] = (index[0] + 1) % welcomeTexts.length;
                handler.postDelayed(this, delay);
            }
        };
        handler.post(runnable);

        // User login button
        btnGoLogin.setOnClickListener(v -> {
            Intent intent = new Intent(customer.this, LoginActivity.class);
            startActivity(intent);
        });

        // Hide admin button initially
        btnAdminLogin.setVisibility(View.GONE);

        // Reveal admin button on long press of logo
        logoImage.setOnLongClickListener(v -> {
            btnAdminLogin.setVisibility(View.VISIBLE);
            return true;
        });

        // Admin login button click
        btnAdminLogin.setOnClickListener(v -> {
            Intent intent = new Intent(customer.this, AdminLoginActivity.class);
            startActivity(intent);
        });
    }
}
