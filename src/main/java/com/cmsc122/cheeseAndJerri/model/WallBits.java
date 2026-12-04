package com.cmsc122.cheeseAndJerri.model;

/** bit masks for a given cell's wall presence */
final class WallBits {
    static final int UP_WALL = 1; 
    static final int RIGHT_WALL = 2;
    static final int DOWN_WALL = 4;
    static final int LEFT_WALL = 8;
    
    private WallBits() {}
}
