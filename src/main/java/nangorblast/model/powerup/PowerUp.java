package nangorblast.model.powerup;

import java.lang.reflect.Method;
import nangorblast.model.common.GameObject;
import nangorblast.model.common.Position;

public class PowerUp extends GameObject {
    public static final int MAX_BOMB_CAPACITY = 3;
    public static final int MAX_BLAST_RANGE = 5;
    public static final double MAX_SPEED_MULTIPLIER = 2.0;

    private final PowerUpType type;
    private boolean collected = false;

    public PowerUp(Position position, PowerUpType type) {
        super(position);
        this.type = type;
    }

    public PowerUpType getType() {
        return type;
    }

    public boolean isCollected() {
        return collected;
    }

    public void setCollected(boolean collected) {
        this.collected = collected;
    }

    public boolean applyTo(Object player, double[] speedMultiplier, boolean remoteUnlocked) {
        if (player == null || type == null) {
            return false;
        }

        String typeName = type.name().toUpperCase();
        switch (typeName) {
            case "BOMB_UP", "BOMBUP" -> {
                int current = invokeInt(player, 1, "getBombCapacity");
                int next = Math.min(MAX_BOMB_CAPACITY, current + 1);
                invokeVoidInt(player, next, "setBombCapacity", "setMaxBombs");
            }
            case "FIRE_UP", "FIREUP", "BLAST_UP" -> {
                int current = invokeInt(player, 1, "getBlastRange");
                int next = Math.min(MAX_BLAST_RANGE, current + 1);
                invokeVoidInt(player, next, "setBlastRange");
            }
            case "SPEED_UP", "SPEEDUP" -> {
                double baseSpeed = invokeDouble(player, 4.0, "getBaseSpeed");
                double currentMult = (speedMultiplier != null && speedMultiplier.length > 0)
                        ? speedMultiplier[0]
                        : 1.0;
                double nextMult = Math.min(MAX_SPEED_MULTIPLIER, currentMult + 0.25);
                if (speedMultiplier != null && speedMultiplier.length > 0) {
                    speedMultiplier[0] = nextMult;
                }
                invokeVoidDouble(player, baseSpeed * nextMult, "setSpeed");
            }
            case "REMOTE_DETONATOR", "REMOTE" -> {
                invokeVoidBoolean(player, true, "setRemoteUnlocked", "unlockRemote", "setHasRemoteDetonator");
            }
            case "HEART", "EXTRA_LIFE" -> {
                int lives = invokeInt(player, 3, "getLives");
                invokeVoidInt(player, lives + 1, "setLives");
            }
            default -> {
            }
        }

        this.collected = true;
        return true;
    }

    @Override
    public void update(double dt) {
        // Tidak ada logika update per-frame untuk item power-up statis
    }

    private static int invokeInt(Object target, int fallback, String... names) {
        for (String name : names) {
            try {
                Method m = target.getClass().getMethod(name);
                Object res = m.invoke(target);
                if (res instanceof Number n) {
                    return n.intValue();
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return fallback;
    }

    private static double invokeDouble(Object target, double fallback, String... names) {
        for (String name : names) {
            try {
                Method m = target.getClass().getMethod(name);
                Object res = m.invoke(target);
                if (res instanceof Number n) {
                    return n.doubleValue();
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return fallback;
    }

    private static void invokeVoidInt(Object target, int value, String... names) {
        for (String name : names) {
            try {
                Method m = target.getClass().getMethod(name, int.class);
                m.invoke(target, value);
                return;
            } catch (ReflectiveOperationException ignored) {
            }
        }
    }

    private static void invokeVoidDouble(Object target, double value, String... names) {
        for (String name : names) {
            try {
                Method m = target.getClass().getMethod(name, double.class);
                m.invoke(target, value);
                return;
            } catch (ReflectiveOperationException ignored) {
            }
        }
    }

    private static void invokeVoidBoolean(Object target, boolean value, String... names) {
        for (String name : names) {
            try {
                Method m = target.getClass().getMethod(name, boolean.class);
                m.invoke(target, value);
                return;
            } catch (ReflectiveOperationException ignored) {
            }
        }
        for (String name : names) {
            try {
                Method m = target.getClass().getMethod(name);
                m.invoke(target);
                return;
            } catch (ReflectiveOperationException ignored) {
            }
        }
    }
}