package com.example.tictactoe.service;

import com.example.tictactoe.model.Game;
import com.example.tictactoe.repository.GameRepository;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GameService {

    private final GameRepository gameRepository;

    public Game createGame() {
        Game game = new Game();
        game.setBoard(new String[3][3]);
        game.setCurrentPlayer("X");
        game.setStatus("IN_PROGRESS");
        return gameRepository.save(game);
    }

    public Game makeMove(Long gameId, int row, int col) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new RuntimeException("Game not found"));
    
        String[][] board = game.getBoard();
    
        // Vérification des limites du plateau
        if (row < 0 || row >= 3 || col < 0 || col >= 3) {
            throw new IllegalArgumentException("Move out of bounds");
        }
    
        // Vérification si la case est déjà occupée
        if (board[row][col] != null) {
            throw new IllegalStateException("Cell already occupied");
        }
    
        board[row][col] = game.getCurrentPlayer();
        game.setCurrentPlayer(game.getCurrentPlayer().equals("X") ? "O" : "X");
        game.setStatus(checkWinner(board));
    
        return gameRepository.save(game);
    }

    public Game getGameStatus(Long gameId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new RuntimeException("Game not found"));
    
        // Vérifier si le jeu a démarré
        if ("IN_PROGRESS".equals(game.getStatus())) {
            return game;
        } else {
            throw new RuntimeException("Game has not started yet");
        }
    }
    

    public String checkGameWinner(Long gameId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new RuntimeException("Game not found"));
        return game.getStatus();
    }

    
    private String checkWinner(String[][] board) {
        for (int i = 0; i < 3; i++) {
            if (board[i][0] != null && board[i][0].equals(board[i][1]) && board[i][1].equals(board[i][2])) {
                return board[i][0] + "_WON";
            }
            if (board[0][i] != null && board[0][i].equals(board[1][i]) && board[1][i].equals(board[2][i])) {
                return board[0][i] + "_WON";
            }
        }
        if (board[0][0] != null && board[0][0].equals(board[1][1]) && board[1][1].equals(board[2][2])) {
            return board[0][0] + "_WON";
        }
        if (board[0][2] != null && board[0][2].equals(board[1][1]) && board[1][1].equals(board[2][0])) {
            return board[0][2] + "_WON";
        }

        for (String[] row : board) {
            for (String cell : row) {
                if (cell == null) {
                    return "IN_PROGRESS";
                }
            }
        }
        return "DRAW";
    }
}
