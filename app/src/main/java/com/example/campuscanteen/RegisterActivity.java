package com.example.campuscanteen;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.campuscanteen.Models.User;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class RegisterActivity extends AppCompatActivity {
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    TextInputLayout fullNameLayout, emailLayout, passwordLayout, confirmPasswordLayout;
    Button btnRegister;
    TextView tvToLogin;
    FirebaseFirestore db = FirebaseFirestore.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvToLogin = findViewById(R.id.tvToLogin);

        fullNameLayout = findViewById(R.id.fullNameLayout);
        emailLayout = findViewById(R.id.emailLayout);
        passwordLayout = findViewById(R.id.passwordLayout);
        confirmPasswordLayout = findViewById(R.id.confirmPasswordLayout);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(view -> registerUser());
        tvToLogin.setOnClickListener(view -> startActivity(new Intent(RegisterActivity.this, LoginActivity.class)));

    }
    public void registerUser() {
        String fullName = fullNameLayout.getEditText().getText().toString().trim();
        String email = emailLayout.getEditText().getText().toString().trim();
        String password = passwordLayout.getEditText().getText().toString().trim();
        String confirmPassword = confirmPasswordLayout.getEditText().getText().toString().trim();

        boolean isValid = true;

        fullNameLayout.setError(null);
        emailLayout.setError(null);
        passwordLayout.setError(null);
        confirmPasswordLayout.setError(null);

        if (fullName.isEmpty()) {
            isValid = false;
            fullNameLayout.setError("Full name is required");
        }

        if (email.isEmpty()) {
            isValid = false;
            emailLayout.setError("Email is required");
        }
        if (password.isEmpty()) {
            isValid = false;
            passwordLayout.setError("Password is required");
        }
        if (confirmPassword.isEmpty()) {
            isValid = false;
            confirmPasswordLayout.setError("Confirm Password is required");
        }

        if (!password.equals(confirmPassword)) {
            isValid = false;
            passwordLayout.setError("Passwords must match");
            confirmPasswordLayout.setError("Passwords must match");
        }

        if (isValid) {
            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {

                        if (task.isSuccessful()) {

                            String uid = mAuth.getUid();
                            User user = new User(uid, fullName, email, password,false);
                            db.collection("users").document(uid)
                                    .set(user)
                                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                                        @Override
                                        public void onSuccess(Void aVoid) {
                                            Toast.makeText(RegisterActivity.this, "Registration successful!",
                                                    Toast.LENGTH_SHORT).show();
                                            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                                        }

                                    })
                                    .addOnFailureListener(new OnFailureListener() {
                                        @Override
                                        public void onFailure(@NonNull Exception e) {
                                            Toast.makeText(RegisterActivity.this, e.getMessage(),
                                                    Toast.LENGTH_SHORT).show();
                                        }
                                    });


                        } else {
                            // Check registration error
                            String error = task.getException().getMessage();

                            Toast.makeText(this, error,
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }
}