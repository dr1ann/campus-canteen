package com.example.campuscanteen;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campuscanteen.Adapters.CartAdapter;
import com.example.campuscanteen.Models.Item;
import com.example.campuscanteen.Models.Order;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import android.widget.Toast;

public class CartActivity extends AppCompatActivity {

    private RecyclerView rvCart;
    private CartAdapter cartAdapter;
    private List<Item> cartItems;
    private android.widget.TextView tvTotalPrice, tvItemSelectedCount;
    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_cart);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        com.google.android.material.bottomnavigation.BottomNavigationView nav = findViewById(R.id.bottom_navigation);
        if (nav != null) {
            nav.setSelectedItemId(R.id.nav_cart);
            nav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();

                if (id == R.id.nav_home) {
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                } else if (id == R.id.nav_cart) {
                    return true;
                } else if (id == R.id.nav_profile) {
                    startActivity(new Intent(this, ProfileActivity.class));
                }
                return true;
            });
        }

        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        tvItemSelectedCount = findViewById(R.id.tvItemSelectedCount);
        rvCart = findViewById(R.id.rvCart);
        db = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        cartItems = new ArrayList<>();
        cartAdapter = new CartAdapter(cartItems, new CartAdapter.OnCartItemClickListener() {
            @Override
            public void onRemoveClick(Item item) {
                if (currentUser != null) {
                    db.collection("users").document(currentUser.getUid())
                            .collection("cart").document(item.getItemUid())
                            .delete()
                            .addOnSuccessListener(aVoid -> {
                                cartItems.remove(item);
                                cartAdapter.notifyDataSetChanged();
                                updateTotals();
                            });
                }
            }

            @Override
            public void onCheckChanged(Item item, boolean isChecked) {
                item.setSelectedInCart(isChecked);
                updateTotals();
            }
        });

        rvCart.setAdapter(cartAdapter);
        rvCart.setLayoutManager(new LinearLayoutManager(this));

        android.widget.Button btnPlaceOrder = findViewById(R.id.btnPlaceOrder);
        btnPlaceOrder.setOnClickListener(v -> placeOrder());

        loadCartItems();
    }

    private void placeOrder() {
        if (currentUser == null) return;

        List<Item> selectedItems = new ArrayList<>();
        double total = 0;
        StringBuilder summary = new StringBuilder();

        for (Item item : cartItems) {
            if (item.isSelectedInCart()) {
                selectedItems.add(item);
                total += item.getPrice();
                summary.append(item.getName()).append(", ");
            }
        }

        if (selectedItems.isEmpty()) {
            Toast.makeText(this, "Please select items to order", Toast.LENGTH_SHORT).show();
            return;
        }

        String itemsSummary = summary.toString();
        if (itemsSummary.endsWith(", ")) {
            itemsSummary = itemsSummary.substring(0, itemsSummary.length() - 2);
        }

        String customerName = currentUser.getEmail();
        if (currentUser.getDisplayName() != null && !currentUser.getDisplayName().isEmpty()) {
            customerName = currentUser.getDisplayName();
        }

        Order order = new Order("", "Pending", customerName, itemsSummary, total);

        db.collection("orders").add(order).addOnSuccessListener(documentReference -> {
            String generatedId = documentReference.getId();
            db.collection("orders").document(generatedId).update("orderId", generatedId);

            // Delete the ordered items from the user's cart in Firestore
            for (Item item : selectedItems) {
                db.collection("users").document(currentUser.getUid())
                        .collection("cart").document(item.getItemUid()).delete();
                cartItems.remove(item);
            }

            cartAdapter.notifyDataSetChanged();
            updateTotals();
            Toast.makeText(CartActivity.this, "Order Placed Successfully!", Toast.LENGTH_SHORT).show();
        }).addOnFailureListener(e -> {
            Toast.makeText(CartActivity.this, "Failed to place order", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadCartItems() {
        if (currentUser != null) {
            db.collection("users").document(currentUser.getUid())
                    .collection("cart")
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            cartItems.clear();
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                // Reconstruct the Item object from the document data
                                String name = document.getString("itemName");
                                Double price = document.getDouble("itemPrice");
                                String itemId = document.getString("itemId");
                                // You might want to save and retrieve desc as well, using an empty string for now
                                Item item = new Item("", itemId, name, price != null ? price : 0.0);
                                // Store the document ID in the Item so we can delete it later
                                item.setItemUid(document.getId()); 
                                cartItems.add(item);
                            }
                            cartAdapter.notifyDataSetChanged();
                            updateTotals();
                        }
                    });
        }
    }

    private void updateTotals() {
        int selectedCount = 0;
        double total = 0;
        
        for (Item item : cartItems) {
            if (item.isSelectedInCart()) {
                selectedCount++;
                total += item.getPrice();
            }
        }
        
        tvItemSelectedCount.setText(String.valueOf(selectedCount));
        tvTotalPrice.setText(String.format("P%.2f", total));
    }
}