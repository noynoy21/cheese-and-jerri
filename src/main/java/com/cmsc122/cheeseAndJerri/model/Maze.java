package com.cmsc122.cheeseAndJerri.model;

public enum Maze {
    Maze1("/images/mazes/maze1.png");

    private final String imagePath;

    Maze(String imagePath) {
        this.imagePath = imagePath;
    }

    public String getImagePath() { return this.imagePath; }
}
