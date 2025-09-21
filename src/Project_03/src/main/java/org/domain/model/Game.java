package org.domain.model;

import java.util.UUID;

public class Game {
    private UUID id;
    private GameBoard board;
    private boolean isPlayerTurn; // true - ход игрока, false - ход компьютера

    public Game() {
        this.id = UUID.randomUUID();
        this.board = new GameBoard();
        this.isPlayerTurn = true; // Игрок ходит первым (крестики)
    }

    public Game(UUID id, GameBoard board) {
        this.id = id;
        this.board = board;
        this.isPlayerTurn = true;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public GameBoard getBoard() {
        return board;
    }

    public void setBoard(GameBoard board) {
        this.board = board;
    }

    public boolean isPlayerTurn() {
        return isPlayerTurn;
    }

    public void setPlayerTurn(boolean playerTurn) {
        isPlayerTurn = playerTurn;
    }
}