package com.example.pizzamania;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class PizzaAdapter extends RecyclerView.Adapter<PizzaAdapter.ViewHolder> {

    private Context context;
    private ArrayList<Pizza> pizzaList;
    private ArrayList<Pizza> originalList;
    private OnBuyClickListener onBuyClickListener;

    public PizzaAdapter(Context context, ArrayList<Pizza> pizzaList, DatabaseHelper databaseHelper) {
        this.context = context;
        this.pizzaList = pizzaList;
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

        // Load image from drawable resource
        int imageResId = pizza.getImageResId();
        if (imageResId != 0) {
            holder.ivPizza.setImageResource(imageResId);
        } else {
            holder.ivPizza.setImageResource(R.drawable.pizza_placeholder); // fallback
        }

        // Buy button click
        if (onBuyClickListener != null) {
            holder.btnBuy.setOnClickListener(v -> onBuyClickListener.onBuyClick(position));
        }
    }

    @Override
    public int getItemCount() {
        return pizzaList.size();
    }

    // Filter method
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

    // Update list
    public void updateList(ArrayList<Pizza> newList) {
        pizzaList.clear();
        pizzaList.addAll(newList);
        originalList.clear();
        originalList.addAll(newList);
        notifyDataSetChanged();
    }

    // Get pizza at a position
    public Pizza getItem(int position) {
        return pizzaList.get(position);
    }

    // Buy click listener interface
    public interface OnBuyClickListener {
        void onBuyClick(int position);
    }

    public void setOnBuyClickListener(OnBuyClickListener listener) {
        this.onBuyClickListener = listener;
    }

    // ViewHolder
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice, tvDesc;
        ImageView ivPizza;
        Button btnBuy;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvDesc = itemView.findViewById(R.id.tvDesc);
            ivPizza = itemView.findViewById(R.id.ivPizza);
            btnBuy = itemView.findViewById(R.id.btnBuy);
        }
    }
}