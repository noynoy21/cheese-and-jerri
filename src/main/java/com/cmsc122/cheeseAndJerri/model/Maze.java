package com.cmsc122.cheeseAndJerri.model;

/** A maze image together with the entrance cell and initial mouse direction. */
public enum Maze {
    Maze1("/images/mazes/maze1.png", 24, 8, 16, Direction.DOWN),
    Maze2("/images/mazes/maze2.png", 10, 110, 20, Direction.RIGHT),
    Maze3("/images/mazes/maze3.png", 10, 90, 20, Direction.RIGHT),
    Maze4("/images/mazes/maze4.png", 10, 70, 20, Direction.RIGHT);

    private final String imagePath;
    private final double startX;
    private final double startY;
    private final double cellSize;
    private final Direction startDirection;

    Maze(String imagePath, double startX, double startY, double cellSize, Direction startDirection) {
        this.imagePath = imagePath;
        this.startX = startX;
        this.startY = startY;
        this.cellSize = cellSize;
        this.startDirection = startDirection;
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
