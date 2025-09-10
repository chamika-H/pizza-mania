package com.example.pizzamania;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class BranchAdapter extends RecyclerView.Adapter<BranchAdapter.BranchViewHolder> {

    private Context context;
    private ArrayList<Branch> branchList;
    private DatabaseHelper dbHelper;

    // ✅ Corrected constructor
    public BranchAdapter(Context context, ArrayList<Branch> branchList, DatabaseHelper dbHelper) {
        this.context = context;
        this.branchList = branchList;
        this.dbHelper = dbHelper; // use the DatabaseHelper passed from activity
    }

    @NonNull
    @Override
    public BranchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_branch, parent, false);
        return new BranchViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BranchViewHolder holder, int position) {
        Branch branch = branchList.get(position);

        holder.tvName.setText("Name: " + branch.getName());
        holder.tvLocation.setText("Location: " + branch.getLocation());
        holder.tvPhone.setText("Phone: " + branch.getPhone());
        holder.tvManager.setText("Manager: " + branch.getManager());

        // Edit branch
        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditBranchActivity.class);
            intent.putExtra("id", branch.getId());
            intent.putExtra("name", branch.getName());
            intent.putExtra("location", branch.getLocation());
            intent.putExtra("phone", branch.getPhone());
            intent.putExtra("manager", branch.getManager());
            context.startActivity(intent);
        });

        // Delete branch
        holder.btnDelete.setOnClickListener(v -> {
            if (dbHelper.deleteBranch(branch.getId())) {
                branchList.remove(position);
                notifyItemRemoved(position);
                Toast.makeText(context, "Branch deleted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Error deleting branch", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return branchList.size();
    }

    public static class BranchViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvLocation, tvPhone, tvManager;
        Button btnEdit, btnDelete;

        public BranchViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvBranchName);
            tvLocation = itemView.findViewById(R.id.tvBranchLocation);
            tvPhone = itemView.findViewById(R.id.tvBranchPhone);
            tvManager = itemView.findViewById(R.id.tvBranchManager);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
