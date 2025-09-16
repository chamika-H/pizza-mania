//package com.example.pizzamania;
//
//import android.content.Intent;
//import android.os.Bundle;
//import android.text.InputType;
//import android.widget.ArrayAdapter;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.ImageView;
//import android.widget.Spinner;
//import android.widget.Toast;
//
//import androidx.appcompat.app.AppCompatActivity;
//
//public class AdminLoginActivity extends AppCompatActivity {
//
//    EditText etUsername, etPassword;
//    ImageView ivTogglePassword;
//    Spinner spLocation;
//    Button btnLogin;
//    private boolean isPasswordVisible = false;
//
//    // Two allowed admins
//    private final String ADMIN1_USER = "colombo";
//    private final String ADMIN1_PASS = "1234";
//
//    private final String ADMIN2_USER = "galle";
//    private final String ADMIN2_PASS = "5678";
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_admin_login);
//
//        etUsername = findViewById(R.id.etUsername);
//        etPassword = findViewById(R.id.etPassword);
//        ivTogglePassword = findViewById(R.id.ivTogglePassword);
//        spLocation = findViewById(R.id.spLocation);
//        btnLogin = findViewById(R.id.btnLogin);
//
//        // Password eye toggle
//        ivTogglePassword.setOnClickListener(v -> {
//            if (isPasswordVisible) {
//                etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
//                ivTogglePassword.setImageResource(R.drawable.ic_eye);
//                isPasswordVisible = false;
//            } else {
//                etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
//                ivTogglePassword.setImageResource(R.drawable.ic_eye_off);
//                isPasswordVisible = true;
//            }
//            etPassword.setSelection(etPassword.length()); // keep cursor at end
//        });
//
//        // Dropdown locations
//        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
//                android.R.layout.simple_spinner_item,
//                new String[]{"Colombo", "Galle"});
//        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
//        spLocation.setAdapter(adapter);
//
//        // Login button
//        btnLogin.setOnClickListener(v -> {
//            String user = etUsername.getText().toString().trim();
//            String pass = etPassword.getText().toString().trim();
//            String location = spLocation.getSelectedItem().toString();
//
//            if (user.equals(ADMIN1_USER) && pass.equals(ADMIN1_PASS)) {
//                if (location.equals("Colombo")) {
//                    Toast.makeText(this, "Welcome Admin (Colombo)", Toast.LENGTH_SHORT).show();
//                    navigateToMain();
//                } else {
//                    Toast.makeText(this, "Access Denied: Admin1 can only log in from Colombo!", Toast.LENGTH_LONG).show();
//                }
//            } else if (user.equals(ADMIN2_USER) && pass.equals(ADMIN2_PASS)) {
//                if (location.equals("Galle")) {
//                    Toast.makeText(this, "Welcome Admin (Galle)", Toast.LENGTH_SHORT).show();
//                    navigateToMain();
//                } else {
//                    Toast.makeText(this, "Access Denied: Admin2 can only log in from Galle!", Toast.LENGTH_LONG).show();
//                }
//            } else {
//                Toast.makeText(this, "Invalid Username/Password!", Toast.LENGTH_SHORT).show();
//            }
//        });
//    }
//
//    private void navigateToMain() {
//        Intent intent = new Intent(AdminLoginActivity.this, MainActivity.class);
//        startActivity(intent);
//        finish();
//    }
//}






package com.example.pizzamania;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AdminLoginActivity extends AppCompatActivity {

    EditText etUsername, etPassword;
    ImageView ivTogglePassword;
    Spinner spLocation;
    Button btnLogin;
    private boolean isPasswordVisible = false;

    // Two allowed admins
    private final String ADMIN1_USER = "colombo";
    private final String ADMIN1_PASS = "1234";

    private final String ADMIN2_USER = "galle";
    private final String ADMIN2_PASS = "5678";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        ivTogglePassword = findViewById(R.id.ivTogglePassword);
        spLocation = findViewById(R.id.spLocation);
        btnLogin = findViewById(R.id.btnLogin);

        // Password eye toggle
        ivTogglePassword.setOnClickListener(v -> {
            if (isPasswordVisible) {
                etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                ivTogglePassword.setImageResource(R.drawable.ic_eye);
                isPasswordVisible = false;
            } else {
                etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                ivTogglePassword.setImageResource(R.drawable.ic_eye_off);
                isPasswordVisible = true;
            }
            etPassword.setSelection(etPassword.length()); // keep cursor at end
        });

        // Dropdown locations
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Colombo", "Galle"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spLocation.setAdapter(adapter);

        // Login button
        btnLogin.setOnClickListener(v -> {
            String user = etUsername.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();
            String location = spLocation.getSelectedItem().toString();

            SharedPreferences prefs = getSharedPreferences("AdminPrefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();

            if (user.equals(ADMIN1_USER) && pass.equals(ADMIN1_PASS)) {
                if (location.equals("Colombo")) {
                    Toast.makeText(this, "Welcome Admin (Colombo)", Toast.LENGTH_SHORT).show();

                    // Save admin branch for filtering
                    editor.putString("admin_branch", "Colombo");
                    editor.apply();

                    navigateToMain();
                } else {
                    Toast.makeText(this, "Access Denied: Admin1 can only log in from Colombo!", Toast.LENGTH_LONG).show();
                }
            } else if (user.equals(ADMIN2_USER) && pass.equals(ADMIN2_PASS)) {
                if (location.equals("Galle")) {
                    Toast.makeText(this, "Welcome Admin (Galle)", Toast.LENGTH_SHORT).show();

                    // Save admin branch for filtering
                    editor.putString("admin_branch", "Galle");
                    editor.apply();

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
        finish();
    }
}
