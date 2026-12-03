package nangorblast.model.entity;

import nangorblast.model.common.Direction;
import nangorblast.model.common.Position;

public class Player extends Character {
    public static final int DEFAULT_LIVES = 3;
    public static final int DEFAULT_BOMB_CAPACITY = 1;
    public static final int MAX_BOMB_CAPACITY = 6;
    public static final int DEFAULT_BLAST_RANGE = 1;
    public static final int MAX_BLAST_RANGE = 7;
    public static final double DEFAULT_SPEED = 4.0;
    public static final double MAX_SPEED = 8.0;
    public static final double INVULNERABILITY_DURATION = 1.5;

    private int bombCapacity;
    private int activeBombs;
    private int blastRange;
    private boolean remoteUnlocked;
    private boolean bombKickUnlocked;
    private double invulnerableTimer;
    private int score;

    public Player(Position spawnPos) {
        super(spawnPos, Direction.DOWN, DEFAULT_LIVES, DEFAULT_SPEED);
        this.bombCapacity = DEFAULT_BOMB_CAPACITY;
        this.activeBombs = 0;
        this.blastRange = DEFAULT_BLAST_RANGE;
        this.remoteUnlocked = false;
        this.bombKickUnlocked = false;
        this.invulnerableTimer = 0.0;
        this.score = 0;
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

    public boolean canPlaceBomb() {
        return isAlive() && activeBombs < bombCapacity;
    }

    public void onBombPlaced() {
        activeBombs = Math.min(bombCapacity, activeBombs + 1);
    }

    public void onBombExploded() {
        activeBombs = Math.max(0, activeBombs - 1);
    }

    public int getBlastRange() {
        return blastRange;
    }

    public boolean isRemoteUnlocked() {
        return remoteUnlocked;
    }

    public boolean isBombKickUnlocked() {
        return bombKickUnlocked;
    }

    public boolean isInvulnerable() {
        return invulnerableTimer > 0.0;
    }

    public int getScore() {
        return score;
    }

    public void addScore(int points) {
        if (points > 0) {
            this.score += points;
        }
    }

    public void increaseBombCapacity() {
        this.bombCapacity = Math.min(MAX_BOMB_CAPACITY, this.bombCapacity + 1);
    }

    public void increaseBlastRange() {
        this.blastRange = Math.min(MAX_BLAST_RANGE, this.blastRange + 1);
    }

    public void increaseSpeed(double deltaSpeed) {
        if (deltaSpeed > 0) {
            this.speed = Math.min(MAX_SPEED, this.speed + deltaSpeed);
        }
    }

    public void unlockRemote() {
        this.remoteUnlocked = true;
    }

    public void unlockBombKick() {
        this.bombKickUnlocked = true;
    }

    @Override
    public void takeDamage(int amount) {
        if (!isAlive() || isInvulnerable() || amount <= 0) {
            return;
        }
        super.takeDamage(amount);
        if (isAlive()) {
            this.invulnerableTimer = INVULNERABILITY_DURATION;
        }
    }

    @Override
    public void update(double dt) {
        if (invulnerableTimer > 0.0) {
            invulnerableTimer = Math.max(0.0, invulnerableTimer - Math.max(0.0, dt));
        }
    }
}