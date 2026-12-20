package com.example.campuscanteen.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.campuscanteen.Models.Item;
import com.example.campuscanteen.R;

import java.util.List;

public class ItemsAdapter extends RecyclerView.Adapter<ItemsAdapter.ViewHolder> {

    private List<Item> items;

    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onViewClick(Item item);

    }
    public ItemsAdapter(List<Item> items, OnItemClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvName;
        private final TextView tvPrice;
        private final TextView tvViewDetails;

        public ViewHolder(View view) {
            super(view);
            // Define click listener for the ViewHolder's View

            tvName = view.findViewById(R.id.tvName);
            tvPrice = view.findViewById(R.id.tvPrice);
            tvViewDetails = view.findViewById(R.id.tvViewDetails);
        }

    }

    // Create new views (invoked by the layout manager)
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {
        // Create a new view, which defines the UI of the list item
        View view = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.row_food, viewGroup, false);

        return new ViewHolder(view);
    }

    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(ViewHolder viewHolder, final int position) {
        Item item = items.get(position);
        // Get element from your dataset at this position and replace the
        // contents of the view with that element
        viewHolder.tvName.setText(item.getName());
        viewHolder.tvPrice.setText(String.valueOf(item.getPrice()));
        viewHolder.tvViewDetails.setOnClickListener(view -> listener.onViewClick(item));
    }

    // Return the size of your dataset (invoked by the layout manager)
    @Override
    public int getItemCount() {
        return items.size();
    }

    public void updateList(List<Item> updatedList) {
        this.items = updatedList;
    }
}
