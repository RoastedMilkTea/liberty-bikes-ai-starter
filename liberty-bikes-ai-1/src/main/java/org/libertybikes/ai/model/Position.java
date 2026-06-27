package org.libertybikes.ai.model;

import java.util.Objects;

/**
 * Immutable representation of a position on the game board.
 * Uses (x, y) coordinates where:
 * - x is the column (0 to width-1)
 * - y is the row (0 to height-1)
 */
public final class Position {
    private final int x;
    private final int y;

    /**
     * Creates a new position.
     * 
     * @param x the column coordinate
     * @param y the row coordinate
     */
    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * @return the x coordinate (column)
     */
    public int getX() {
        return x;
    }

    /**
     * @return the y coordinate (row)
     */
    public int getY() {
        return y;
    }

    /**
     * Creates a new position by moving in the specified direction.
     * 
     * @param direction the direction to move
     * @return a new position after moving
     */
    public Position move(Direction direction) {
        return new Position(x + direction.getDx(), y + direction.getDy());
    }

    /**
     * Calculates the Manhattan distance to another position.
     * Manhattan distance = |x1 - x2| + |y1 - y2|
     * 
     * @param other the other position
     * @return the Manhattan distance
     */
    public int manhattanDistance(Position other) {
        return Math.abs(this.x - other.x) + Math.abs(this.y - other.y);
    }

    /**
     * Checks if this position is within the board boundaries.
     * 
     * @param width the board width
     * @param height the board height
     * @return true if position is valid (within bounds)
     */
    public boolean isValid(int width, int height) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    /**
     * Checks if this position is on the board edge.
     * 
     * @param width the board width
     * @param height the board height
     * @return true if position is on any edge
     */
    public boolean isOnEdge(int width, int height) {
        return x == 0 || x == width - 1 || y == 0 || y == height - 1;
    }

    /**
     * Calculates the distance to the center of the board.
     * 
     * @param width the board width
     * @param height the board height
     * @return Manhattan distance to center
     */
    public int distanceToCenter(int width, int height) {
        int centerX = width / 2;
        int centerY = height / 2;
        return Math.abs(x - centerX) + Math.abs(y - centerY);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Position position = (Position) o;
        return x == position.x && y == position.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public String toString() {
        return "(" + x + "," + y + ")";
    }
}

// Made with Bob
