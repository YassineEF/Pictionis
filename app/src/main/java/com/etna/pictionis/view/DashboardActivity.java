package com.etna.pictionis.view;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.etna.pictionis.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class DashboardActivity extends AppCompatActivity {
    private FirebaseAuth auth;
    private TextView welcomeMessage;
    private Button btnLogout, btnCreateGame, btnJoinGame;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private String firstName;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        auth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = auth.getCurrentUser();

        welcomeMessage = findViewById(R.id.tvWelcome);
        btnLogout = findViewById(R.id.btnLogout);
        btnCreateGame = findViewById(R.id.btnCreateGame);
        btnJoinGame = findViewById(R.id.btnJoinGame);

        if(currentUser != null){
            DocumentReference userRef = db.collection("users").document(currentUser.getUid());
            userRef.get().addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    firstName = documentSnapshot.getString("firstName");
                    welcomeMessage.setText("Bienvenue " + firstName);
                } else {
                    Toast.makeText(this, "Utilisateur non trouvé", Toast.LENGTH_SHORT).show();
                }
            }).addOnFailureListener(e -> {
                Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
        }else{
            Toast.makeText(this, "Utilisateur non connecté", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }
        btnCreateGame.setOnClickListener(v -> {
            String gameId = db.collection("games").document().getId().substring(0, 6);
            if (currentUser == null) return;

            Map<String, Object> gameData = new HashMap<>();
            gameData.put("creatorId", currentUser.getUid());
            gameData.put("isStarted", false);
            gameData.put("players", Arrays.asList(currentUser.getUid())); // Liste des joueurs

            db.collection("games").document(gameId).set(gameData)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Partie créée ! Code: " + gameId, Toast.LENGTH_LONG).show();
                        Intent intent = new Intent(DashboardActivity.this, GameActivity.class);
                        intent.putExtra("gameId", gameId);
                        intent.putExtra("playerId", currentUser.getUid());
                        intent.putExtra("action", "create");
                        intent.putExtra("username", firstName);
                        startActivity(intent);
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(DashboardActivity.this, "Erreur lors de la création", Toast.LENGTH_SHORT).show();
                        Log.e("DashboardActivity", "Erreur lors de la création de la partie", e);
                    });
        });


        btnJoinGame.setOnClickListener(v -> {
            EditText input = new EditText(this);
            input.setHint("Entrez le code de la partie");

            new AlertDialog.Builder(this)
                    .setTitle("Rejoindre une partie")
                    .setView(input)
                    .setPositiveButton("Rejoindre", (dialog, which) -> {
                        String gameId = input.getText().toString().trim();
                        if (gameId.isEmpty()) {
                            Toast.makeText(this, "Veuillez entrer un code valide", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        DocumentReference gameRef = db.collection("games").document(gameId);
                        gameRef.get().addOnSuccessListener(documentSnapshot -> {
                            if (!documentSnapshot.exists()) {
                                Toast.makeText(this, "Partie introuvable", Toast.LENGTH_SHORT).show();
                                return;
                            }

                            Boolean isStarted = documentSnapshot.getBoolean("isStarted");
                            if (Boolean.TRUE.equals(isStarted)) {
                                Toast.makeText(this, "Cette partie a déjà commencé", Toast.LENGTH_SHORT).show();
                                return;
                            }

                            gameRef.update("players", FieldValue.arrayUnion(currentUser.getUid()))
                                    .addOnSuccessListener(aVoid -> {
                                        Intent intent = new Intent(DashboardActivity.this, GameActivity.class);
                                        intent.putExtra("gameId", gameId);
                                        intent.putExtra("playerId", currentUser.getUid());
                                        intent.putExtra("action", "join");
                                        intent.putExtra("username", firstName);
                                        startActivity(intent);
                                    })
                                    .addOnFailureListener(e ->
                                            Toast.makeText(DashboardActivity.this, "Erreur de connexion", Toast.LENGTH_SHORT).show()
                                    );

                        }).addOnFailureListener(e ->
                                Toast.makeText(DashboardActivity.this, "Erreur Firestore", Toast.LENGTH_SHORT).show()
                        );
                    })
                    .setNegativeButton("Annuler", null)
                    .show();
        });

        btnLogout.setOnClickListener(v -> {
            auth.signOut();
            Toast.makeText(DashboardActivity.this, "Déconnexion réussie", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }
}
