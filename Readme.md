# Nangor Blast — IF2010 Pemrograman Berorientasi Objek 2026

**Nangor Blast** adalah permainan real-time berbasis Java Swing (MVC) yang terinspirasi dari *Bomberman*, dikembangkan untuk Tugas Besar **IF2010 Pemrograman Berorientasi Objek 2026** (**Kelompok C — Map Type B: Blue Resort & Boss Leviathan**).

---

## 1. Anggota Kelompok & Pembagian Tugas (Kelompok C)

| No | Nama Anggota | NIM | Peran & Paket Utama |
| :-: | :--- | :-: | :--- |
| 1 | **Muhammad Faiz Fadhillah** | 18225020 | Fondasi, Block & Map Maker Backend: `model.common`, `model.block`, `editor` (`MapEditor`, `TileSymbol`, `MapSerializer`), bab Design Pattern & penggabungan Log Activity. |
| 2 | **Raymond Abram Bassel Pinem** | 18225104 | Entity, AI Musuh, Boss Leviathan & Power-Up: `model.entity`, `model.attack`, `model.powerup`, `view.GameView`, `editor` (`MapEditorController`, `MapEditorView`), koordinator asistensi & bab cerita pengembangan. |
| 3 | **Muhammad Marvel Sidharta** | 18225032 | Bomb, Map Blue Resort & Menu Views: `model.bomb`, `model.map`, `exception.InvalidMapException`, `view` (`MainMenuView`, `HowToPlayView`, `PauseView`, `GameOverView`), Bomb Kick (B02), `Readme.md` & bab user manual. |
| 4 | **Valereo Jibril Al Buchori** | 18223030 | Core Engine, Concurrency, Controller, GUI & Co-op: `engine`, `controller`, `view` (`GamePanel`, `HudPanel`, `SpriteRegistry`), `exception.InvalidInputException`, `Main`, Local Co-op (B04), Buklet A5 & GitHub Release. |

---

## 2. Kebutuhan Sistem (Prerequisites)
* **Java Development Kit (JDK) 17** atau lebih baru (disarankan JDK 17 / JDK 21).
* **Apache Maven 3.8+** (`mvn`).
* **Make** (opsional, sebagai pembungkus perintah Maven).

---

## 3. Cara Kompilasi, Pengujian, dan Menjalankan Program

### Menggunakan Makefile
```bash
make compile   # Mengompilasi source code dan test (mvn test-compile)
make test      # Menjalankan unit test JUnit 5 (mvn test)
make build     # Membangun JAR aplikasi (mvn package -DskipTests)
make run       # Menjalankan permainan (mvn compile exec:java)
make clean     # Membersihkan folder target/ (mvn clean)
```

### Langsung Menggunakan Maven
```bash
mvn test-compile
mvn test
mvn package -DskipTests
mvn compile exec:java
```

---

## 4. Struktur Direktori

```text
.
├── config/
│   ├── map_blue_resort.txt    # Peta bawaan Map Type B: Blue Resort (14 x 10)
│   └── custom/                # Penyimpanan map kustom hasil Map Maker (B03)
├── doc/                       # Class Diagram & dokumen pembagian tugas
├── src/
│   ├── main/java/nangorblast/
│   │   ├── Main.java          # Entry point aplikasi
│   │   ├── controller/        # InputHandler, GameController, MenuController
│   │   ├── editor/            # Map Maker (B03)
│   │   ├── engine/            # Game, GameEngine, 5 GameLoop, Registry<T>, CollisionManager, ScoreManager
│   │   ├── exception/         # InvalidMapException, InvalidInputException
│   │   ├── model/
│   │   │   ├── attack/        # 4 pola serangan Boss Leviathan & Projectile
│   │   │   ├── block/         # Block, IndestructibleBlock, DestructibleBlock
│   │   │   ├── bomb/          # NormalBomb, PumpedBomb, RemoteBomb, BombFactory, Explosion
│   │   │   ├── common/        # Position, Direction, GameObject
│   │   │   ├── entity/        # Character, Player, Enemy, PatrolEnemy, ChaseEnemy, BossEnemy, Leviathan
│   │   │   ├── map/           # GameMap, Tile, WaterTile, SwitchTile, GateTile, ExitTile, MapLoader, MapValidator
│   │   │   └── powerup/       # PowerUpType, PowerUp, PowerUpFactory
│   │   └── view/              # GameView, GamePanel, HudPanel, SpriteRegistry, Menu Views
│   ├── main/resources/        # Konfigurasi logging SLF4J (simplelogger.properties)
│   └── test/java/nangorblast/ # Unit & integration tests (JUnit 5)
├── pom.xml
└── Makefile
```

---

## 5. Format Map Blue Resort (`config/map_blue_resort.txt`)
Baris pertama adalah header ukuran `14 10`, diikuti 10 baris simbol yang dipisah spasi:
* `#` Indestructible Block | `D` Destructible Block | `.` Floor Tile
* `P` Spawn Player 1 | `E` Spawn Normal Enemy (5) | `B` Spawn Boss Leviathan | `X` Exit Tile
* `W` Water Tile (-50% speed) | `S` Switch Tile | `G` Gate CLOSED | `g` Gate OPEN

---

## 6. Status Fitur

| Kode | Fitur / Bonus | Pemilik Utama | Status |
| :---: | :--- | :--- | :---: |
| **F00** | Inisialisasi, Validasi Map BFS & Restart | Valereo, Marvel | Belum Dimulai |
| **F01** | Player Mechanics | Raymond, Valereo | Belum Dimulai |
| **F02** | Bomb Mechanics (Normal, Pumped, Remote) | Marvel, Raymond | Belum Dimulai |
| **F03** | Explosion & Rantai Ledakan Terbatas | Marvel, Valereo, Faiz | Belum Dimulai |
| **F04** | Block (`IndestructibleBlock`, `DestructibleBlock`) | Faiz | Belum Dimulai |
| **F05** | Enemy (Patrol/Chase BFS) & Boss Leviathan | Raymond | Belum Dimulai |
| **F06** | Power-Up System | Raymond, Faiz | Belum Dimulai |
| **F07** | Map Type B: Blue Resort (Water, Switch, Gate, Exit) | Marvel | Belum Dimulai |
| **F08** | Score System & Bonus Kemenangan | Valereo | Belum Dimulai |
| **F09** | Game Flow & 5 Parallel Concurrency Loops | Valereo, Marvel | Belum Dimulai |
| **B01** | Bonus: GUI Java Swing MVC | Valereo, Marvel, Raymond | Belum Dimulai |
| **B02** | Bonus: Bomb Kick | Marvel, Raymond | Belum Dimulai |
| **B03** | Bonus: Map Maker | Faiz, Raymond | Belum Dimulai |
| **B04** | Bonus: Local Multiplayer Co-op 2 Pemain | Valereo, Marvel | Belum Dimulai |
| **B05** | Bonus: Design Patterns (Strategy, Factory, State) | Seluruh Anggota | Belum Dimulai |
