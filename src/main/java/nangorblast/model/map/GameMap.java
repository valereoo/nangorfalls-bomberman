package nangorblast.model.map;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import nangorblast.model.block.Block;
import nangorblast.model.common.Position;

public class GameMap {

    private final int width;
    private final int height;
    private final Tile[][] tiles;
    private final Map<Position, Block> blocks = new ConcurrentHashMap<>();
    private final GateController gateController = new GateController();
    private final List<Position> enemySpawns = new ArrayList<>();
    private volatile Predicate<Position> occupancy = p -> false;
    private Position playerSpawn;
    private Position player2Spawn;
    private Position bossSpawn;
    private Position exitPosition;

    public GameMap(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Ukuran map harus positif");
        }
        this.width = width;
        this.height = height;
        this.tiles = new Tile[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                tiles[y][x] = new FloorTile();
            }
        }
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public boolean isInside(Position p) {
        return p.isInside(width, height);
    }

    public Tile getTile(Position p) {
        requireInside(p);
        return tiles[p.getY()][p.getX()];
    }

    public void setTile(Position p, Tile tile) {
        requireInside(p);
        Objects.requireNonNull(tile);
        tiles[p.getY()][p.getX()] = tile;
        if (tile instanceof GateTile gate) {
            gateController.register(p, gate);
        }
    }

    public void addBlock(Block block) {
        Objects.requireNonNull(block);
        requireInside(block.getPosition());
        blocks.put(block.getPosition(), block);
    }

    public Optional<Block> blockAt(Position p) {
        Block block = blocks.get(p);
        if (block != null && block.isActive()) {
            return Optional.of(block);
        }
        return Optional.empty();
    }

    public List<Block> getBlocks() {
        return new ArrayList<>(blocks.values());
    }

    public boolean isWalkable(Position p) {
        if (!isInside(p)) {
            return false;
        }
        return getTile(p).isWalkable() && blockAt(p).isEmpty();
    }

    public GateController getGateController() {
        return gateController;
    }

    public void setOccupancy(Predicate<Position> occupancy) {
        this.occupancy = Objects.requireNonNull(occupancy);
    }

    public void update(double dt) {
        gateController.update(occupancy);
    }

    public void toggleGates() {
        gateController.toggle(occupancy);
    }

    public Optional<Position> getPlayerSpawn() {
        return Optional.ofNullable(playerSpawn);
    }

    public void setPlayerSpawn(Position p) {
        requireInside(p);
        this.playerSpawn = p;
    }

    public Optional<Position> getPlayer2Spawn() {
        return Optional.ofNullable(player2Spawn);
    }

    public void setPlayer2Spawn(Position p) {
        requireInside(p);
        this.player2Spawn = p;
    }

    public Optional<Position> getBossSpawn() {
        return Optional.ofNullable(bossSpawn);
    }

    public void setBossSpawn(Position p) {
        requireInside(p);
        this.bossSpawn = p;
    }

    public List<Position> getEnemySpawns() {
        return Collections.unmodifiableList(enemySpawns);
    }

    public void addEnemySpawn(Position p) {
        requireInside(p);
        enemySpawns.add(p);
    }

    public Optional<Position> getExitPosition() {
        return Optional.ofNullable(exitPosition);
    }

    public void setExitPosition(Position p) {
        requireInside(p);
        this.exitPosition = p;
    }

    private void requireInside(Position p) {
        Objects.requireNonNull(p);
        if (!isInside(p)) {
            throw new IllegalArgumentException("Posisi di luar map: " + p);
        }
    }
}
