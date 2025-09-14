package com.etna.pictionis.view;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.etna.pictionis.R;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;

public class GameActivity extends AppCompatActivity {

    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private DatabaseReference drawingRef;
    private CollectionReference chatRef;

    private String gameId, currentPlayerId, creatorId, wordToGuess, drawerId, currentUserName = "Anonyme";

    // Views
    private FirebaseDrawingView drawingView;
    private TextView tvGameCode, tvGameCodeLobby, tvGameStatus, tvWordToDraw;
    private EditText etGuess;
    private Button btnSendGuess, btnStartGame;
    private ImageButton btnChat;
    private LinearLayout gameLayout, lobbyLayout, guessLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        retrieveIntentData();
        setupFirebaseReferences();
        initUI();
        setupInitialUI();
        setupChatSystem();
        setupGuessingSystem();
        checkGameStatus();
    }

    private void retrieveIntentData() {
        gameId = getIntent().getStringExtra("gameId");
        currentPlayerId = getIntent().getStringExtra("playerId");
        currentUserName = getIntent().getStringExtra("username");

        if (gameId == null || currentPlayerId == null) {
            Toast.makeText(this, "Erreur : gameId ou playerId manquant", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupFirebaseReferences() {
        drawingRef = FirebaseDatabase.getInstance().getReference("games").child(gameId).child("drawings");
        chatRef = db.collection("games").document(gameId).collection("chat");
    }

    private void initUI() {
        drawingView = findViewById(R.id.drawingView);
        tvGameCode = findViewById(R.id.tvGameCode);
        tvGameCodeLobby = findViewById(R.id.tvGameCodeLobby);
        tvGameStatus = findViewById(R.id.tvGameStatus);
        tvWordToDraw = findViewById(R.id.tvWordToDraw);
        etGuess = findViewById(R.id.etGuess);
        btnSendGuess = findViewById(R.id.btnSendGuess);
        btnStartGame = findViewById(R.id.btnStartGame);
        gameLayout = findViewById(R.id.gameLayout);
        lobbyLayout = findViewById(R.id.lobbyLayout);
        guessLayout = findViewById(R.id.guessLayout);
        btnChat = findViewById(R.id.btnChat);
    }

    private void setupInitialUI() {
        tvGameCode.setText("Code : " + gameId);
        tvGameCodeLobby.setText("Code : " + gameId);
        gameLayout.setVisibility(View.GONE);
        lobbyLayout.setVisibility(View.VISIBLE);
    }

    private void checkGameStatus() {
        DocumentReference gameRef = db.collection("games").document(gameId);

        gameRef.addSnapshotListener((documentSnapshot, e) -> {
            if (e != null || documentSnapshot == null || !documentSnapshot.exists()) return;

            List<String> players = (List<String>) documentSnapshot.get("players");
            boolean isStarted = Boolean.TRUE.equals(documentSnapshot.getBoolean("isStarted"));
            creatorId = documentSnapshot.getString("creatorId");

            if (players == null) return;

            tvGameStatus.setText(players.size() < 2
                    ? "En attente d'autres joueurs..."
                    : players.size() + " joueurs présents");

            if (players.size() >= 2 && currentPlayerId.equals(creatorId) && !isStarted) {
                btnStartGame.setVisibility(View.VISIBLE);
                btnStartGame.setOnClickListener(v -> startGame(gameRef, players));
            } else {
                btnStartGame.setVisibility(View.GONE);
            }

            if (isStarted) startGameLogic(documentSnapshot);
        });
    }

   private void startGame(DocumentReference gameRef, List<String> players) {
      List<String> words = readWordsFromFile();
      wordToGuess = words.get(new Random().nextInt(words.size()));
      drawerId = players.get(new Random().nextInt(players.size()));
      drawingRef.removeValue();
      gameRef.update("isStarted", true, "wordToGuess", wordToGuess, "drawerId", drawerId);
    }

    private List<String> readWordsFromFile() {
        List<String> words = new ArrayList<>();
        try (InputStream inputStream = getResources().openRawResource(R.raw.words);
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            while ((line = reader.readLine()) != null) {
                words.add(line.trim());
            }
        } catch (IOException e) {
            Log.e("GameActivity", "Error reading words file", e);
        }
        return words;
    }


    private void startGameLogic(DocumentSnapshot snapshot) {
        wordToGuess = snapshot.getString("wordToGuess");
        drawerId = snapshot.getString("drawerId");

        boolean isDrawer = drawerId.equals(currentPlayerId);
        drawingView.setIsDrawer(isDrawer);
        drawingView.setGameId(gameId);

        // Update UI
        lobbyLayout.setVisibility(View.GONE);
        gameLayout.setVisibility(View.VISIBLE);

        tvGameStatus.setText(isDrawer ? "Tu dessines : " + wordToGuess : "Trouve le mot !");
        tvWordToDraw.setVisibility(isDrawer ? View.VISIBLE : View.GONE);
        tvWordToDraw.setText(isDrawer ? "Mot : " + wordToGuess : "");
        guessLayout.setVisibility(isDrawer ? View.GONE : View.VISIBLE);
    }

    private void setupGuessingSystem() {
        btnSendGuess.setOnClickListener(v -> {
            String guess = etGuess.getText().toString().trim();
            if (guess.equalsIgnoreCase(wordToGuess)) {
                Toast.makeText(this, "Bravo ! Vous avez trouvé le mot !", Toast.LENGTH_SHORT).show();
                restartGame();
            } else {
                Toast.makeText(this, "Mauvaise réponse !", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupChatSystem() {
        btnChat.setOnClickListener(v -> showChatDialog());
    }

    private void showChatDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_chat, null);
        builder.setView(dialogView);

        ListView listView = dialogView.findViewById(R.id.lvChat);
        EditText etMessage = dialogView.findViewById(R.id.etMessage);
        Button btnSend = dialogView.findViewById(R.id.btnSendMessage);

        List<Map<String, String>> chatMessages = new ArrayList<>();
        ChatAdapter adapter = new ChatAdapter(this, chatMessages, currentUserName);

        listView.setAdapter(adapter);

        chatRef.orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null || snapshots == null) return;
                    chatMessages.clear();
                    for (DocumentSnapshot doc : snapshots) {
                        Map<String, String> message = new HashMap<>();
                        message.put("sender", doc.getString("sender"));
                        message.put("text", doc.getString("text"));
                        chatMessages.add(message);
                    }
                    adapter.notifyDataSetChanged();
                    listView.smoothScrollToPosition(adapter.getCount() - 1);
                });

        btnSend.setOnClickListener(v -> {
            String message = etMessage.getText().toString().trim();
            if (!message.isEmpty()) {
                Map<String, Object> chatMessage = new HashMap<>();
                chatMessage.put("text", message);
                chatMessage.put("sender", currentUserName);
                chatMessage.put("timestamp", FieldValue.serverTimestamp());

                chatRef.add(chatMessage)
                        .addOnSuccessListener(doc -> etMessage.setText(""))
                        .addOnFailureListener(err -> Toast.makeText(this, "Message non envoyé", Toast.LENGTH_SHORT).show());
            }
        });

        builder.setPositiveButton("Fermer", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    private void restartGame() {
        startActivity(new Intent(this, DashboardActivity.class));
        finish();
    }
}
