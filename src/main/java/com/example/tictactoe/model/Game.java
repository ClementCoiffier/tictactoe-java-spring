package com.example.tictactoe.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Game {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Convert(converter = BoardConverter.class)
    @Column(length = 9)
    private String[][] board = new String[3][3];

    private String currentPlayer = "X";
    private String status = "IN_PROGRESS"; // "IN_PROGRESS", "X_WON", "O_WON", "DRAW"
}
