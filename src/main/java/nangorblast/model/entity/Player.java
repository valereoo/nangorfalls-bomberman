package nangorblast.model.entity;

import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;

public class Player extends Character {
    public static final int INITIAL_LIVES = 3;
    public static final int MAX_LIVES = 5;
    public static final int INITIAL_BOMB_CAPACITY = 1;
    public static final int MAX_BOMB_CAPACITY = 3;
    public static final int INITIAL_BLAST_RANGE = 1;
    public static final int MAX_BLAST_RANGE = 5;
    public static final double RESPAWN_INVULNERABILITY_SECONDS = 1.5;

    private final Position spawnPosition;
    private final double baseSpeed;
    private int bombCapacity;
    private int activeBombs;
    private int blastRange;
    private boolean invulnerable;
    private double invulnerableTimer;
    private boolean remoteUnlocked;

    public Player(Position spawnPosition, double baseSpeed) {
        super(copyPosition(spawnPosition), Direction.DOWN, INITIAL_LIVES, baseSpeed);
        this.spawnPosition = copyPosition(spawnPosition);
        this.baseSpeed = baseSpeed;
        this.bombCapacity = INITIAL_BOMB_CAPACITY;
        this.activeBombs = 0;
        this.blastRange = INITIAL_BLAST_RANGE;
        this.invulnerable = false;
        this.invulnerableTimer = 0.0;
        this.remoteUnlocked = false;
    }

    private static Position copyPosition(Position pos) {
        return pos == null ? null : new Position(pos.getX(), pos.getY());
    }

    public Position getSpawnPosition() {
        return copyPosition(spawnPosition);
    }

    public int getLives() {
        return health;
    }

    public int getBombCapacity() {
        return bombCapacity;
    }

    public int getActiveBombs() {
        return activeBombs;
    }

    public int getBlastRange() {
        return blastRange;
    }

    public boolean isInvulnerable() {
        return invulnerable;
    }

    public boolean isRemoteUnlocked() {
        return remoteUnlocked;
    }

    public void unlockRemote() {
        this.remoteUnlocked = true;
    }

    public boolean canPlaceBomb() {
        return alive && activeBombs < bombCapacity;
    }

    public void incrementActiveBombs() {
        if (activeBombs < bombCapacity) {
            activeBombs++;
        }
    }

    public void decrementActiveBombs() {
        if (activeBombs > 0) {
            activeBombs--;
        }
    }

    public void increaseBombCapacity() {
        if (bombCapacity < MAX_BOMB_CAPACITY) {
            bombCapacity++;
        }
    }

    public void increaseBlastRange() {
        if (blastRange < MAX_BLAST_RANGE) {
            blastRange++;
        }
    }

    public void increaseLife() {
        if (health < MAX_LIVES) {
            health++;
        }
    }

    public void recalculateSpeed(double speedUpBonusMultiplier, boolean onWaterTile) {
        double cappedSpeedUp = Math.min(2.0, Math.max(1.0, speedUpBonusMultiplier));
        double waterFactor = onWaterTile ? 0.5 : 1.0;
        this.speed = this.baseSpeed * cappedSpeedUp * waterFactor;
    }

    public void updateInvulnerability(double deltaSeconds) {
        if (invulnerable) {
            invulnerableTimer -= deltaSeconds;
            if (invulnerableTimer <= 0.0) {
                invulnerableTimer = 0.0;
                invulnerable = false;
            }
        }
    }

    @Override
    public void update(double dt) {
        updateInvulnerability(dt);
    }

    @Override
    public void takeDamage(int amount) {
        if (!alive || invulnerable || amount <= 0) {
            return;
        }
        health = Math.max(0, health - amount);
        if (health <= 0) {
            alive = false;
        }
    }

    public void respawnAt(Position targetPosition) {
        setPosition(copyPosition(targetPosition));
        this.direction = Direction.DOWN;
        this.alive = health > 0;
        if (this.alive) {
            this.invulnerable = true;
            this.invulnerableTimer = RESPAWN_INVULNERABILITY_SECONDS;
        }
    }
}