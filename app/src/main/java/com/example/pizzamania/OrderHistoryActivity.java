package com.example.pizzamania;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class OrderHistoryActivity extends AppCompatActivity {

    private ListView historyListView;
    private ArrayAdapter<String> adapter;
    private DatabaseHelper db;
    private String branch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        historyListView = findViewById(R.id.historyListView);
        db = new DatabaseHelper(this);

        branch = getIntent().getStringExtra("branch");

        loadHistory();
    }

    private void loadHistory() {
        List<String> orderStrings = new ArrayList<>();
        Cursor c = db.getDeliveredOrdersByBranch(branch);

        while (c.moveToNext()) {
            long id = c.getLong(c.getColumnIndexOrThrow(DatabaseHelper.ORDER_ID));
            double total = c.getDouble(c.getColumnIndexOrThrow(DatabaseHelper.ORDER_TOTAL));
            String time = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.ORDER_TIME));
            orderStrings.add("Order #" + id + " | Total: Rs." + total + " | Delivered: " + time);
        }
        c.close();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, orderStrings);
        historyListView.setAdapter(adapter);
    }
}
