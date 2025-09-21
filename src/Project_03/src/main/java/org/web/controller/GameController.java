package org.web.controller;

import org.domain.service.GameService;
import org.domain.model.Game;
import org.domain.service.impl.GameServiceImplWithRepository;
import org.web.mapper.DtoToGameMapper;
import org.web.mapper.GameToDtoMapper;
import org.web.model.GameDto;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@RestController//Это контроллер - класс, который обрабатывает HTTP запросы
@RequestMapping("/api/games")//Не нужно повторять /api/games в каждом методе и Все пути начинаются
@CrossOrigin(origins = "*")// разрешает запросы с любых сайтов
public class GameController {

    // Внедрение зависимостей через конструктор
    private final GameService gameService;
    private final GameToDtoMapper gameToDtoMapper;
    private final DtoToGameMapper dtoToGameMapper;

    // Внедряем ВСЕ зависимости через конструктор
    @Autowired
    public GameController(
            GameService gameService,
            GameToDtoMapper gameToDtoMapper,
            DtoToGameMapper dtoToGameMapper) {
        this.gameService = gameService;
        this.gameToDtoMapper = gameToDtoMapper;
        this.dtoToGameMapper = dtoToGameMapper;
    }

    /**
     * Создание новой игры
     */
    @PostMapping("/start")
    public ResponseEntity<GameDto> startNewGame() {
        try {
            Game newGame = new Game();

            // Сохраняем новую игру
            ((GameServiceImplWithRepository) gameService).saveGame(newGame);

            // Преобразуем в DTO
            GameDto gameDto = gameToDtoMapper.mapToDto(newGame);
            gameDto.setStatus("IN_PROGRESS");
            // Возвращаем ответ с кодом 201 (CREATED)
            return new ResponseEntity<>(gameDto, HttpStatus.CREATED);
        } catch (Exception e) {
            GameDto errorDto = new GameDto();
            errorDto.setStatus("ERROR: Internal server error - " + e.getMessage());
            // В случае ошибки возвращаем 500 (INTERNAL_SERVER_ERROR)
            return new ResponseEntity<>(errorDto, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Основной метод: игрок делает ход, компьютер отвечает
     * POST /api/games/{gameId}
     */
    @PostMapping("/{gameId}")
    public ResponseEntity<GameDto> makeMove(
            @PathVariable UUID gameId,
            @RequestBody GameDto updatedGameDto) {

        try {
            // 1. Проверяем, существует ли игра
            Optional<Game> optionalGame = ((GameServiceImplWithRepository) gameService).findGameById(gameId);

            if (optionalGame.isEmpty()) {
                GameDto errorDto = new GameDto();
                errorDto.setStatus("ERROR: Game not found");
                return new ResponseEntity<>(errorDto, HttpStatus.NOT_FOUND);
            }

            Game originalGame = optionalGame.get();

            // 2. Преобразуем DTO в domain модель
            Game updatedGame = this.dtoToGameMapper.mapToDomain(updatedGameDto);

            // 3. Валидируем игровое поле
            if (!gameService.validateGameBoard(updatedGame, originalGame.getBoard())) {
                GameDto errorDto = new GameDto();
                errorDto.setStatus("ERROR: Invalid game board - previous moves were changed");
                return new ResponseEntity<>(errorDto, HttpStatus.BAD_REQUEST);
            }

            // 4. Проверяем, что игра еще не закончена
            int gameStatus = gameService.checkGameEnd(updatedGame);
            if (gameStatus != 2) { // 2 = игра продолжается
                GameDto responseDto = this.gameToDtoMapper.mapToDto(updatedGame);
                responseDto.setStatus(getStatusString(gameStatus));
                return new ResponseEntity<>(responseDto, HttpStatus.OK);
            }

            // 5. Проверяем, что сейчас ход игрока
            if (!updatedGame.isPlayerTurn()) {
                GameDto errorDto = new GameDto();
                errorDto.setStatus("ERROR: Not player's turn");
                return new ResponseEntity<>(errorDto, HttpStatus.BAD_REQUEST);
            }

            // 6. Проверяем, что ход валидный (клетка пустая)
            if (!isValidMove(originalGame, updatedGame)) {
                GameDto errorDto = new GameDto();
                errorDto.setStatus("ERROR: Invalid move - cell is not empty or multiple changes");
                return new ResponseEntity<>(errorDto, HttpStatus.BAD_REQUEST);
            }

            // 7. Обновляем игру (ход игрока сделан)
            updatedGame.setPlayerTurn(false);

            // 8. Проверяем, не выиграл ли игрок
            int playerWinStatus = gameService.checkGameEnd(updatedGame);
            if (playerWinStatus != 2) {
                ((GameServiceImplWithRepository) gameService).saveGame(updatedGame);
                GameDto responseDto = this.gameToDtoMapper.mapToDto(updatedGame);
                responseDto.setStatus(getStatusString(playerWinStatus));
                return new ResponseEntity<>(responseDto, HttpStatus.OK);
            }

            // 9. Ход компьютера (если игра продолжается)
            java.awt.Point computerMove = gameService.getNextMoveByMinimax(updatedGame);

            if (computerMove.x != -1 && computerMove.y != -1) {
                // Делаем ход компьютера
                updatedGame.getBoard().setCell(computerMove.x, computerMove.y, -1); // нолик
                updatedGame.setPlayerTurn(true);
            }

            // 10. Проверяем результат после хода компьютера
            int finalStatus = gameService.checkGameEnd(updatedGame);
            GameDto responseDto = this.gameToDtoMapper.mapToDto(updatedGame);
            responseDto.setStatus(getStatusString(finalStatus));

            // 11. Сохраняем обновленную игру
            ((GameServiceImplWithRepository) gameService).saveGame(updatedGame);

            return new ResponseEntity<>(responseDto, HttpStatus.OK);

        } catch (Exception e) {
            GameDto errorDto = new GameDto();
            errorDto.setStatus("ERROR: Internal server error - " + e.getMessage());
            return new ResponseEntity<>(errorDto, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Получение текущего состояния игры
     */
    @GetMapping("/{gameId}")
    public ResponseEntity<GameDto> getGame(@PathVariable UUID gameId) {
        try {
            Optional<Game> optionalGame = ((GameServiceImplWithRepository) gameService)
                    .findGameById(gameId);

            if (optionalGame.isEmpty()) {
                GameDto errorDto = new GameDto();
                errorDto.setStatus("ERROR: Game not found");
                return new ResponseEntity<>(errorDto, HttpStatus.NOT_FOUND);
            }

            Game game = optionalGame.get();
            GameDto gameDto = this.gameToDtoMapper.mapToDto(game);

            // Устанавливаем статус игры
            int status = gameService.checkGameEnd(game);
            gameDto.setStatus(getStatusString(status));

            return new ResponseEntity<>(gameDto, HttpStatus.OK);
        } catch (Exception e) {
            GameDto errorDto = new GameDto();
            errorDto.setStatus("ERROR: Internal server error");
            return new ResponseEntity<>(errorDto, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Вспомогательные методы

    private boolean isValidMove(Game originalGame, Game updatedGame) {
        int[][] originalBoard = originalGame.getBoard().getBoard();
        int[][] updatedBoard = updatedGame.getBoard().getBoard();

        // Проверим, что размеры совпадают
        if (originalBoard.length != updatedBoard.length) {
            return false;
        }

        int differences = 0;
        int playerMoveRow = -1;
        int playerMoveCol = -1;

        // Ищем различия между досками
        for (int i = 0; i < originalBoard.length; i++) {
            for (int j = 0; j < originalBoard[i].length; j++) {
                if (originalBoard[i][j] != updatedBoard[i][j]) {
                    differences++;
                    playerMoveRow = i;
                    playerMoveCol = j;
                }
            }
        }

        // Должно быть ровно одно различие (ход игрока)
        if (differences != 1) {
            System.out.println("Invalid move: " + differences + " differences found");
            return false;
        }

        // Клетка должна была быть пустой, а стала занята игроком (1)
        boolean isValid = originalBoard[playerMoveRow][playerMoveCol] == 0 &&
                updatedBoard[playerMoveRow][playerMoveCol] == 1;

        if (!isValid) {
            System.out.println("Invalid cell state: was " + originalBoard[playerMoveRow][playerMoveCol] +
                    ", became " + updatedBoard[playerMoveRow][playerMoveCol]);
        }

        return isValid;
    }

    private String getStatusString(int gameStatus) {
        switch (gameStatus) {
            case 1: return "PLAYER_WON";
            case -1: return "COMPUTER_WON";
            case 0: return "DRAW";
            case 2: return "IN_PROGRESS";
            default: return "IN_PROGRESS";
        }
    }
}