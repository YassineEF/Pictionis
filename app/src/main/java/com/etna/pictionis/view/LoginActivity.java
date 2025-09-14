package com.etna.pictionis.view;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.etna.pictionis.R;
import com.etna.pictionis.viewmodel.AuthViewModel;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {
    private AuthViewModel authViewModel;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        FirebaseUser currentUser = authViewModel.getCurrentUser();
        if (currentUser != null) {
            Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
            startActivity(intent);
            finish();
        }

        findViewById(R.id.btnLogin).setOnClickListener(v -> {
            String email = ((EditText) findViewById(R.id.etEmail)).getText().toString();
            String password = ((EditText) findViewById(R.id.etPassword)).getText().toString();

            findViewById(R.id.progressBar).setVisibility(View.VISIBLE);

            authViewModel.login(email, password, new AuthViewModel.OnAuthCompleteListener() {
                @Override
                public void onSuccess(FirebaseUser user) {
                    findViewById(R.id.progressBar).setVisibility(View.GONE);
                    Toast.makeText(LoginActivity.this, "Connexion réussie", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                    startActivity(intent);
                    finish();
                }

                @Override
                public void onFailure(String message) {
                    findViewById(R.id.progressBar).setVisibility(View.GONE);
                    Toast.makeText(LoginActivity.this, "Erreur : " + message, Toast.LENGTH_SHORT).show();
                }
            });
        });

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            authViewModel.logout(() -> {
                Toast.makeText(LoginActivity.this, "Déconnexion réussie", Toast.LENGTH_SHORT).show();
            });
        });
    }
}