package com.example.campuscanteen;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.campuscanteen.Models.Item;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.FirebaseFirestore;

public class AddEditFoodActivity extends AppCompatActivity {

    private TextInputLayout nameLayout, descLayout, priceLayout;
    private Button btnSave;
    private TextView tvTitle;
    private ImageView ivBack;

    private FirebaseFirestore db;
    private String editItemId = null; // null if adding, has ID if editing

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_add_edit_food);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();

        nameLayout = findViewById(R.id.nameLayout);
        descLayout = findViewById(R.id.descLayout);
        priceLayout = findViewById(R.id.priceLayout);
        btnSave = findViewById(R.id.btnSave);
        tvTitle = findViewById(R.id.tvTitle);
        ivBack = findViewById(R.id.ivBack);

        ivBack.setOnClickListener(v -> finish());

        // Check if we passed data to edit
        if (getIntent().hasExtra("itemId")) {
            editItemId = getIntent().getStringExtra("itemId");
            tvTitle.setText("Edit Food");
            nameLayout.getEditText().setText(getIntent().getStringExtra("name"));
            descLayout.getEditText().setText(getIntent().getStringExtra("desc"));
            priceLayout.getEditText().setText(String.valueOf(getIntent().getDoubleExtra("price", 0.0)));
        }

        btnSave.setOnClickListener(v -> saveFood());
    }

    private void saveFood() {
        String name = nameLayout.getEditText().getText().toString().trim();
        String desc = descLayout.getEditText().getText().toString().trim();
        String priceStr = priceLayout.getEditText().getText().toString().trim();

        if (name.isEmpty() || desc.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double price = 0;
        try {
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid price format", Toast.LENGTH_SHORT).show();
            return;
        }

        // Determine if Add or Edit
        String itemId = (editItemId != null) ? editItemId : db.collection("items").document().getId();

        Item item = new Item(desc, itemId, name, price);

        db.collection("items").document(itemId).set(item)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(AddEditFoodActivity.this, "Food saved successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(AddEditFoodActivity.this, "Failed to save: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}