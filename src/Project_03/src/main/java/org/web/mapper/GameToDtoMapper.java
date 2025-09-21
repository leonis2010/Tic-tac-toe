package org.web.mapper;

import org.domain.model.Game;
import org.domain.model.GameBoard;
import org.web.model.GameBoardDto;
import org.web.model.GameDto;
import org.springframework.stereotype.Component;
@Component 
public class GameToDtoMapper {
    
    public GameDto mapToDto(Game game) {
        if (game == null) {
            return null;
        }
        
        GameBoardDto boardDto = mapBoardToDto(game.getBoard());
        GameDto gameDto = new GameDto(game.getId(), boardDto);
        gameDto.setPlayerTurn(game.isPlayerTurn());
        return gameDto;
    }
    
    public GameBoardDto mapBoardToDto(GameBoard gameBoard) {
        if (gameBoard == null) {
            return null;
        }
        return new GameBoardDto(gameBoard.getBoard());
    }
}