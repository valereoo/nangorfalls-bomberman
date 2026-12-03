package nangorblast.model.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import nangorblast.model.attack.AttackPattern;
import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;

public abstract class BossEnemy extends Character {
    public enum BossState {
        IDLE_OR_COOLDOWN,
        WARNING,
        ATTACKING
    }

    public static final double WARNING_DURATION_SECONDS = 1.0;
    public static final double COOLDOWN_DURATION_SECONDS = 5.0;
    public static final double VULNERABILITY_WINDOW_SECONDS = 4.0;

    protected final int maxHealth;
    protected final int scoreValue;
    protected final List<AttackPattern> attackPatterns;
    protected final Random random = new Random();

    protected int currentPhase;
    protected AttackPattern currentAttack;
    protected AttackPattern lastAttack;
    protected BossState bossState;
    protected double stateTimer;
    protected double vulnerabilityTimer;
    protected boolean vulnerable;

    protected BossEnemy(
            Position position,
            Direction direction,
            int maxHealth,
            double speed,
            int scoreValue,
            List<AttackPattern> patterns) {
        super(position, direction, maxHealth, speed);
        this.maxHealth = maxHealth;
        this.scoreValue = scoreValue;
        this.attackPatterns = patterns == null ? new ArrayList<>() : new ArrayList<>(patterns);
        this.currentPhase = 1;
        this.bossState = BossState.IDLE_OR_COOLDOWN;
        this.stateTimer = 0.0;
        this.vulnerabilityTimer = 0.0;
        this.vulnerable = false;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getCurrentPhase() {
        return currentPhase;
    }

    public int getScoreValue() {
        return scoreValue;
    }

    public AttackPattern getAttackPattern() {
        return currentAttack;
    }

    public double getAttackCooldown() {
        return bossState == BossState.IDLE_OR_COOLDOWN ? Math.max(0.0, stateTimer) : 0.0;
    }

    public boolean isVulnerable() {
        return vulnerable;
    }

    public BossState getBossState() {
        return bossState;
    }

    public List<AttackPattern> getAttackPatterns() {
        return Collections.unmodifiableList(attackPatterns);
    }

    protected void refreshPhase() {
        if (health <= maxHealth / 2) {
            currentPhase = 2;
        } else {
            currentPhase = 1;
        }
    }

    @Override
    public void takeDamage(int amount) {
        if (!alive || !vulnerable || amount <= 0) {
            return;
        }
        health = Math.max(0, health - amount);
        refreshPhase();
        if (health <= 0) {
            alive = false;
            vulnerable = false;
        }
    }

    public void updateBoss(double dt, Position playerPos, AttackPattern.AttackGridQuery grid) {
        if (!alive || grid == null) {
            return;
        }

        refreshPhase();

        if (vulnerable) {
            vulnerabilityTimer -= dt;
            if (vulnerabilityTimer <= 0.0) {
                vulnerabilityTimer = 0.0;
                vulnerable = false;
            }
        }

        switch (bossState) {
            case IDLE_OR_COOLDOWN -> {
                if (stateTimer > 0.0) {
                    stateTimer -= dt;
                    if (stateTimer > 0.0) {
                        break;
                    }
                    stateTimer = 0.0;
                }
                startNextAttack(playerPos, grid);
            }
            case WARNING -> {
                stateTimer -= dt;
                if (stateTimer <= 0.0 && currentAttack != null) {
                    this.bossState = BossState.ATTACKING;
                    this.stateTimer = currentAttack.getActiveDurationSeconds(currentPhase);
                }
            }
            case ATTACKING -> {
                if (currentAttack != null) {
                    currentAttack.updateAttack(dt, currentPhase, position, direction, grid);
                    stateTimer -= dt;
                    if (stateTimer <= 0.0 || currentAttack.isFinished()) {
                        finishCurrentAttack();
                    }
                } else {
                    finishCurrentAttack();
                }
            }
        }
    }

    protected void startNextAttack(Position playerPos, AttackPattern.AttackGridQuery grid) {
        List<AttackPattern> usable = new ArrayList<>();
        for (AttackPattern pattern : attackPatterns) {
            if (pattern.canUse(position, direction, playerPos, grid)) {
                usable.add(pattern);
            }
        }
        if (usable.isEmpty()) {
            return;
        }

        List<AttackPattern> filtered = new ArrayList<>(usable);
        if (lastAttack != null && usable.size() > 1) {
            filtered.removeIf(p -> p == lastAttack);
        }

        AttackPattern chosen = filtered.get(random.nextInt(filtered.size()));
        this.currentAttack = chosen;
        this.lastAttack = chosen;
        this.vulnerable = false;
        this.vulnerabilityTimer = 0.0;
        this.bossState = BossState.WARNING;
        this.stateTimer = WARNING_DURATION_SECONDS;

        updateFacingToward(playerPos);
        chosen.lockTarget(position, direction, playerPos, grid);
    }

    protected void finishCurrentAttack() {
        if (currentAttack != null && currentAttack.triggersVulnerabilityOnFinish()) {
            this.vulnerable = true;
            this.vulnerabilityTimer = VULNERABILITY_WINDOW_SECONDS;
        }
        this.currentAttack = null;
        this.bossState = BossState.IDLE_OR_COOLDOWN;
        this.stateTimer = COOLDOWN_DURATION_SECONDS;
    }

    protected void updateFacingToward(Position target) {
        if (target == null || position == null) {
            return;
        }
        int dx = target.getX() - position.getX();
        int dy = target.getY() - position.getY();
        if (dx == 0 && dy == 0) {
            return;
        }
        if (Math.abs(dx) >= Math.abs(dy)) {
            this.direction = dx > 0 ? Direction.RIGHT : Direction.LEFT;
        } else {
            this.direction = dy > 0 ? Direction.DOWN : Direction.UP;
        }
    }

    public List<Position> getCurrentWarningOrAttackTiles(AttackPattern.AttackGridQuery grid) {
        if (currentAttack == null) {
            return Collections.emptyList();
        }
        return currentAttack.getAffectedTiles(position, direction, currentPhase, grid);
    }
}