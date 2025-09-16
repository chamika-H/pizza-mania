package com.example.pizzamania;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AdminOrderDetailsActivity extends AppCompatActivity {

    private long orderId;
    private DatabaseHelper db;
    private Spinner spinnerStatus;
    private Button btnUpdate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_order_details);

        orderId = getIntent().getLongExtra("order_id", -1);
        db = new DatabaseHelper(this);

        spinnerStatus = findViewById(R.id.spinnerStatus);
        btnUpdate = findViewById(R.id.btnUpdate);

        btnUpdate.setOnClickListener(v -> {
            String status = spinnerStatus.getSelectedItem().toString();
            boolean updated = db.updateOrderStatus(orderId, status);
            if (updated) {
                Toast.makeText(this, "Status updated to " + status, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to update status", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
