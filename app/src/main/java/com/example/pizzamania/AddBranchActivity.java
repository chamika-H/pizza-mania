package com.example.pizzamania;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AddBranchActivity extends AppCompatActivity {

    EditText etName, etLocation, etPhone, etManager;
    Button btnSave;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_branch);

        etName = findViewById(R.id.etName);
        etLocation = findViewById(R.id.etLocation);
        etPhone = findViewById(R.id.etPhone);
        etManager = findViewById(R.id.etManager);
        btnSave = findViewById(R.id.btnSave);

        dbHelper = new DatabaseHelper(this);

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String location = etLocation.getText().toString();
            String phone = etPhone.getText().toString();
            String manager = etManager.getText().toString();

            if (dbHelper.insertBranch(name, location, phone, manager)) {
                Toast.makeText(this, "Branch added!", Toast.LENGTH_SHORT).show();
                finish(); // go back to view page
            } else {
                Toast.makeText(this, "Error adding branch", Toast.LENGTH_SHORT).show();
            }
        });
    }
}