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

import com.example.campuscanteen.Adapters.CanteenOrderAdapter;
import com.example.campuscanteen.Models.Order;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class CanteenOrdersActivity extends AppCompatActivity {

    RecyclerView rvCanteenOrders;
    CanteenOrderAdapter canteenOrderAdapter;
    FirebaseFirestore db = FirebaseFirestore.getInstance();
    List<Order> ordersList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_canteen_orders);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        rvCanteenOrders = findViewById(R.id.rvCanteenOrders);
        rvCanteenOrders.setLayoutManager(new LinearLayoutManager(this));
        
        canteenOrderAdapter = new CanteenOrderAdapter(ordersList);
        rvCanteenOrders.setAdapter(canteenOrderAdapter);

        loadOrders();

        BottomNavigationView nav = findViewById(R.id.bottom_navigation);
        nav.setSelectedItemId(R.id.nav_canteen_orders);

        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_foods) {
                startActivity(new Intent(this, CanteenFoodsActivity.class));
                finish();
            } else if (id == R.id.nav_canteen_orders) {
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
            }
            return true;
        });
    }

    private void loadOrders() {
        db.collection("orders")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            QuerySnapshot querySnapshot = task.getResult();
                            if (querySnapshot != null) {
                                ordersList.clear();
                                for (QueryDocumentSnapshot document : task.getResult()) {
                                    Order order = document.toObject(Order.class);
                                    ordersList.add(order);
                                }
                                if (canteenOrderAdapter != null) {
                                    canteenOrderAdapter.notifyDataSetChanged();
                                }
                            }
                        } else {
                            Toast.makeText(CanteenOrdersActivity.this, "Failed to load orders", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }
}