package com.example.pizzamania;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class EditBranchActivity extends AppCompatActivity {

    EditText etName, etLocation, etPhone, etManager;
    Button btnUpdate;
    DatabaseHelper dbHelper;

    int branchId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_branch);

        etName = findViewById(R.id.etName);
        etLocation = findViewById(R.id.etLocation);
        etPhone = findViewById(R.id.etPhone);
        etManager = findViewById(R.id.etManager);
        btnUpdate = findViewById(R.id.btnUpdate);

        dbHelper = new DatabaseHelper(this);

        // Get data from Intent
        Intent intent = getIntent();
        branchId = intent.getIntExtra("id", -1);
        etName.setText(intent.getStringExtra("name"));
        etLocation.setText(intent.getStringExtra("location"));
        etPhone.setText(intent.getStringExtra("phone"));
        etManager.setText(intent.getStringExtra("manager"));

        btnUpdate.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String location = etLocation.getText().toString();
            String phone = etPhone.getText().toString();
            String manager = etManager.getText().toString();

            if(dbHelper.updateBranch(branchId, name, location, phone, manager)) {
                Toast.makeText(this, "Branch updated!", Toast.LENGTH_SHORT).show();
                finish(); // go back to View Branch page
            } else {
                Toast.makeText(this, "Error updating branch", Toast.LENGTH_SHORT).show();
            }
        });
    }
}