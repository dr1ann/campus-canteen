package com.example.campuscanteen;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.campuscanteen.Models.Item;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class LoginActivity extends AppCompatActivity {
    TextInputLayout emailLayout, passwordLayout;
    TextView tvToRegister;
    Button btnLogin;
    FirebaseFirestore db = FirebaseFirestore.getInstance();
    FirebaseAuth mAuth = FirebaseAuth.getInstance();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // --- UNCOMMENT THIS LINE, RUN ONCE TO CREATE MANAGER, THEN RE-COMMENT IT ---
//         createCanteenManagerAccount();

        // Check if user is already logged in, if so, send them straight to the right Dashboard
        if (mAuth.getCurrentUser() != null) {
            String uid = mAuth.getCurrentUser().getUid();
            db.collection("users").document(uid).get().addOnSuccessListener(documentSnapshot -> {
                Intent intent;
                Boolean isManager = documentSnapshot.getBoolean("canteenManager");
                if (isManager != null && isManager) {
                    intent = new Intent(LoginActivity.this, CanteenFoodsActivity.class);
                } else {
                    intent = new Intent(LoginActivity.this, MainActivity.class);
                }
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
            return;
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
//        uploadInitialDataToFirestore();

        tvToRegister = findViewById(R.id.tvToRegister);
        mAuth = FirebaseAuth.getInstance();
        emailLayout = findViewById(R.id.emailLayout);
        passwordLayout = findViewById(R.id.passwordLayout);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(view -> loginUser());
        tvToRegister.setOnClickListener(view -> startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    public void loginUser() {
        String email = emailLayout.getEditText().getText().toString().trim();
        String password = passwordLayout.getEditText().getText().toString().trim();

        boolean isValid = true;

        emailLayout.setError(null);
        passwordLayout.setError(null);

        if (email.isEmpty()) {
            isValid = false;
            emailLayout.setError("Email is required");
        }
        if (password.isEmpty()) {
            isValid = false;
            passwordLayout.setError("Password is required");
        }

        if (isValid) {
            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(LoginActivity.this, "Logged in successfully", Toast.LENGTH_SHORT).show();
                            
                            // Check if they are a manager
                            String uid = mAuth.getCurrentUser().getUid();
                            db.collection("users").document(uid).get()
                                .addOnSuccessListener(documentSnapshot -> {
                                    Intent intent;
                                    Boolean isManager = documentSnapshot.getBoolean("canteenManager");
                                    if (isManager != null && isManager) {
                                        intent = new Intent(LoginActivity.this, CanteenFoodsActivity.class);
                                    } else {
                                        intent = new Intent(LoginActivity.this, MainActivity.class);
                                    }
                                    
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(intent);
                                    finish();
                                })
                                .addOnFailureListener(e -> {
                                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(intent);
                                    finish();
                                });
                                
                        } else {
                            Toast.makeText(LoginActivity.this, task.getException().getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        }


    }

    private void uploadInitialDataToFirestore() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        List<Item> predefinedItems = new ArrayList<>();
        predefinedItems.add(new Item("Delicious beef burger", "item1", "Cheeseburger", 5.99));
        predefinedItems.add(new Item("Crispy french fries", "item2", "French Fries", 2.49));

        for (Item item : predefinedItems) {
            // This uploads them to a "foods" collection in Firestore
            db.collection("items").document(item.getItemUid()).set(item);
        }
    }

    private void createCanteenManagerAccount() {
        String email = "manager@campuscanteen.com";
        String password = "password123";
        
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String uid = mAuth.getCurrentUser().getUid();
                        com.example.campuscanteen.Models.User manager = new com.example.campuscanteen.Models.User(
                                uid, "Canteen Manager", email, password, true // true for isManager
                        );
                        db.collection("users").document(uid).set(manager)
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(LoginActivity.this, "Manager Account Created!", Toast.LENGTH_SHORT).show();
                                });
                    }
                });
    }

}