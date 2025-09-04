package com.example.pizzamania;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class PizzaAdapter extends RecyclerView.Adapter<PizzaAdapter.ViewHolder> {

    Context context;
    ArrayList<Pizza> pizzaList;
    DBHelper dbHelper;

    public PizzaAdapter(Context context, ArrayList<Pizza> pizzaList, DBHelper dbHelper) {
        this.context = context;
        this.pizzaList = pizzaList;
        this.dbHelper = dbHelper;
    }

    @NonNull
    @Override
    public PizzaAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_pizza, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PizzaAdapter.ViewHolder holder, int position) {
        Pizza pizza = pizzaList.get(position);
        holder.tvName.setText(pizza.name);
        holder.tvPrice.setText("LKR " + pizza.price);
        holder.tvDesc.setText(pizza.description);

        Bitmap bitmap = pizza.image;
        if (bitmap != null) {
            holder.ivPizza.setImageBitmap(bitmap);
        }

        holder.btnDelete.setOnClickListener(v -> {
            boolean deleted = dbHelper.deletePizza(pizza.id);
            if (deleted) {
                pizzaList.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, pizzaList.size());
                Toast.makeText(context, "Pizza deleted!", Toast.LENGTH_SHORT).show();
            }
        });

        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditPizzaActivity.class);
            intent.putExtra("pizzaId", pizza.id);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return pizzaList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice, tvDesc;
        ImageView ivPizza;
        Button btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvDesc = itemView.findViewById(R.id.tvDesc);
            ivPizza = itemView.findViewById(R.id.ivPizza);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
