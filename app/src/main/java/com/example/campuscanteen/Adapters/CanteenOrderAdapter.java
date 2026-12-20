package com.example.campuscanteen.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campuscanteen.Models.Order;
import com.example.campuscanteen.R;

import java.util.List;

public class CanteenOrderAdapter extends RecyclerView.Adapter<CanteenOrderAdapter.ViewHolder> {

    private List<Order> orderList;

    public CanteenOrderAdapter(List<Order> orderList) {
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_canteen_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orderList.get(position);
        holder.tvOrderId.setText(order.getOrderId());
        holder.tvOrderStatus.setText(order.getStatus());
        holder.tvCustomerName.setText("Customer: " + order.getCustomerName());
        holder.tvOrderItemsSummary.setText("Items: " + order.getOrderItemsSummary());
        holder.tvOrderTotal.setText(String.format("Total: P%.2f", order.getTotal()));
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvOrderStatus, tvCustomerName, tvOrderItemsSummary, tvOrderTotal;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvOrderStatus = itemView.findViewById(R.id.tvOrderStatus);
            tvCustomerName = itemView.findViewById(R.id.tvCustomerName);
            tvOrderItemsSummary = itemView.findViewById(R.id.tvOrderItemsSummary);
            tvOrderTotal = itemView.findViewById(R.id.tvOrderTotal);
        }
    }
}