package com.example.pizzamania;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class ViewBranchesActivity extends AppCompatActivity {
    RecyclerView recyclerView;
    FloatingActionButton fabAddBranch;
    DatabaseHelper dbHelper;
    ArrayList<Branch> branchList;
    BranchAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_branches);

        recyclerView = findViewById(R.id.recyclerBranches);
        fabAddBranch = findViewById(R.id.fabAddBranch);
        dbHelper = new DatabaseHelper(this);


        branchList = new ArrayList<>();
        loadBranches();

        adapter = new BranchAdapter(this, branchList, dbHelper);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        fabAddBranch.setOnClickListener(v -> {
            startActivity(new Intent(this, AddBranchActivity.class));
        });
    }

    private void loadBranches() {
        branchList.clear();
        Cursor cursor = dbHelper.getAllBranches();
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                String location = cursor.getString(2);
                String phone = cursor.getString(3);
                String manager = cursor.getString(4);
                branchList.add(new Branch(id, name, location, phone, manager));
            } while (cursor.moveToNext());
        }
        cursor.close();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBranches();
        adapter.notifyDataSetChanged();
    }

}