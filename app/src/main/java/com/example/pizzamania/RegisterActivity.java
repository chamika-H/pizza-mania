//
//package com.example.pizzamania;
//
//import android.content.Intent;
//import android.os.Bundle;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.appcompat.app.AppCompatActivity;
//
//public class RegisterActivity extends AppCompatActivity {
//
//    EditText etEmail, etUsername, etPassword, etAddress, etPhone;
//    Button btnRegister;
//    TextView tvLogin;
//    DatabaseHelper db;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_register);
//
//        db = new DatabaseHelper(this);
//
//        // Initialize all fields
//        etEmail = findViewById(R.id.etEmail);
//        etUsername = findViewById(R.id.etUsername);
//        etPassword = findViewById(R.id.etPassword);
//        etAddress = findViewById(R.id.etAddress);
//        etPhone = findViewById(R.id.etPhone);
//        btnRegister = findViewById(R.id.btnRegister);
//        tvLogin = findViewById(R.id.tvLogin);
//
//        btnRegister.setOnClickListener(v -> {
//            String email = etEmail.getText().toString().trim();
//            String user = etUsername.getText().toString().trim();
//            String pass = etPassword.getText().toString().trim();
//            String address = etAddress.getText().toString().trim();
//            String phone = etPhone.getText().toString().trim();
//
//            if (email.isEmpty() || user.isEmpty() || pass.isEmpty() || address.isEmpty() || phone.isEmpty()) {
//                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
//            } else {
//                boolean inserted = db.insertData(email, user, pass, address, phone);
//                if (inserted) {
//                    Toast.makeText(this, "Registered Successfully", Toast.LENGTH_SHORT).show();
//                    startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
//                    finish();
//                } else {
//                    Toast.makeText(this, "Registration Failed", Toast.LENGTH_SHORT).show();
//                }
//            }
//        });
//
//        tvLogin.setOnClickListener(v ->
//                startActivity(new Intent(RegisterActivity.this, LoginActivity.class))
//        );
//    }
//}





package com.example.pizzamania;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    EditText etEmail, etUsername, etPassword, etAddress, etPhone;
    Button btnRegister;
    TextView tvLogin;
    ImageView ivTogglePassword;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = new DatabaseHelper(this);

        // Initialize all fields
        etEmail = findViewById(R.id.etEmail);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etAddress = findViewById(R.id.etAddress);
        etPhone = findViewById(R.id.etPhone);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);
        ivTogglePassword = findViewById(R.id.ivTogglePassword);

        // Register button click
        btnRegister.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String user = etUsername.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();
            String address = etAddress.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();

            // Validations
            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(user) || TextUtils.isEmpty(pass)
                    || TextUtils.isEmpty(address) || TextUtils.isEmpty(phone)) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            } else if (!email.endsWith("@gmail.com")) {
                Toast.makeText(this, "Email must end with @gmail.com", Toast.LENGTH_SHORT).show();
            } else if (phone.length() != 10 || !TextUtils.isDigitsOnly(phone)) {
                Toast.makeText(this, "Phone must be 10 digits", Toast.LENGTH_SHORT).show();
            } else {
                boolean inserted = db.insertData(email, user, pass, address, phone);
                if (inserted) {
                    Toast.makeText(this, "Registered Successfully", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                    finish();
                } else {
                    Toast.makeText(this, "Registration Failed", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Login text click
        tvLogin.setOnClickListener(v ->
                startActivity(new Intent(RegisterActivity.this, LoginActivity.class))
        );

        // Toggle password visibility
        ivTogglePassword.setOnClickListener(v -> {
            if (etPassword.getInputType() == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)) {
                etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                ivTogglePassword.setImageResource(R.drawable.ic_eye_off);
            } else {
                etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                ivTogglePassword.setImageResource(R.drawable.ic_eye);
            }
            etPassword.setSelection(etPassword.length()); // keep cursor at the end
        });
    }
}
