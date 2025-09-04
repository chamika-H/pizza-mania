package com.example.pizzamania;

import android.content.Intent;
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

public class MainActivity extends AppCompatActivity {

    Button btnGoLogin;
    TextSwitcher textSwitcher;

    // 5 Cool intro texts
    String[] welcomeTexts = {
            "Get Ready for a Slice of Happiness! 🍕✨",
            "Your Pizza Adventure Starts Here! 🚀🍕",
            "Hot, Fresh & Delicious — Welcome! 🔥🍕",
            "Slice, Spice, and Everything Nice! 😎🍕",
            "Pizza Mania: Where Cravings Come Alive! 🎉🍕"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnGoLogin = findViewById(R.id.btnGoLogin);
        textSwitcher = findViewById(R.id.textSwitcher);

        // Set up TextSwitcher
        textSwitcher.setFactory(() -> {
            TextView tv = new TextView(MainActivity.this);
            tv.setTextSize(24);
            tv.setTextColor(Color.BLACK);
            tv.setGravity(Gravity.CENTER);
            tv.setShadowLayer(6, 2, 2, Color.parseColor("#000000"));
            return tv;
        });

        // Rotate texts every 3 seconds
        final Handler handler = new Handler();
        final int delay = 3000; // 3 seconds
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

        // Button click to go to LoginActivity
        btnGoLogin.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
        });

        ImageView logoImage = findViewById(R.id.logoImage);
        Button btnAdminLogin = findViewById(R.id.btnAdminLogin);

// Hide admin button by default
        btnAdminLogin.setVisibility(View.GONE);

// Show admin button only when logo is long pressed
        logoImage.setOnLongClickListener(v -> {
            btnAdminLogin.setVisibility(View.VISIBLE);
            return true;
        });

// Go to admin login page
        btnAdminLogin.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AdminLoginActivity.class);
            startActivity(intent);
        });

    }
}