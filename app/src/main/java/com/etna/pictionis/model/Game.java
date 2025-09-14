package com.etna.pictionis.model;

import java.util.List;

public class Game {
    private String gameId;
    private List<String> players;
    private String currentDrawer;
    private String wordToGuess;
    private boolean isActive;

    public Game(){}

    public Game(String gameId, List<String> players, String currentDrawer, String wordToGuess, boolean isActive){
        this.gameId = gameId;
        this.players = players;
        this.currentDrawer = currentDrawer;
        this.wordToGuess = wordToGuess;
        this.isActive = isActive;
    }

    public String getGameId() { return gameId; }
    public List<String> getPlayers() { return players; }
    public String getCurrentDrawer() { return currentDrawer; }
    public String getWordToGuess() { return wordToGuess; }
    public boolean isActive() { return isActive; }

}
