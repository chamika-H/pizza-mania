package com.example.pizzamania;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AdminHistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private OrdersAdapter adapter;
    private List<Order> ordersList;
    private DatabaseHelper db;

    private Button btnSelectDate;
    private TextView tvSelectedDate;

    private String selectedDate = ""; // Format: YYYY-MM-DD
    private String adminBranch = ""; // branch of logged-in admin

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_history);

        recyclerView = findViewById(R.id.recyclerViewOrders);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        btnSelectDate = findViewById(R.id.btnSelectDate);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);

        db = new DatabaseHelper(this);
        ordersList = new ArrayList<>();

        // Get admin branch from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("AdminPrefs", MODE_PRIVATE);
        adminBranch = prefs.getString("admin_branch", "");

        setupDatePicker();

        adapter = new OrdersAdapter(ordersList, order -> showChangeStatusDialog(order));
        recyclerView.setAdapter(adapter);

        // Load orders initially
        loadOrders();
    }

    private void setupDatePicker() {
        btnSelectDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            DatePickerDialog dialog = new DatePickerDialog(this,
                    (view, year, month, dayOfMonth) -> {
                        selectedDate = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
                        tvSelectedDate.setText("Date: " + selectedDate);
                        loadOrders();
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH));
            dialog.show();
        });
    }

    private void loadOrders() {
        ordersList.clear();

        // Get filtered orders by admin branch and optional selected date
        Cursor cursor = db.getOrdersFiltered(adminBranch, selectedDate);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int orderId = cursor.getInt(cursor.getColumnIndexOrThrow("order_id"));
                String branch = cursor.getString(cursor.getColumnIndexOrThrow("branch"));
                double total = cursor.getDouble(cursor.getColumnIndexOrThrow("total"));
                String time = cursor.getString(cursor.getColumnIndexOrThrow("time"));
                String status = cursor.getString(cursor.getColumnIndexOrThrow("status"));
                long userId = cursor.getLong(cursor.getColumnIndexOrThrow("user_id"));
                String customerName = cursor.getString(cursor.getColumnIndexOrThrow("customer_name"));
                String customerAddress = cursor.getString(cursor.getColumnIndexOrThrow("customer_address"));
                String customerPhone = cursor.getString(cursor.getColumnIndexOrThrow("customer_phone"));

                ordersList.add(new Order(orderId, branch, total, time, status,
                        userId, customerName, customerAddress, customerPhone));
            } while (cursor.moveToNext());
        }

        if (cursor != null) cursor.close();
        adapter.notifyDataSetChanged();
    }

    private void showChangeStatusDialog(Order order) {
        String[] statuses = {"PLACED", "BAKING", "DISPATCHED", "DELIVERED"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Change Order Status");
        builder.setSingleChoiceItems(statuses, -1, null);
        builder.setPositiveButton("Update", (dialog, which) -> {
            int selectedPosition = ((AlertDialog) dialog).getListView().getCheckedItemPosition();
            if (selectedPosition != -1) {
                String newStatus = statuses[selectedPosition];
                db.updateOrderStatus(order.getOrderId(), newStatus);
                order.setStatus(newStatus);
                adapter.notifyDataSetChanged();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}
