package com.example.greendrop;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;


import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private EditText emailField, passwordField;
    private Button loginBtn;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailField = findViewById(R.id.emailField);
        passwordField = findViewById(R.id.passwordField);
        loginBtn = findViewById(R.id.loginBtn);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = emailField.getText().toString().trim();
                String password = passwordField.getText().toString().trim();

                if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                    Toast.makeText(LoginActivity.this, "Please enter email and password", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Try to sign in first
                mAuth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                FirebaseUser user = mAuth.getCurrentUser();
                                goToMainActivity(user);
                            } else {
                                // If sign in fails, try sign up
                                mAuth.createUserWithEmailAndPassword(email, password)
                                        .addOnCompleteListener(signUpTask -> {
                                            if (signUpTask.isSuccessful()) {
                                                FirebaseUser newUser = mAuth.getCurrentUser();
                                                createUserDocument(newUser, email);
                                            } else {
                                                Toast.makeText(LoginActivity.this, "Authentication Failed: " + signUpTask.getException().getMessage(), Toast.LENGTH_SHORT).show();
                                            }
                                        });
                            }
                        });
            }
        });
    }

    private void createUserDocument(FirebaseUser user, String email) {
        if (user == null) return;

        DocumentReference userRef = db.collection("users").document(user.getUid());

        Map<String, Object> userMap = new HashMap<>();
        userMap.put("email", email);
        userMap.put("totalPoints", 0);
        userMap.put("bottlesRecycled", 0);
        userMap.put("co2Saved", 0.0);

        userRef.set(userMap).addOnSuccessListener(aVoid -> {
            Toast.makeText(LoginActivity.this, "Welcome " + email, Toast.LENGTH_SHORT).show();
            goToMainActivity(mAuth.getCurrentUser());
        });
    }

    private void goToMainActivity(FirebaseUser user) {
        if (user == null) return;
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
