package com.example.campuscanteen;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campuscanteen.Adapters.CanteenFoodAdapter;
import com.example.campuscanteen.Models.Item;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class CanteenFoodsActivity extends AppCompatActivity {

    RecyclerView rvCanteenFoods;
    CanteenFoodAdapter canteenFoodAdapter;
    FirebaseFirestore db = FirebaseFirestore.getInstance();
    List<Item> itemsList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_canteen_foods);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        rvCanteenFoods = findViewById(R.id.rvCanteenFoods);
        rvCanteenFoods.setLayoutManager(new LinearLayoutManager(this));
        
        canteenFoodAdapter = new CanteenFoodAdapter(itemsList, new CanteenFoodAdapter.OnFoodClickListener() {
            @Override
            public void onEditClick(Item item) {
                Intent intent = new Intent(CanteenFoodsActivity.this, AddEditFoodActivity.class);
                intent.putExtra("itemId", item.getItemUid());
                intent.putExtra("name", item.getName());
                intent.putExtra("desc", item.getDesc());
                intent.putExtra("price", item.getPrice());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Item item, int position) {
                db.collection("items").document(item.getItemUid()).delete()
                        .addOnSuccessListener(aVoid -> {
                            itemsList.remove(position);
                            canteenFoodAdapter.notifyItemRemoved(position);
                            Toast.makeText(CanteenFoodsActivity.this, "Food deleted", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(CanteenFoodsActivity.this, "Failed to delete: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            }
        });
        rvCanteenFoods.setAdapter(canteenFoodAdapter);

        android.widget.Button btnAddFood = findViewById(R.id.btnAddFood);
        btnAddFood.setOnClickListener(v -> {
            startActivity(new Intent(CanteenFoodsActivity.this, AddEditFoodActivity.class));
        });

        BottomNavigationView nav = findViewById(R.id.bottom_navigation);
        nav.setSelectedItemId(R.id.nav_foods);

        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_foods) {
                return true;
            } else if (id == R.id.nav_canteen_orders) {
                startActivity(new Intent(this, CanteenOrdersActivity.class));
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
            }
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFoods();
    }

    private void loadFoods() {
        db.collection("items")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            QuerySnapshot querySnapshot = task.getResult();
                            if (querySnapshot != null) {
                                itemsList.clear();
                                for (QueryDocumentSnapshot document : task.getResult()) {
                                    Item item = document.toObject(Item.class);
                                    itemsList.add(item);
                                }
                                if (canteenFoodAdapter != null) {
                                    canteenFoodAdapter.notifyDataSetChanged();
                                }
                            }
                        } else {
                            Toast.makeText(CanteenFoodsActivity.this, "Failed to load foods", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }
}