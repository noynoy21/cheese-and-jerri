package com.cmsc122.cheeseAndJerri.model;

import java.util.Objects;

/** Mutable gameplay state for the mouse in a selected maze. */
public final class Mouse {
    private final Maze maze;
    private int row;
    private int column;
    private Maze.Direction direction;
    private boolean hasCheese;

    public Mouse(Maze maze) {
        this.maze = Objects.requireNonNull(maze, "maze");
        resetToStart();
    }

    /** Restores the mouse's entrance cell, initial facing, and uncollected-cheese state. */
    public void resetToStart() {
        column = (int) Math.floor(maze.getStartX() / maze.getCellSize());
        row = (int) Math.floor(maze.getStartY() / maze.getCellSize());
        direction = maze.getStartDirection();
        hasCheese = false;
    }

    public Maze getMaze() {
        return maze;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public Maze.Direction getDirection() {
        return direction;
    }

    public boolean hasCheese() {
        return hasCheese;
    }

    /** Updates the stored cell after a command has validated its movement. */
    public void setPosition(int row, int column) {
        if (row < 0 || row >= maze.getRowCount()
                || column < 0 || column >= maze.getColumnCount()) {
            throw new IllegalArgumentException("Mouse position is outside the maze.");
        }
        this.row = row;
        this.column = column;
    }

    /** Updates the mouse's facing direction after a turn command. */
    public void setDirection(Maze.Direction direction) {
        this.direction = Objects.requireNonNull(direction, "direction");
    }

    /** Updates whether the mouse has collected the cheese. */
    public void setHasCheese(boolean hasCheese) {
        this.hasCheese = hasCheese;
    }

    /** Returns the mouse's center X coordinate in the maze image's source pixels. */
    public double getX() {
        return (column + 0.5) * maze.getCellSize();
    }

    /** Returns the mouse's center Y coordinate in the maze image's source pixels. */
    public double getY() {
        return (row + 0.5) * maze.getCellSize();
    }
}
