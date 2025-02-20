# Tic-Tac-Toe (Morpion) — API Spring Boot

Jeu du morpion réalisé sous forme d'une **API REST** en Java avec Spring Boot.
Le serveur gère l'état des parties (plateau, joueur courant, vainqueur) et les
expose via des endpoints HTTP. Une petite interface web cliquable, servie par
l'application, permet d'y jouer dans le navigateur.

## Stack technique

- **Java 17**, **Spring Boot 3.4.2**
- **Spring Web** — exposition de l'API REST
- **Spring Data JPA** + **Hibernate** — persistance des parties
- **H2** — base de données en mémoire
- **Lombok** — réduction du code répétitif (getters/setters, constructeurs)
- **Maven** (via le wrapper `mvnw`)

## Architecture

Le projet suit une architecture en couches classique :

```
src/main/java/com/example/tictactoe/
├── TictactoeApplication.java     # point d'entrée Spring Boot
├── model/
│   ├── Game.java                 # entité JPA : plateau, joueur courant, statut
│   └── BoardConverter.java       # conversion du plateau 3x3 <-> chaîne (persistance)
├── repository/
│   └── GameRepository.java       # accès aux données (JpaRepository)
├── service/
│   └── GameService.java          # logique métier (coups, validation, gagnant)
└── controller/
    └── GameController.java        # endpoints REST
src/main/resources/
├── application.properties        # configuration (H2, console, JPA)
└── static/index.html             # interface web (grille cliquable)
```

## Étapes de conception

1. **Modélisation du domaine.** Une partie est représentée par l'entité `Game` :
   un plateau `3x3` (`String[][]` contenant `"X"`, `"O"` ou `null`), le joueur
   courant (`"X"` ou `"O"`) et un statut (`IN_PROGRESS`, `X_WON`, `O_WON`, `DRAW`).

2. **Persistance du plateau.** JPA ne sait pas mapper directement un tableau 2D.
   Un `AttributeConverter` (`BoardConverter`) sérialise le plateau en une chaîne
   de 9 caractères (ex. `X___O___X`, `_` pour une case vide) stockée dans une
   seule colonne, et le reconstruit à la lecture.

3. **Couche d'accès aux données.** `GameRepository` étend `JpaRepository<Game, Long>`
   pour bénéficier des opérations CRUD sans code.

4. **Logique métier.** `GameService` centralise les règles du jeu :
   - `createGame()` : initialise une partie vide ;
   - `makeMove(id, row, col)` : valide le coup (limites du plateau, case libre),
     place le pion, change de joueur et recalcule le statut ;
   - `checkWinner(board)` : teste les lignes, colonnes et diagonales, puis le
     match nul.

5. **Exposition REST.** `GameController` traduit ces opérations en endpoints HTTP
   et gère les erreurs (case occupée → 409, coup hors limites → 400, partie
   introuvable → 404).

6. **Interface web.** Une page statique `index.html` (HTML/CSS/JS) dessine la
   grille, démarre une partie au chargement et appelle l'API à chaque clic.

## API REST

Base : `http://localhost:8080/api/game`

| Méthode | Endpoint                | Description                                  |
| ------- | ----------------------- | -------------------------------------------- |
| `POST`  | `/start`                | Démarre une partie, renvoie la partie créée  |
| `POST`  | `/{id}/move?row=&col=`  | Joue un coup (row et col de 0 à 2)           |
| `GET`   | `/{id}/status`          | Renvoie l'état de la partie                  |
| `GET`   | `/{id}/check-winner`    | Renvoie le statut (vainqueur / en cours)     |

Exemple de réponse :

```json
{
  "id": 1,
  "board": [["X", null, null], [null, "O", null], [null, null, null]],
  "currentPlayer": "X",
  "status": "IN_PROGRESS"
}
```

## Lancer le projet

Prérequis : **JDK 17+**. Depuis le dossier `tictactoe` :

```bash
./mvnw spring-boot:run          # macOS / Linux / Git Bash
.\mvnw.cmd spring-boot:run      # Windows (PowerShell / cmd)
```

L'application démarre sur `http://localhost:8080`.

## Comment jouer / tester

- **Interface web** : ouvrir `http://localhost:8080` — grille cliquable.
- **API** : avec curl, Postman ou l'extension *REST Client* de VS Code
  (voir le tableau des endpoints ci-dessus).
- **Base H2** : `http://localhost:8080/h2-console`
  (URL JDBC `jdbc:h2:mem:tictactoe`, utilisateur `sa`, sans mot de passe).
- **Tests** : `./mvnw test` (le test `contextLoads` vérifie le démarrage du contexte).

> La base est **en mémoire** : les parties sont réinitialisées à chaque redémarrage.

## Auteur

Projet réalisé par Clément Coiffier.
