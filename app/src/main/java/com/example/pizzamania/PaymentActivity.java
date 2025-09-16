package com.example.pizzamania;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.io.ByteArrayOutputStream;

public class PaymentActivity extends AppCompatActivity {

    private RadioGroup paymentMethods;
    private LinearLayout cardDetailsLayout;
    private EditText etCardNumber, etExpiry, etCvv;
    private Button btnConfirm;
    private long userId;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        dbHelper = new DatabaseHelper(this);

        paymentMethods = findViewById(R.id.paymentMethods);
        cardDetailsLayout = findViewById(R.id.cardDetailsLayout);
        etCardNumber = findViewById(R.id.etCardNumber);
        etExpiry = findViewById(R.id.etExpiry);
        etCvv = findViewById(R.id.etCvv);
        btnConfirm = findViewById(R.id.btnConfirm);

        // ✅ Get the correct userId from shared preferences
        SharedPreferences prefs = getSharedPreferences("PizzaManiaPrefs", MODE_PRIVATE);
        userId = prefs.getLong("user_id", -1);

        if (userId == -1) {
            Toast.makeText(this, "Error: User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Get totals and branch from intent
        double subtotal = getIntent().getDoubleExtra("subtotal", 0);
        double tax = getIntent().getDoubleExtra("tax", 0);
        double delivery = getIntent().getDoubleExtra("delivery", 0);
        double total = getIntent().getDoubleExtra("total", 0);
        String branch = getIntent().getStringExtra("branch");
        long orderId = getIntent().getLongExtra("order_id", -1);

        paymentMethods.setOnCheckedChangeListener((group, checkedId) ->
                cardDetailsLayout.setVisibility(checkedId == R.id.rbCard ? View.VISIBLE : View.GONE)
        );

        btnConfirm.setOnClickListener(v -> {
            int selectedId = paymentMethods.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(this, "Please select a payment method", Toast.LENGTH_SHORT).show();
                return;
            }

            String method = "Cash on Delivery";
            if (selectedId == R.id.rbCard) {
                if (etCardNumber.getText().toString().isEmpty() ||
                        etExpiry.getText().toString().isEmpty() ||
                        etCvv.getText().toString().isEmpty()) {
                    Toast.makeText(this, "Enter all card details", Toast.LENGTH_SHORT).show();
                    return;
                }
                method = "Card Payment";
            }

            showReceipt(orderId, method, branch, subtotal, tax, delivery, total);
        });
    }

    private void showReceipt(long orderId, String paymentMethod, String branch,
                             double subtotal, double tax, double delivery, double total) {

        // Get current user info
        User user = dbHelper.getUserById(userId);
        String name = (user != null && user.getUsername() != null) ? user.getUsername() : "N/A";
        String address = (user != null && user.getAddress() != null) ? user.getAddress() : "N/A";
        String phone = (user != null && user.getPhone() != null) ? user.getPhone() : "N/A";

        String time = java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());

        String receipt = "ORDER RECEIPT\n\n"
                + "Order ID: " + orderId + "\n"
                + "Branch: " + branch + "\n"
                + "Customer: " + name + "\n"
                + "Address: " + address + "\n"
                + "Phone: " + phone + "\n"
                + "Date: " + time + "\n"
                + "Payment: " + paymentMethod + "\n\n"
                + "Subtotal: Rs. " + String.format("%.2f", subtotal) + "\n"
                + "Tax: Rs. " + String.format("%.2f", tax) + "\n"
                + "Delivery: Rs. " + String.format("%.2f", delivery) + "\n\n"
                + "TOTAL: Rs. " + String.format("%.2f", total);

        new AlertDialog.Builder(this)
                .setTitle("Payment Successful")
                .setMessage(receipt)
                .setCancelable(false)
                .setPositiveButton("Go to Tracking", (dialog, which) -> {
                    Intent it = new Intent(PaymentActivity.this, TrackingActivity.class);
                    it.putExtra("order_id", orderId);
                    startActivity(it);
                    finish();
                })
                .show();
    }

    private byte[] bitmapToBytesFromPizza(Pizza pizza) {
        if (pizza == null) return null;

        if (pizza.getDbImage() != null && pizza.getDbImage().length > 0) {
            return pizza.getDbImage();
        } else if (pizza.getImageResId() != 0) {
            Bitmap bitmap = BitmapFactory.decodeResource(getResources(), pizza.getImageResId());
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
            return stream.toByteArray();
        } else {
            return null;
        }
    }
}
