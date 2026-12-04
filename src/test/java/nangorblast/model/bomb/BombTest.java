package nangorblast.model.bomb;

import nangorblast.model.block.Block;
import nangorblast.model.block.DestructibleBlock;
import nangorblast.model.block.IndestructibleBlock;
import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BombTest {

    @Test
    void factoryCreatesNormalPumpedAndRemoteBombsWithSpecStats() {
        BombFactory factory = new BombFactory();

        Bomb normal = factory.createBomb(BombType.NORMAL, new Position(1, 1), null, 2);
        assertEquals(BombType.NORMAL, normal.getType());
        assertEquals(2, normal.getBlastRange());
        assertEquals(NormalBomb.DEFAULT_FUSE_SECONDS, normal.getFuseDuration());

        Bomb pumped = factory.createBomb(BombType.PUMPED, new Position(2, 2), null, 2);
        assertEquals(BombType.PUMPED, pumped.getType());
        assertEquals(4, pumped.getBlastRange());
        assertEquals(PumpedBomb.DEFAULT_FUSE_SECONDS, pumped.getFuseDuration());

        // Range PumpedBomb maksimal 7
        Bomb pumpedMax = factory.createBomb(BombType.PUMPED, new Position(2, 2), null, 6);
        assertEquals(7, pumpedMax.getBlastRange());

        RemoteBomb remote = (RemoteBomb) factory.createBomb(BombType.REMOTE, new Position(3, 3), null, 2);
        remote.update(10.0);
        assertFalse(remote.isExploded());
        remote.detonate();
        assertTrue(remote.isExploded());
    }

    @Test
    void bombKickMovesUntilBlockedAndStops() {
        NormalBomb bomb = new NormalBomb(new Position(2, 2), null, 2);
        bomb.kick(Direction.RIGHT);
        assertTrue(bomb.isMoving());
        assertEquals(Direction.RIGHT, bomb.getMoveDirection());

        // Boleh masuk x <= 4, mentok di x == 5
        bomb.updateMovement(1.0, pos -> pos.getX() <= 4);
        assertEquals(new Position(4, 2), bomb.getPosition());
        assertFalse(bomb.isMoving());
    }

    @Test
    void explosionSpreadStopsAtBlocksAndClosedGates() {
        NormalBomb bomb = new NormalBomb(new Position(2, 2), null, 3);
        Explosion exp = bomb.explode();
        DestructibleBlock destructible = new DestructibleBlock(new Position(4, 2));
        IndestructibleBlock wall = new IndestructibleBlock(new Position(2, 1));

        exp.computeSpread(new Explosion.ExplosionGridQuery() {
            @Override
            public boolean isInsideMap(Position pos) {
                return pos.getX() >= 0 && pos.getY() >= 0 && pos.getX() < 6 && pos.getY() < 6;
            }

            @Override
            public boolean isClosedGate(Position pos) {
                return pos.equals(new Position(1, 2));
            }

            @Override
            public Block getBlockAt(Position pos) {
                if (pos.equals(destructible.getPosition()) && destructible.isActive()) {
                    return destructible;
                }
                if (pos.equals(wall.getPosition())) {
                    return wall;
                }
                return null;
            }

            @Override
            public void destroyBlock(Position pos, Block block) {
                block.onHit(bomb);
            }
        });

        assertFalse(destructible.isActive());
        assertTrue(exp.getAffectedTiles().contains(new Position(2, 2)));
        assertTrue(exp.getAffectedTiles().contains(new Position(3, 2)));
        assertFalse(exp.getAffectedTiles().contains(new Position(1, 2)));
        assertFalse(exp.getAffectedTiles().contains(new Position(2, 1)));
    }
}
