package com.example.pizzamania;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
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
    private ArrayList<Pizza> originalList; // for filter reset
    private DatabaseHelper dbHelper;
    private boolean isAdmin; // true = admin, false = customer
    private OnBuyClickListener onBuyClickListener;

    public PizzaAdapter(Context context, ArrayList<Pizza> pizzaList, DatabaseHelper dbHelper, boolean isAdmin) {
        this.context = context;
        this.pizzaList = pizzaList;
        this.originalList = new ArrayList<>(pizzaList); // keep original for filter
        this.dbHelper = dbHelper;
        this.isAdmin = isAdmin;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutId = isAdmin ? R.layout.pizza_item_admin : R.layout.item_pizza;
        View view = LayoutInflater.from(context).inflate(layoutId, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Pizza pizza = pizzaList.get(position);

        holder.tvName.setText(pizza.getName());
        holder.tvPrice.setText("Rs. " + String.format("%.2f", pizza.getPrice()));
        holder.tvDesc.setText(pizza.getDescription());

        // Load image: dbImage > imageResId > imageUrl
        if (pizza.getDbImage() != null && pizza.getDbImage().length > 0) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(pizza.getDbImage(), 0, pizza.getDbImage().length);
            holder.ivPizza.setImageBitmap(bitmap);
        } else if (pizza.getImageResId() != 0) {
            holder.ivPizza.setImageResource(pizza.getImageResId());
        } else if (pizza.getImageUrl() != null) {
            // Optional: load from URL with Glide/Picasso
        } else {
            holder.ivPizza.setImageResource(R.drawable.pizza_placeholder);
        }

        if (isAdmin) {
            // Admin: show Edit/Delete buttons
            holder.btnEdit.setOnClickListener(v -> {
                Intent intent = new Intent(context, EditPizzaActivity.class);
                intent.putExtra("pizza_id", pizza.getId());
                context.startActivity(intent);
            });

            holder.btnDelete.setOnClickListener(v -> {
                dbHelper.deletePizza(pizza.getId());
                pizzaList.remove(position);
                notifyItemRemoved(position);
                Toast.makeText(context, "Deleted " + pizza.getName(), Toast.LENGTH_SHORT).show();
            });

        } else {
            // Customer: show Buy button
            if (onBuyClickListener != null && holder.btnBuy != null) {
                holder.btnBuy.setOnClickListener(v -> onBuyClickListener.onBuyClick(position));
            }
        }
    }

    @Override
    public int getItemCount() {
        return pizzaList.size();
    }

    // Get pizza at position
    public Pizza getItem(int position) {
        return pizzaList.get(position);
    }

    // Update list
    public void updateList(ArrayList<Pizza> newList) {
        pizzaList.clear();
        pizzaList.addAll(newList);
        originalList.clear();
        originalList.addAll(newList);
        notifyDataSetChanged();
    }

    // Filter by name or description
    public void filter(String query) {
        query = query.toLowerCase().trim();
        pizzaList.clear();
        if (query.isEmpty()) {
            pizzaList.addAll(originalList);
        } else {
            for (Pizza p : originalList) {
                String name = p.getName() != null ? p.getName().toLowerCase() : "";
                String desc = p.getDescription() != null ? p.getDescription().toLowerCase() : "";
                if (name.contains(query) || desc.contains(query)) {
                    pizzaList.add(p);
                }
            }
        }
        notifyDataSetChanged();
    }

    // Buy click listener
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
        Button btnBuy, btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvDesc = itemView.findViewById(R.id.tvDesc);
            ivPizza = itemView.findViewById(R.id.ivPizza);

            // Buttons may not exist in all layouts
            btnBuy = itemView.findViewById(R.id.btnBuy);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
