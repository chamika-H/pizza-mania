package com.example.pizzamania;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AdminLoginActivity extends AppCompatActivity {

    EditText etUsername, etPassword;
    Spinner spLocation;
    Button btnLogin;

    // Two allowed admins
    private final String ADMIN1_USER = "admin_colombo";
    private final String ADMIN1_PASS = "1234";

    private final String ADMIN2_USER = "admin_galle";
    private final String ADMIN2_PASS = "5678";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        spLocation = findViewById(R.id.spLocation);
        btnLogin = findViewById(R.id.btnLogin);

        // Dropdown locations
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Colombo", "Galle"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spLocation.setAdapter(adapter);

        btnLogin.setOnClickListener(v -> {
            String user = etUsername.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();
            String location = spLocation.getSelectedItem().toString();

            if (user.equals(ADMIN1_USER) && pass.equals(ADMIN1_PASS)) {
                if (location.equals("Colombo")) {
                    Toast.makeText(this, "Welcome Admin 1 (Colombo)", Toast.LENGTH_SHORT).show();
                    navigateToMain();
                } else {
                    Toast.makeText(this, "Access Denied: Admin1 can only log in from Colombo!", Toast.LENGTH_LONG).show();
                }
            } else if (user.equals(ADMIN2_USER) && pass.equals(ADMIN2_PASS)) {
                if (location.equals("Galle")) {
                    Toast.makeText(this, "Welcome Admin 2 (Galle)", Toast.LENGTH_SHORT).show();
                    navigateToMain();
                } else {
                    Toast.makeText(this, "Access Denied: Admin2 can only log in from Galle!", Toast.LENGTH_LONG).show();
                }
            } else {
                Toast.makeText(this, "Invalid Username/Password!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void navigateToMain() {
        Intent intent = new Intent(AdminLoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish(); // close login screen so user can't go back
    }
}
