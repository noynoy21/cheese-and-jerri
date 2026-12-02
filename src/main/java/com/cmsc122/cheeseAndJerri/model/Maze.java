package com.cmsc122.cheeseAndJerri.model;

/** A maze image together with the entrance cell and initial mouse direction. */
public enum Maze {
    Maze1("/images/mazes/maze1.png", 24, 8, 16, Direction.DOWN, new int[][] {
            {11, 10, 13, 3},
            {12,  0,  1, 6},
            {13,  2, 12, 3},
            {13,  6,  9, 6}
    }),
    Maze2("/images/mazes/maze2.png", 10, 110, 20, Direction.RIGHT, new int[][] {
            { 9, 5, 5, 5, 5, 5, 5,  3},
            {12, 5, 5, 5, 1, 5, 3, 14},
            {13, 5, 5, 5, 4, 7,12,  3},
            { 9, 5, 5, 5, 5, 5, 5,  4},
            {12, 5, 5, 5, 5, 5, 5,  3},
            { 3, 9, 5, 5, 5, 5, 5,  6},
            {12, 4, 5, 5, 5, 5, 5,  3},
            {13, 5, 5, 5, 5, 5, 5,  6}
    }),
    Maze3("/images/mazes/maze3.png", 10, 90, 20, Direction.RIGHT, new int[][] {
            { 9,  3,  9,  1,  7,  9,  3, 11},
            {10,  8,  6,  8,  3, 10, 10,  8},
            {10, 10, 11, 10, 10, 10, 10, 10},
            {10, 10, 10, 10, 10, 10, 10, 10},
            { 6, 10, 10, 10, 10, 10, 10, 10},
            {11, 10, 10, 10, 10, 10, 10, 10},
            {10, 10, 10, 10, 10, 10, 10, 10},
            {12,  6, 12,  6, 12,  6, 12,  6}
    }),
    Maze4("/images/mazes/maze4.png", 10, 70, 20, Direction.RIGHT, new int[][] {
            { 9,  5,  5,  5,  5,  5,  5,  3},
            {10, 13,  5,  1,  5,  5,  3, 10},
            {12,  3, 11, 12,  1,  3, 10, 10},
            { 3, 10, 10, 11, 10, 10, 10,  8},
            {10, 10, 10, 12,  6, 10, 10, 10},
            {10, 10, 12,  5,  5,  6, 10, 10},
            {10, 12,  5,  5,  5,  5,  6, 10},
            {12,  5,  5,  5,  5,  5,  5,  6}
    });

    // Bit flags for the wall mask stored in each maze cell.
    public static final int NORTH_WALL = 1;
    public static final int EAST_WALL = 2;
    public static final int SOUTH_WALL = 4;
    public static final int WEST_WALL = 8;

    private final String imagePath;
    private final double startX;
    private final double startY;
    private final double cellSize;
    private final Direction startDirection;
    private final int[][] wallMasks;

    Maze(String imagePath, double startX, double startY, double cellSize,
         Direction startDirection, int[][] wallMasks) {
        this.imagePath = imagePath;
        this.startX = startX;
        this.startY = startY;
        this.cellSize = cellSize;
        this.startDirection = startDirection;
        this.wallMasks = wallMasks;
    }

    public String getImagePath() {
        return imagePath;
    }

    /** Returns the mouse's starting X coordinate in source-image pixels. */
    public double getStartX() {
        return startX;
    }

    /** Returns the mouse's starting Y coordinate in source-image pixels. */
    public double getStartY() {
        return startY;
    }

    /** Returns one maze tile's side length in source-image pixels. */
    public double getCellSize() {
        return cellSize;
    }

    public Direction getStartDirection() {
        return startDirection;
    }

    /** Returns the wall bit mask for a cell, indexed by row then column. */
    public int getWallMask(int row, int column) {
        return wallMasks[row][column];
    }

    public int getRowCount() {
        return wallMasks.length;
    }

    public int getColumnCount() {
        return wallMasks[0].length;
    }

    /** Sprite direction and the opaque mouse bounds within the sprite canvas. */
    public enum Direction {
        UP("/images/sprites/black-mouse/up_black_mouse.png", 100, 17, 70, 234),
        RIGHT("/images/sprites/black-mouse/right_black_mouse.png", 19, 100, 234, 70),
        DOWN("/images/sprites/black-mouse/down_black_mouse.png", 100, 19, 70, 234),
        LEFT("/images/sprites/black-mouse/left_black_mouse.png", 17, 100, 234, 70);

        private final String spritePath;
        private final double cropX;
        private final double cropY;
        private final double cropWidth;
        private final double cropHeight;

        Direction(String spritePath, double cropX, double cropY, double cropWidth, double cropHeight) {
            this.spritePath = spritePath;
            this.cropX = cropX;
            this.cropY = cropY;
            this.cropWidth = cropWidth;
            this.cropHeight = cropHeight;
        }

        public String getSpritePath() {
            return spritePath;
        }

        public double getCropX() {
            return cropX;
        }

        public double getCropY() {
            return cropY;
        }

        public double getCropWidth() {
            return cropWidth;
        }

        public double getCropHeight() {
            return cropHeight;
        }
    }
}
