package nangorblast.model.map;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import nangorblast.editor.MapSerializer;
import nangorblast.editor.TileSymbol;
import nangorblast.exception.InvalidMapException;
import nangorblast.model.block.DestructibleBlock;
import nangorblast.model.block.IndestructibleBlock;
import nangorblast.model.common.Position;
import nangorblast.model.powerup.PowerUp;
import nangorblast.model.powerup.PowerUpFactory;

public class MapLoader {

    private final MapSerializer serializer = new MapSerializer();
    private final MapValidator validator = new MapValidator();
    private final PowerUpFactory powerUpFactory;

    public MapLoader() {
        this(new PowerUpFactory());
    }

    public MapLoader(PowerUpFactory powerUpFactory) {
        this.powerUpFactory = Objects.requireNonNull(powerUpFactory);
    }

    public GameMap load(String path) throws InvalidMapException {
        Objects.requireNonNull(path);
        String text;
        try {
            text = Files.readString(Path.of(path));
        } catch (IOException e) {
            throw new InvalidMapException("Gagal membaca file map: " + path, e);
        }
        GameMap map = fromText(text);
        validator.validate(map);
        return map;
    }

    public GameMap fromText(String text) throws InvalidMapException {
        Objects.requireNonNull(text);
        return fromGrid(serializer.fromText(text.replace("\r\n", "\n")));
    }

    public GameMap fromGrid(char[][] grid) throws InvalidMapException {
        Objects.requireNonNull(grid);
        int height = grid.length;
        int width = height == 0 ? 0 : grid[0].length;
        if (width == 0 || height == 0) {
            throw new InvalidMapException("Grid map kosong");
        }
        GameMap map = new GameMap(width, height);
        List<DestructibleBlock> destructibles = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            if (grid[y].length != width) {
                throw new InvalidMapException("Baris " + (y + 1) + " panjangnya berbeda");
            }
            for (int x = 0; x < width; x++) {
                place(map, new Position(x, y), TileSymbol.fromChar(grid[y][x]), destructibles);
            }
        }
        assignGuaranteedRemote(destructibles);
        return map;
    }

    private void place(GameMap map, Position p, TileSymbol symbol, List<DestructibleBlock> destructibles)
            throws InvalidMapException {
        switch (symbol) {
            case INDESTRUCTIBLE -> map.addBlock(new IndestructibleBlock(p));
            case DESTRUCTIBLE -> {
                DestructibleBlock block = new DestructibleBlock(p);
                map.addBlock(block);
                destructibles.add(block);
            }
            case FLOOR -> {
            }
            case PLAYER_SPAWN -> {
                requireFree(map.getPlayerSpawn().isPresent(), symbol, p);
                map.setPlayerSpawn(p);
            }
            case PLAYER2_SPAWN -> {
                requireFree(map.getPlayer2Spawn().isPresent(), symbol, p);
                map.setPlayer2Spawn(p);
            }
            case ENEMY_SPAWN -> map.addEnemySpawn(p);
            case BOSS_SPAWN -> {
                requireFree(map.getBossSpawn().isPresent(), symbol, p);
                map.setBossSpawn(p);
            }
            case EXIT -> {
                requireFree(map.getExitPosition().isPresent(), symbol, p);
                map.setTile(p, new ExitTile());
                map.setExitPosition(p);
            }
            case WATER -> map.setTile(p, new WaterTile());
            case SWITCH -> map.setTile(p, new SwitchTile(map::toggleGates));
            case GATE_CLOSED -> map.setTile(p, new GateTile());
            case GATE_OPEN -> {
                GateTile gate = new GateTile();
                gate.open();
                map.setTile(p, gate);
            }
        }
    }

    private void requireFree(boolean alreadySet, TileSymbol symbol, Position p) throws InvalidMapException {
        if (alreadySet) {
            throw new InvalidMapException("Simbol '" + symbol.toChar() + "' hanya boleh satu, ditemukan lagi di "
                    + p.getX() + "," + p.getY());
        }
    }

    private void assignGuaranteedRemote(List<DestructibleBlock> destructibles) {
        List<Position> positions = new ArrayList<>();
        for (DestructibleBlock block : destructibles) {
            positions.add(block.getPosition());
        }
        for (PowerUp powerUp : powerUpFactory.assignGuaranteedRemoteDetonator(positions)) {
            for (DestructibleBlock block : destructibles) {
                if (block.getPosition().equals(powerUp.getPosition())) {
                    block.setHiddenPowerUp(powerUp);
                }
            }
        }
    }
}
