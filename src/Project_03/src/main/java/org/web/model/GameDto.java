package org.web.model;

import java.util.UUID;

public class GameDto {
    private UUID id;
    private GameBoardDto board;
    private boolean isPlayerTurn;
    private String status; // "IN_PROGRESS", "PLAYER_WON", "COMPUTER_WON", "DRAW"

    public GameDto() {
    }

    public GameDto(UUID id, GameBoardDto board) {
        this.id = id;
        this.board = board;
        this.isPlayerTurn = true;
        this.status = "IN_PROGRESS";
    }

    // Геттеры и сеттеры
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public GameBoardDto getBoard() {
        return board;
    }

    public void setBoard(GameBoardDto board) {
        this.board = board;
    }

    public boolean isPlayerTurn() {
        return isPlayerTurn;
    }

    public void setPlayerTurn(boolean playerTurn) {
        isPlayerTurn = playerTurn;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}