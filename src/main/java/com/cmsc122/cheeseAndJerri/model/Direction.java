package com.cmsc122.cheeseAndJerri.model;


    // private final int[] deltaRow = {-1, 0, 1, 0};
    // private final int[] deltaColumn = {0, 1, 0, -1};

/** Cardinal direction used by the mouse and maze starting state. */
public enum Direction {
    UP(0, -1, 0),
    RIGHT(1, 0, 1),
    DOWN(2, 1, 0),
    LEFT(3, 0, -1);

    private final int index;
    private final int deltaRow;
    private final int deltaColumn;

    private Direction(int index, int deltaRow, int deltaColumn) {
        this.index = index;
        this.deltaRow = deltaRow;
        this.deltaColumn = deltaColumn;
    }

    public int getIndex() {
        return this.index;
    }

    public int getDeltaRow() {
        return this.deltaRow;
    }

    public int getDeltaColumn() {
        return this.deltaColumn;
    }
}
