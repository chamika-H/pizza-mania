package com.example.pizzamania;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class OrdersAdapter extends RecyclerView.Adapter<OrdersAdapter.OrderViewHolder> {

    private List<Order> orders;
    private OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    public OrdersAdapter(List<Order> orders, OnOrderClickListener listener) {
        this.orders = orders;
        this.listener = listener;
    }

    @Override
    public OrderViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(OrderViewHolder holder, int position) {
        Order order = orders.get(position);
        holder.bind(order, listener);
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvBranch, tvTotal, tvStatus;
        TextView tvCustomerName, tvCustomerAddress, tvCustomerPhone;

        public OrderViewHolder(View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvBranch = itemView.findViewById(R.id.tvBranch);
            tvTotal = itemView.findViewById(R.id.tvTotal);
            tvStatus = itemView.findViewById(R.id.tvStatus);

            // new fields
            tvCustomerName = itemView.findViewById(R.id.tvCustomerName);
            tvCustomerAddress = itemView.findViewById(R.id.tvCustomerAddress);
            tvCustomerPhone = itemView.findViewById(R.id.tvCustomerPhone);
        }

        public void bind(final Order order, final OnOrderClickListener listener) {
            tvOrderId.setText("Order #" + order.getOrderId());
            tvBranch.setText(order.getBranch());
            tvTotal.setText("LKR " + order.getTotal());
            tvStatus.setText(order.getStatus());

            // bind new fields
            tvCustomerName.setText("Name: " + (order.getCustomerName() != null ? order.getCustomerName() : "N/A"));
            tvCustomerAddress.setText("Address: " + (order.getCustomerAddress() != null ? order.getCustomerAddress() : "N/A"));
            tvCustomerPhone.setText("Phone: " + (order.getCustomerPhone() != null ? order.getCustomerPhone() : "N/A"));

            itemView.setOnClickListener(v -> listener.onOrderClick(order));
        }
    }
}
