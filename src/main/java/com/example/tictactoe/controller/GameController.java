package com.example.tictactoe.controller;

import com.example.tictactoe.model.Game;
import com.example.tictactoe.service.GameService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/game")
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;

    @PostMapping("/start")
    public ResponseEntity<Game> startGame() {
        Game game = gameService.createGame();
        return ResponseEntity.ok(game);
    }

    @PostMapping("/{gameId}/move")
    public ResponseEntity<?> makeMove(@PathVariable Long gameId, @RequestParam int row, @RequestParam int col) {
        try {
            Game game = gameService.makeMove(gameId, row, col);
            return ResponseEntity.ok(game);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(409).body(e.getMessage()); // Conflit si la case est déjà occupée
        } catch (RuntimeException e) {
            return ResponseEntity.status(500).body(e.getMessage()); // Erreur interne
        }
    }

    @GetMapping("/{gameId}/status")
    public ResponseEntity<?> getGameStatus(@PathVariable Long gameId) {
        try {
            Game game = gameService.getGameStatus(gameId);
            return ResponseEntity.ok(game);
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(e.getMessage()); // Jeu non trouvé
        }
    }

    @GetMapping("/{gameId}/check-winner")
    public ResponseEntity<?> checkGameWinner(@PathVariable Long gameId) {
        try {
            String status = gameService.checkGameWinner(gameId);
            return ResponseEntity.ok(status);
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(e.getMessage()); // Jeu non trouvé
        }
    }
}
