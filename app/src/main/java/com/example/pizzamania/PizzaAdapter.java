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

    private Context context;
    private ArrayList<Pizza> pizzaList;
    private ArrayList<Pizza> originalList; // backup for filtering
    private DatabaseHelper databaseHelper;

    // Listener for Buy button
    private OnBuyClickListener onBuyClickListener;

    public PizzaAdapter(Context context, ArrayList<Pizza> pizzaList, DatabaseHelper databaseHelper) {
        this.context = context;
        this.pizzaList = pizzaList;
        this.databaseHelper = databaseHelper;
        this.originalList = new ArrayList<>(pizzaList);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_pizza, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Pizza pizza = pizzaList.get(position);

        holder.tvName.setText(pizza.getName());
        holder.tvPrice.setText("LKR " + pizza.getPrice());
        holder.tvDesc.setText(pizza.getDescription());

        // Show DB image if available, else fallback placeholder
        Bitmap bitmap = pizza.getImage();
        if (bitmap != null) {
            holder.ivPizza.setImageBitmap(bitmap);
        } else {
            holder.ivPizza.setImageResource(R.drawable.pizza_placeholder);
        }

        // Delete Pizza
        holder.btnDelete.setOnClickListener(v -> {
            if (databaseHelper.deletePizza(pizza.getId())) {
                pizzaList.remove(position);
                originalList.remove(pizza);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, pizzaList.size());
                Toast.makeText(context, "Pizza deleted!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Delete failed!", Toast.LENGTH_SHORT).show();
            }
        });

        // Edit Pizza
        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditPizzaActivity.class);
            intent.putExtra("pizzaId", pizza.getId());
            context.startActivity(intent);
        });

        // Click → PizzaDetailsActivity
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, PizzaDetailsActivity.class);
            intent.putExtra("selectedPizza", pizza); // pass whole object
            context.startActivity(intent);
        });

        // Optional Buy button listener
        if (onBuyClickListener != null) {
            holder.btnBuy.setOnClickListener(v -> onBuyClickListener.onBuyClick(position));
        }
    }

    @Override
    public int getItemCount() {
        return pizzaList.size();
    }

    // ------------------- Filter -------------------
    public void filter(String query) {
        query = query.toLowerCase().trim();
        pizzaList.clear();
        if (query.isEmpty()) {
            pizzaList.addAll(originalList);
        } else {
            for (Pizza p : originalList) {
                if (p.getName().toLowerCase().contains(query) ||
                        p.getDescription().toLowerCase().contains(query)) {
                    pizzaList.add(p);
                }
            }
        }
        notifyDataSetChanged();
    }

    // Refresh list
    public void updateList(ArrayList<Pizza> newList) {
        pizzaList.clear();
        pizzaList.addAll(newList);
        originalList.clear();
        originalList.addAll(newList);
        notifyDataSetChanged();
    }

    // Get pizza at position
    public Pizza getItem(int position) {
        return pizzaList.get(position);
    }

    // ------------------- Buy Click Listener -------------------
    public interface OnBuyClickListener {
        void onBuyClick(int position);
    }

    public void setOnBuyClickListener(OnBuyClickListener listener) {
        this.onBuyClickListener = listener;
    }

    // ------------------- ViewHolder -------------------
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice, tvDesc;
        ImageView ivPizza;
        Button btnEdit, btnDelete, btnBuy;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvDesc = itemView.findViewById(R.id.tvDesc);
            ivPizza = itemView.findViewById(R.id.ivPizza);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnBuy = itemView.findViewById(R.id.btnBuy); // make sure your item_pizza.xml has this button
        }
    }
}
