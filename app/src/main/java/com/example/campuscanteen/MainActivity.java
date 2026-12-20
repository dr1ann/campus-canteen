package com.example.campuscanteen;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campuscanteen.Adapters.ItemsAdapter;
import com.example.campuscanteen.Models.Item;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {
    RecyclerView rvFoods;
    ItemsAdapter itemsAdapter;
    FirebaseFirestore db = FirebaseFirestore.getInstance();
    @Override
    protected void onCreate(Bundle savedInstanceState) {


        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        rvFoods = findViewById(R.id.rvFood);


        itemsAdapter = new ItemsAdapter(getAllItems(), new ItemsAdapter.OnItemClickListener() {
            @Override
            public void onViewClick(Item item) {
                showBottomSheet(item);
            }
        });

        rvFoods.setAdapter(itemsAdapter);
        rvFoods.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));




        BottomNavigationView nav = findViewById(R.id.bottom_navigation);
        nav.setSelectedItemId(R.id.nav_home);

        nav.setOnItemSelectedListener(item ->{
            int id = item.getItemId();

            if(id == R.id.nav_home){
                return true;
            } else if(id == R.id.nav_cart){
                startActivity(new Intent(this, CartActivity.class));
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
            }
            return true;
        });

    }

    public void showBottomSheet(Item item) {

        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.food_details_bottomsheet, null);
        dialog.setContentView(view);

        TextView tvName = view.findViewById(R.id.tvName);
        TextView tvDesc = view.findViewById(R.id.tvDesc);
        TextView tvPrice = view.findViewById(R.id.tvPrice);
        Button btnAddToCart = view.findViewById(R.id.btnAddToCart);

        tvName.setText(item.getName());
        tvDesc.setText(item.getDesc());
        tvPrice.setText(String.format("P%.2f", item.getPrice()));

        // Handle Add to Cart button click
        btnAddToCart.setOnClickListener(v -> {

            FirebaseAuth mAuth = FirebaseAuth.getInstance();
            FirebaseUser currentUser = mAuth.getCurrentUser();

            if (currentUser != null) {
                String userId = currentUser.getUid();
                
                Map<String, Object> data = new HashMap<>();
                data.put("userId", userId);
                data.put("itemId", item.getItemUid());
                data.put("itemName", item.getName());
                data.put("itemPrice", item.getPrice());
                
                // Add to a "cart" collection inside the user's document
                db.collection("users").document(userId).collection("cart").add(data)
                        .addOnSuccessListener(documentReference -> {
                            Toast.makeText(this, item.getName() + " added to cart", Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(this, "Failed to add to cart: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            } else {
                Toast.makeText(this, "You must be logged in to add to cart.", Toast.LENGTH_SHORT).show();
                // Optionally redirect to LoginActivity
            }
        });

        dialog.show();
    }



    public List<Item> getAllItems() {
        List<Item> items = new ArrayList<>();
        db.collection("items")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            QuerySnapshot querySnapshot = task.getResult();

                            if (querySnapshot != null) {
                                for (QueryDocumentSnapshot document : task.getResult()) {
                                    Item item = document.toObject(Item.class);
                                    items.add(item);
                                }
                                // Tell the adapter to refresh now that we have data!
                                if (itemsAdapter != null) {
                                    itemsAdapter.notifyDataSetChanged();
                                }
                            }
                        } else {
                            Toast.makeText(MainActivity.this, "Failed to load items", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

        return items;
    }
}