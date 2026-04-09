package com.example.myapplication;   // ⚠️ MUST match your project

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import android.content.Intent;
public class MainActivity extends AppCompatActivity {

    EditText email, password;
    Button btnLogin;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Link XML IDs
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        btnLogin = findViewById(R.id.btnLogin);

        // Firebase init
        mAuth = FirebaseAuth.getInstance();

        // Button click
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginUser();
            }
        });
    }

    private void loginUser() {

        String userEmail = email.getText().toString().trim();
        String userPass = password.getText().toString().trim();

        mAuth.signInWithEmailAndPassword(userEmail, userPass)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        if (mAuth.getCurrentUser() != null) {

                            String uid = mAuth.getCurrentUser().getUid();

                            FirebaseFirestore db = FirebaseFirestore.getInstance();

                            db.collection("users").document(uid)
                                    .get()
                                    .addOnSuccessListener(documentSnapshot -> {

                                        if (documentSnapshot.exists()) {

                                            String role = documentSnapshot.getString("role");

                                            if ("admin".equals(role)) {

                                                Toast.makeText(MainActivity.this,
                                                        "Welcome Admin",
                                                        Toast.LENGTH_SHORT).show();

                                                Intent intent = new Intent(MainActivity.this, AdminDashboardActivity.class);
                                                startActivity(intent);
                                                finish();

                                            } else {

                                                Toast.makeText(MainActivity.this,
                                                        "Welcome Tenant",
                                                        Toast.LENGTH_SHORT).show();
                                            }

                                        } else {
                                            Toast.makeText(MainActivity.this,
                                                    "No role found",
                                                    Toast.LENGTH_SHORT).show();
                                        }
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(MainActivity.this,
                                                "Firestore error",
                                                Toast.LENGTH_SHORT).show();
                                    });
                        }

                    } else {
                        Toast.makeText(MainActivity.this,
                                "Login Failed",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
}