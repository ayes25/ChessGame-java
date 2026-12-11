# Java-Based Chess Game with Player Management

**Course:** CS-322 — Software Construction (BSCS Semester 5)  
**Institution:** Islamabad Model College for Girls (IMCG), F-6/2, Islamabad  
**Supervisor:** Ma'am Aqsa  

## Team Members & Module Ownership
* **Ayesha Saeed (Roll No. 10):** Core Chess Engine (src/model/, src/engine/), Full-Stack Integration & SQLite JDBC Persistence (src/db/)
* **Javeria Qamar (Roll No. 19):** JavaFX Graphical User Interface & Board Design (src/gui/)
* **Minahil Batool (Roll No. 29):** Minimax AI Opponent with Alpha-Beta Pruning (src/ai/)

## Key Features (SRS v1.1 Compliant)
* **Account Management:** User registration & login with SHA-256 password hashing (players table).
* **Complete Chess Rules:** Legal piece movement, check detection, self-check prevention, checkmate, stalemate, castling, en passant, and pawn promotion.
* **Game Modes:** Local Human vs Human and Human vs Computer (Minimax AI).
* **Persistence & Leaderboard:** Relational SQLite database via JDBC storing match outcomes, move-by-move history (game_moves), and live rankings (Win = 3 pts, Draw = 1 pt, Loss = 0 pts).

## Prerequisites & Setup
1. Java JDK 21 (or compatible JDK 17+)
2. JavaFX SDK 21 extracted at C:\javafx-sdk-21.0.13.1
3. SQLite JDBC Driver (lib/sqlite-jdbc-3.47.1.0.jar)

## Compile & Run Commands (PowerShell)
javac --module-path "C:\javafx-sdk-21.0.13.1\lib" --add-modules javafx.controls -cp "lib\sqlite-jdbc-3.47.1.0.jar" -d out src\model\*.java src\engine\*.java src\ai\*.java src\db\*.java src\gui\*.java
java --module-path "C:\javafx-sdk-21.0.13.1\lib" --add-modules javafx.controls -cp "out;lib\sqlite-jdbc-3.47.1.0.jar" gui.App
