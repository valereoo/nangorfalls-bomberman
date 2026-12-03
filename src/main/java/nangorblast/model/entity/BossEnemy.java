package nangorblast.model.entity;

import java.util.List;
import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;
import nangorblast.model.map.GameMap;

public abstract class BossEnemy extends Enemy {
    protected double attackCooldown;
    protected double attackTimer;

    protected BossEnemy(
            Position position,
            Direction direction,
            int health,
            double speed,
            int scoreValue,
            double attackCooldown
    ) {
        super(position, direction, health, speed, scoreValue);
        this.attackCooldown = Math.max(0.5, attackCooldown);
        this.attackTimer = 0.0;
    }

    public double getAttackCooldown() {
        return attackCooldown;
    }

    public double getAttackTimer() {
        return attackTimer;
    }

    protected boolean tickAttackCooldown(double dt) {
        attackTimer += Math.max(0.0, dt);
        if (attackTimer >= attackCooldown) {
            attackTimer = 0.0;
            return true;
        }
        return false;
    }

    protected abstract void performAttack(GameMap map, List<Player> players);
}