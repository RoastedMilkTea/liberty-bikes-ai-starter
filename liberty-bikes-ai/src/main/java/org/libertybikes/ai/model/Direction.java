package org.libertybikes.ai.model;

import java.util.Arrays;
import java.util.List;

/**
 * Represents the four cardinal directions for player movement.
 * Each direction has associated delta values for x and y coordinates.
 */
public enum Direction {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    private final int dx;
    private final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    /**
     * @return the change in x coordinate when moving in this direction
     */
    public int getDx() {
        return dx;
    }

    /**
     * @return the change in y coordinate when moving in this direction
     */
    public int getDy() {
        return dy;
    }

    /**
     * Returns the opposite direction.
     * UP ↔ DOWN, LEFT ↔ RIGHT
     * 
     * @return the opposite direction
     */
    public Direction opposite() {
        switch (this) {
            case UP:
                return DOWN;
            case DOWN:
                return UP;
            case LEFT:
                return RIGHT;
            case RIGHT:
                return LEFT;
            default:
                throw new IllegalStateException("Unknown direction: " + this);
        }
    }

    /**
     * Returns the two perpendicular directions.
     * For UP/DOWN: returns [LEFT, RIGHT]
     * For LEFT/RIGHT: returns [UP, DOWN]
     * 
     * @return list of perpendicular directions
     */
    public List<Direction> perpendicular() {
        switch (this) {
            case UP:
            case DOWN:
                return Arrays.asList(LEFT, RIGHT);
            case LEFT:
            case RIGHT:
                return Arrays.asList(UP, DOWN);
            default:
                throw new IllegalStateException("Unknown direction: " + this);
        }
    }

    /**
     * Checks if this direction is the opposite of another direction.
     * 
     * @param other the direction to compare with
     * @return true if directions are opposite
     */
    public boolean isOpposite(Direction other) {
        return this.opposite() == other;
    }

    /**
     * Checks if this direction is perpendicular to another direction.
     * 
     * @param other the direction to compare with
     * @return true if directions are perpendicular
     */
    public boolean isPerpendicular(Direction other) {
        return this.perpendicular().contains(other);
    }
}

// Made with Bob
