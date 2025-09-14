package com.etna.pictionis.viewmodel;

import androidx.lifecycle.ViewModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class AuthViewModel extends ViewModel {
    private FirebaseAuth auth = FirebaseAuth.getInstance();

    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    public void login(String email, String password, OnAuthCompleteListener listener) {
        if (email.isEmpty() || password.isEmpty()) {
            listener.onFailure("Les champs email et mot de passe sont obligatoires.");
            return;
        }

        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        listener.onSuccess(auth.getCurrentUser());
                    } else {
                        listener.onFailure(task.getException() != null ? task.getException().getMessage() : "Erreur inconnue");
                    }
                });
    }

    public void register(String email, String password, OnAuthCompleteListener listener) {
        if (email.isEmpty() || password.isEmpty()) {
            listener.onFailure("Les champs email et mot de passe sont obligatoires.");
            return;
        }

        if (password.length() < 6) {
            listener.onFailure("Le mot de passe doit contenir au moins 6 caractères.");
            return;
        }

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        listener.onSuccess(auth.getCurrentUser());
                    } else {
                        listener.onFailure(task.getException() != null ? task.getException().getMessage() : "Erreur inconnue");
                    }
                });
    }

    public void logout(OnLogoutCompleteListener listener) {
        auth.signOut();
        listener.onLogout();
    }

    public interface OnAuthCompleteListener {
        void onSuccess(FirebaseUser user);
        void onFailure(String message);
    }

    public interface OnLogoutCompleteListener {
        void onLogout();
    }
}

