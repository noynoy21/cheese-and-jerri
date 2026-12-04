package com.cmsc122.cheeseAndJerri.model;

import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

/** Mutable gameplay state for the mouse in a selected maze. */
public final class Mouse {
    private final Maze maze;
    private final int cheeseRow;
    private final int cheeseColumn;
    private int row;
    private int column;
    private Direction direction;
    private Direction cheesePickupDirection;
    private boolean hasCheese;
    private int currentCellMask;

    public Mouse(Maze maze) {
        this.maze = Objects.requireNonNull(maze, "maze");
        int startRow = (int) Math.floor(maze.getStartY() / maze.getCellSize());
        int startColumn = (int) Math.floor(maze.getStartX() / maze.getCellSize());
        int startIndex = startRow * maze.getColumnCount() + startColumn;
        int cellCount = maze.getRowCount() * maze.getColumnCount();

        int randomIndex = ThreadLocalRandom.current().nextInt(cellCount - 1);
        if (randomIndex >= startIndex) {
            randomIndex++;
        }
        this.cheeseRow = randomIndex / maze.getColumnCount();
        this.cheeseColumn = randomIndex % maze.getColumnCount();
        resetToStart();
    }

    /** Restores the mouse's entrance cell, initial facing, and uncollected-cheese state. */
    public void resetToStart() {
        column = (int) Math.floor(maze.getStartX() / maze.getCellSize());
        row = (int) Math.floor(maze.getStartY() / maze.getCellSize());
        direction = maze.getStartDirection();
        cheesePickupDirection = null;
        hasCheese = false;
    }

    /** Returns the mouse to the cheese cell and its pickup direction without changing ownership. */
    public void resetToCheeseCell() {
        row = cheeseRow;
        column = cheeseColumn;
        if (cheesePickupDirection != null) {
            direction = cheesePickupDirection;
        }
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

    public Direction getDirection() {
        return direction;
    }

    public boolean hasCheese() {
        return hasCheese;
    }

    /** Returns whether the mouse currently occupies the cell chosen for the cheese. */
    public boolean isOnCheeseCell() {
        return row == cheeseRow && column == cheeseColumn;
    }

    public int getCheeseRow() {
        return cheeseRow;
    }

    public int getCheeseColumn() {
        return cheeseColumn;
    }

    /** Collects the cheese only when the mouse is on its cell; false means the block is invalid. */
    public boolean pickUpCheese() {
        if (!isOnCheeseCell() || hasCheese) {
            return false;
        }
        hasCheese = true;
        cheesePickupDirection = direction;
        return true;
    }

    /** Returns the cheese's center X coordinate in the maze image's source pixels. */
    public double getCheeseX() {
        return (cheeseColumn + 0.5) * maze.getCellSize();
    }

    /** Returns the cheese's center Y coordinate in the maze image's source pixels. */
    public double getCheeseY() {
        return (cheeseRow + 0.5) * maze.getCellSize();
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
    public void setDirection(Direction direction) {
        this.direction = Objects.requireNonNull(direction, "direction");
    }

    /** Returns the mouse's center X coordinate in the maze image's source pixels. */
    public double getX() {
        return (column + 0.5) * maze.getCellSize();
    }

    /** Returns the mouse's center Y coordinate in the maze image's source pixels. */
    public double getY() {
        return (row + 0.5) * maze.getCellSize();
    }

    public boolean canMoveForward() {

        int nextRow = row + direction.getDeltaRow();
        int nextColumn = column + direction.getDeltaColumn();

        if (nextRow < 0 ||  nextColumn < 0 || 
            nextRow >= maze.getRowCount() || nextColumn >= maze.getColumnCount()) {
            // System.out.println("Check 1 fired");
            return false;
        }

        // checks if the mouse can pass through its current facing wall
        if ((maze.getWallMask(row, column) & direction.getWallBit()) != 0) {
            // System.out.println("Check 2 fired");
            return false;
        }
        // same as right before, but for the opposite-facing cell -- for safety
        if ((maze.getWallMask(nextRow, nextColumn) & direction.getOppWallBit()) != 0) {
            // System.out.println("Check 3 fired");
            return false;
        }

        return true;
    }
}
