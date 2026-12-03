package nangorblast.model.map;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import nangorblast.exception.InvalidMapException;
import nangorblast.model.block.IndestructibleBlock;
import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;

public class MapValidator {

    public static final int REQUIRED_WIDTH = 14;
    public static final int REQUIRED_HEIGHT = 10;
    public static final int REQUIRED_ENEMIES = 5;

    public void validate(GameMap map) throws InvalidMapException {
        Objects.requireNonNull(map);
        checkSize(map);
        Position player = map.getPlayerSpawn()
                .orElseThrow(() -> new InvalidMapException("Map harus punya 1 spawn player (P)"));
        Position boss = map.getBossSpawn()
                .orElseThrow(() -> new InvalidMapException("Map harus punya 1 spawn boss (B)"));
        Position exit = map.getExitPosition()
                .orElseThrow(() -> new InvalidMapException("Map harus punya 1 exit (X)"));
        int enemies = map.getEnemySpawns().size();
        if (enemies != REQUIRED_ENEMIES) {
            throw new InvalidMapException(
                    "Map harus punya " + REQUIRED_ENEMIES + " spawn enemy (E), ditemukan " + enemies);
        }
        checkSpawnsDoNotOverlap(map, player, boss, exit);
        checkReachable(map, player, boss, "boss");
        checkReachable(map, player, exit, "exit");
    }

    private void checkSize(GameMap map) throws InvalidMapException {
        if (map.getWidth() != REQUIRED_WIDTH || map.getHeight() != REQUIRED_HEIGHT) {
            throw new InvalidMapException("Ukuran map harus " + REQUIRED_WIDTH + " x " + REQUIRED_HEIGHT
                    + ", ditemukan " + map.getWidth() + " x " + map.getHeight());
        }
    }

    private void checkSpawnsDoNotOverlap(GameMap map, Position player, Position boss, Position exit)
            throws InvalidMapException {
        Set<Position> seen = new HashSet<>();
        List<Position> all = new ArrayList<>(map.getEnemySpawns());
        all.add(player);
        all.add(boss);
        all.add(exit);
        map.getPlayer2Spawn().ifPresent(all::add);
        for (Position p : all) {
            if (!seen.add(p)) {
                throw new InvalidMapException("Dua spawn menempati tile yang sama: " + p.getX() + "," + p.getY());
            }
        }
    }

    private void checkReachable(GameMap map, Position from, Position target, String name)
            throws InvalidMapException {
        Set<Position> withoutGates = reachable(map, from, false);
        if (withoutGates.contains(target)) {
            return;
        }
        boolean switchReachable = false;
        for (Position p : withoutGates) {
            if (map.getTile(p) instanceof SwitchTile) {
                switchReachable = true;
                break;
            }
        }
        if (switchReachable && reachable(map, from, true).contains(target)) {
            return;
        }
        throw new InvalidMapException("Spawn player tidak bisa mencapai " + name);
    }

    private Set<Position> reachable(GameMap map, Position start, boolean gatesPassable) {
        Set<Position> visited = new HashSet<>();
        Deque<Position> queue = new ArrayDeque<>();
        visited.add(start);
        queue.add(start);
        while (!queue.isEmpty()) {
            Position current = queue.poll();
            for (Direction d : Direction.values()) {
                Position next = current.move(d);
                if (!visited.contains(next) && canPass(map, next, gatesPassable)) {
                    visited.add(next);
                    queue.add(next);
                }
            }
        }
        return visited;
    }

    private boolean canPass(GameMap map, Position p, boolean gatesPassable) {
        if (!map.isInside(p)) {
            return false;
        }
        if (map.blockAt(p).map(b -> b instanceof IndestructibleBlock).orElse(false)) {
            return false;
        }
        Tile tile = map.getTile(p);
        if (tile instanceof GateTile) {
            return gatesPassable;
        }
        return tile.isWalkable();
    }
}
