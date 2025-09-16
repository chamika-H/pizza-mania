//package com.example.pizzamania;
//
//import android.database.Cursor;
//import android.os.Bundle;
//import androidx.appcompat.app.AlertDialog;
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.recyclerview.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//import java.util.ArrayList;
//import java.util.List;
//
//public class AdminHistoryActivity extends AppCompatActivity {
//
//    private RecyclerView recyclerView;
//    private OrdersAdapter adapter;
//    private List<Order> ordersList;
//    private DatabaseHelper db;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_admin_history);
//
//        recyclerView = findViewById(R.id.recyclerViewOrders);
//        recyclerView.setLayoutManager(new LinearLayoutManager(this));
//
//        db = new DatabaseHelper(this);
//        ordersList = new ArrayList<>();
//
//        loadOrders();
//
//        adapter = new OrdersAdapter(ordersList, order -> showChangeStatusDialog(order));
//        recyclerView.setAdapter(adapter);
//    }
//
//    private void loadOrders() {
//        Cursor cursor = db.getOrders();
//
//        if (cursor != null && cursor.moveToFirst()) {
//            do {
//                int orderId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_ID));
//                String branch = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_BRANCH));
//                double total = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_TOTAL));
//                String time = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_TIME));
//                String status = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_STATUS));
//                long userId = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_USER_ID));
//
//                ordersList.add(new Order(orderId, branch, total, time, status, userId));
//            } while (cursor.moveToNext());
//        }
//
//        if (cursor != null) cursor.close();
//    }
//
//    private void showChangeStatusDialog(Order order) {
//        String[] statuses = {"PLACED", "BAKING", "DISPATCHED", "DELIVERED"};
//
//        AlertDialog.Builder builder = new AlertDialog.Builder(this);
//        builder.setTitle("Change Order Status");
//        builder.setSingleChoiceItems(statuses, -1, null);
//        builder.setPositiveButton("Update", (dialog, which) -> {
//            int selectedPosition = ((AlertDialog) dialog).getListView().getCheckedItemPosition();
//            if (selectedPosition != -1) {
//                String newStatus = statuses[selectedPosition];
//                db.updateOrderStatus(order.getOrderId(), newStatus);
//                order.setStatus(newStatus);
//                adapter.notifyDataSetChanged();
//            }
//        });
//        builder.setNegativeButton("Cancel", null);
//        builder.show();
//    }
//}







package com.example.pizzamania;

import android.database.Cursor;
import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class AdminHistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private OrdersAdapter adapter;
    private List<Order> ordersList;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_history);

        recyclerView = findViewById(R.id.recyclerViewOrders);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        db = new DatabaseHelper(this);
        ordersList = new ArrayList<>();

        loadOrders();

        adapter = new OrdersAdapter(ordersList, order -> showChangeStatusDialog(order));
        recyclerView.setAdapter(adapter);
    }

    private void loadOrders() {
        Cursor cursor = db.getOrdersWithUserDetails();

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
