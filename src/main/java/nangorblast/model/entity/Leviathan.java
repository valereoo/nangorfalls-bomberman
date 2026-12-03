package nangorblast.model.entity;

import java.util.ArrayList;
import java.util.List;
import nangorblast.model.attack.AnglerSmash;
import nangorblast.model.attack.AttackPattern;
import nangorblast.model.attack.BubbleAttack;
import nangorblast.model.attack.TailSplash;
import nangorblast.model.attack.Tsunami;
import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;

public class Leviathan extends BossEnemy {
    public static final int LEVIATHAN_MAX_HEALTH = 8;
    public static final int LEVIATHAN_SCORE_VALUE = 500;

    public Leviathan(Position spawnPosition, double speed) {
        super(
                spawnPosition == null ? null : new Position(spawnPosition.getX(), spawnPosition.getY()),
                Direction.LEFT,
                LEVIATHAN_MAX_HEALTH,
                speed,
                LEVIATHAN_SCORE_VALUE,
                createLeviathanPatterns());
    }

    private static List<AttackPattern> createLeviathanPatterns() {
        List<AttackPattern> list = new ArrayList<>();
        list.add(new TailSplash());
        list.add(new AnglerSmash());
        list.add(new BubbleAttack());
        list.add(new Tsunami());
        return list;
    }

    @Override
    public void update(double dt) {
        if (vulnerable) {
            vulnerabilityTimer -= dt;
            if (vulnerabilityTimer <= 0.0) {
                vulnerabilityTimer = 0.0;
                vulnerable = false;
            }
        }
    }
}