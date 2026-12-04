package com.cmsc122.cheeseAndJerri.model;

/** Cardinal direction used by the mouse and maze starting state. */
public enum Direction {
    // Wall bits: up=1, right=2, down=4, left=8
    UP(-1, 0, WallBits.UP_WALL, WallBits.DOWN_WALL),
    RIGHT(0, 1, WallBits.RIGHT_WALL, WallBits.LEFT_WALL),
    DOWN(1, 0, WallBits.DOWN_WALL, WallBits.UP_WALL),
    LEFT(0, -1, WallBits.LEFT_WALL, WallBits.RIGHT_WALL);

    private final int deltaRow;
    private final int deltaColumn;
    private final int wallBit;
    private final int oppWallBit; // opposite wall bit in a given cell with direciton

    private Direction(int deltaRow, int deltaColumn, int wallBit, int oppWallBit) {
        this.deltaRow = deltaRow;
        this.deltaColumn = deltaColumn;
        this.wallBit = wallBit;
        this.oppWallBit = oppWallBit;
    }

    public int getDeltaRow() {
        return this.deltaRow;
    }

    public int getDeltaColumn() {
        return this.deltaColumn;
    }

    public int getWallBit() {
        return this.wallBit;
    }

    public int getOppWallBit() {
        return this.oppWallBit;
    }
}
