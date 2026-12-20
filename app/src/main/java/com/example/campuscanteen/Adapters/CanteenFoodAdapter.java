package com.example.campuscanteen.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campuscanteen.Models.Item;
import com.example.campuscanteen.R;

import java.util.List;

public class CanteenFoodAdapter extends RecyclerView.Adapter<CanteenFoodAdapter.ViewHolder> {

    private List<Item> itemList;
    private OnFoodClickListener listener;

    public interface OnFoodClickListener {
        void onEditClick(Item item);
        void onDeleteClick(Item item, int position);
    }

    public CanteenFoodAdapter(List<Item> itemList, OnFoodClickListener listener) {
        this.itemList = itemList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_canteen_food, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Item item = itemList.get(position);
        holder.tvFoodName.setText(item.getName());
        holder.tvFoodDesc.setText(item.getDesc());
        holder.tvFoodPrice.setText(String.format("P%.2f", item.getPrice()));

        holder.btnEditFood.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(item);
            }
        });

        holder.btnDeleteFood.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(item, holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvFoodName, tvFoodDesc, tvFoodPrice;
        Button btnEditFood, btnDeleteFood;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFoodName = itemView.findViewById(R.id.tvFoodName);
            tvFoodDesc = itemView.findViewById(R.id.tvFoodDesc);
            tvFoodPrice = itemView.findViewById(R.id.tvFoodPrice);
            btnEditFood = itemView.findViewById(R.id.btnEditFood);
            btnDeleteFood = itemView.findViewById(R.id.btnDeleteFood);
        }
    }
}