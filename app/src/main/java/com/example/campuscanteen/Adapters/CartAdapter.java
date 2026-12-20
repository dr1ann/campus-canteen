package com.example.campuscanteen.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campuscanteen.Models.Item;
import com.example.campuscanteen.R;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private List<Item> cartItems;
    private OnCartItemClickListener listener;

    public interface OnCartItemClickListener {
        void onRemoveClick(Item item);
        void onCheckChanged(Item item, boolean isChecked);
    }

    public CartAdapter(List<Item> cartItems, OnCartItemClickListener listener) {
        this.cartItems = cartItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        Item item = cartItems.get(position);
        holder.tvCartItemName.setText(item.getName());
        holder.tvCartItemPrice.setText(String.format("P%.2f", item.getPrice()));
        
        // Remove listener temporarily to avoid infinite loops when recycling views
        holder.cbCartItem.setOnCheckedChangeListener(null);
        holder.cbCartItem.setChecked(item.isSelectedInCart());

        holder.cbCartItem.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) {
                listener.onCheckChanged(item, isChecked);
            }
        });

        holder.ivRemoveItem.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRemoveClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        TextView tvCartItemName, tvCartItemPrice;
        ImageView ivRemoveItem;
        android.widget.CheckBox cbCartItem;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCartItemName = itemView.findViewById(R.id.tvCartItemName);
            tvCartItemPrice = itemView.findViewById(R.id.tvCartItemPrice);
            ivRemoveItem = itemView.findViewById(R.id.ivRemoveItem);
            cbCartItem = itemView.findViewById(R.id.cbCartItem);
        }
    }
}