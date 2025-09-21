package org.datasource.mapper;

import org.datasource.model.GameBoardEntity;
import org.datasource.model.GameEntity;
import org.domain.model.Game;
import org.domain.model.GameBoard;

public class GameToEntityMapper {

    public GameEntity mapToEntity(Game game) {
        if (game == null) {
            return null;
        }

        GameBoardEntity boardEntity = mapBoardToEntity(game.getBoard());
        return new GameEntity(game.getId(), boardEntity);
    }

    public GameBoardEntity mapBoardToEntity(GameBoard gameBoard) {
        if (gameBoard == null) {
            return null;
        }
        return new GameBoardEntity(gameBoard.getBoard());
    }
}