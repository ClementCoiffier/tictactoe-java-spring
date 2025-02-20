package com.example.tictactoe.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Convertit le plateau 3x3 (String[][]) en une chaîne de 9 caractères pour
 * pouvoir le persister dans une seule colonne. Chaque case vaut "X", "O" ou
 * null (représenté par '_'). JPA ne sait pas mapper un tableau 2D directement,
 * d'où ce convertisseur.
 */
@Converter
public class BoardConverter implements AttributeConverter<String[][], String> {

    @Override
    public String convertToDatabaseColumn(String[][] board) {
        if (board == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder(9);
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                String cell = (board[i] == null) ? null : board[i][j];
                sb.append(cell == null ? "_" : cell);
            }
        }
        return sb.toString();
    }

    @Override
    public String[][] convertToEntityAttribute(String data) {
        String[][] board = new String[3][3];
        if (data == null) {
            return board;
        }
        for (int k = 0; k < 9 && k < data.length(); k++) {
            char c = data.charAt(k);
            board[k / 3][k % 3] = (c == '_') ? null : String.valueOf(c);
        }
        return board;
    }
}
