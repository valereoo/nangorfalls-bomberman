# Nangor Blast — IF2010 Pemrograman Berorientasi Objek 2026

**Nangor Blast** adalah permainan real-time berbasis Java Swing (MVC) yang terinspirasi dari *Bomberman*, dikembangkan untuk Tugas Besar **IF2010 Pemrograman Berorientasi Objek 2026** (**Kelompok C — Map Type B: Blue Resort & Boss Leviathan**).

---

## 1. Kebutuhan Sistem
* **Java Development Kit (JDK) 17** atau lebih baru (disarankan JDK 17 / JDK 21).
* **Apache Maven 3.8+** (`mvn`).
* **Make** (opsional, sebagai pembungkus perintah Maven).

---

## 2. Cara Kompilasi, Pengujian, dan Menjalankan Program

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

## 3. Pembagian Tugas Kelompok (4 Orang)
* **Valereo Jibril Al Buchori (18223030)**: Core Engine, Concurrency GameLoop, GUI Swing MVC, penggabungan Class Diagram, setup GitHub, dan komunikasi asisten.
* **Raymond Abram Bassel Pinem (18225104)**: -
* **Anggota 3 (NIM 3)**: -
* **Anggota 4 (NIM 4)**: -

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

| Kode | Fitur | Status |
| :---: | :--- | :---: |
| **F00** | Inisialisasi & Validasi Map | Belum Dimulai |
| **F01** | Player Mechanics & Atribut | Belum Dimulai |
| **F02** | Bomb Mechanics | Belum Dimulai |
| **F03** | Explosion Logic | Belum Dimulai |
| **F04** | Block & Obstacles | Belum Dimulai |
| **F05** | Enemy & Boss Behavior | Belum Dimulai |
| **F06** | Power-Up System | Belum Dimulai |
| **F07** | Map Type B (Blue Resort) | Belum Dimulai |
| **F08** | Score System | Belum Dimulai |
| **F09** | Game Flow & Menu Utama | Belum Dimulai |
| **B01** | Bonus: GUI Java Swing MVC | Belum Dimulai |
| **B02** | Bonus: Bomb Kick | Belum Dimulai |
| **B03** | Bonus: Map Maker | Belum Dimulai |
| **B04** | Bonus: Local Multiplayer Co-op 2 Pemain | Belum Dimulai |
| **B05** | Bonus: Design Patterns (Strategy, Factory, State) | Belum Dimulai |
