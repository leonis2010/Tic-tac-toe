package org.datasource.model;

import java.util.UUID;

public class GameEntity {
    private UUID id;
    private GameBoardEntity board;
    private boolean isPlayerTurn;

    public GameEntity() {
        this.id = UUID.randomUUID();
        this.board = new GameBoardEntity();
        this.isPlayerTurn = true;
    }

    public GameEntity(UUID id, GameBoardEntity board) {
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

    public GameBoardEntity getBoard() {
        return board;
    }

    public void setBoard(GameBoardEntity board) {
        this.board = board;
    }

    public boolean isPlayerTurn() {
        return isPlayerTurn;
    }

    public void setPlayerTurn(boolean playerTurn) {
        isPlayerTurn = playerTurn;
    }
}