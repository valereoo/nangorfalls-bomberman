package nangorblast.model.bomb;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import nangorblast.model.block.Block;
import nangorblast.model.common.GameObject;
import nangorblast.model.common.Position;
import nangorblast.model.entity.Player;

public class Explosion extends GameObject {
    public static final double DEFAULT_DURATION_SECONDS = 0.5;

    private final int blastRange;
    private final Player owner;
    private final Bomb sourceBomb;
    private final List<Position> affectedTiles = new ArrayList<>();
    private final Set<Object> damagedEntitiesThisActivation = new HashSet<>();

    private double remainingDuration;
    private boolean expired;

    public Explosion(Position center, int blastRange, Player owner, Bomb sourceBomb) {
        super(center == null ? null : new Position(center.getX(), center.getY()));
        this.blastRange = Math.max(1, blastRange);
        this.owner = owner;
        this.sourceBomb = sourceBomb;
        this.remainingDuration = DEFAULT_DURATION_SECONDS;
        this.expired = false;
    }

    public int getBlastRange() {
        return blastRange;
    }

    public Player getOwner() {
        return owner;
    }

    public Bomb getSourceBomb() {
        return sourceBomb;
    }

    public double getRemainingDuration() {
        return remainingDuration;
    }

    public boolean isExpired() {
        return expired;
    }

    public List<Position> getAffectedTiles() {
        return Collections.unmodifiableList(affectedTiles);
    }

    public boolean markDamagedOnce(Object target) {
        if (target == null) {
            return false;
        }
        return damagedEntitiesThisActivation.add(target);
    }

    public void computeSpread(ExplosionGridQuery grid) {
        affectedTiles.clear();
        if (position == null || grid == null) {
            return;
        }

        if (grid.isInsideMap(position)) {
            affectedTiles.add(new Position(position.getX(), position.getY()));
        }

        int[] dx = {0, 0, -1, 1};
        int[] dy = {-1, 1, 0, 0};

        for (int dir = 0; dir < 4; dir++) {
            for (int step = 1; step <= blastRange; step++) {
                Position next = new Position(
                        position.getX() + dx[dir] * step,
                        position.getY() + dy[dir] * step);

                if (!grid.isInsideMap(next)) {
                    break;
                }

                if (grid.isClosedGate(next)) {
                    break;
                }

                Block blockAtTile = grid.getBlockAt(next);
                if (blockAtTile != null) {
                    if (sourceBomb != null && sourceBomb.canDestroy(blockAtTile)) {
                        grid.destroyBlock(next, blockAtTile);
                    }
                    // Ledakan berhenti pada block (tile block tidak menjadi area explosion)
                    break;
                }

                affectedTiles.add(next);
            }
        }
    }

    @Override
    public void update(double dt) {
        if (expired) {
            return;
        }
        remainingDuration -= dt;
        if (remainingDuration <= 0.0) {
            remainingDuration = 0.0;
            expired = true;
        }
    }

    public interface ExplosionGridQuery {
        boolean isInsideMap(Position pos);
        boolean isClosedGate(Position pos);
        Block getBlockAt(Position pos);
        void destroyBlock(Position pos, Block block);
    }
}