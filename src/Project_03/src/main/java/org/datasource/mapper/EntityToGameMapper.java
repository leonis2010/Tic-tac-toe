package org.datasource.mapper;

import org.datasource.model.GameBoardEntity;
import org.datasource.model.GameEntity;
import org.domain.model.Game;
import org.domain.model.GameBoard;

public class EntityToGameMapper {

    public Game mapToDomain(GameEntity entity) {
        if (entity == null) {
            return null;
        }

        GameBoard gameBoard = mapBoardToDomain(entity.getBoard());
        Game game = new Game(entity.getId(), gameBoard);
        game.setPlayerTurn(entity.isPlayerTurn());
        return game;
    }

    public GameBoard mapBoardToDomain(GameBoardEntity boardEntity) {
        if (boardEntity == null) {
            return null;
        }
        return new GameBoard(boardEntity.getBoard());
    }
}