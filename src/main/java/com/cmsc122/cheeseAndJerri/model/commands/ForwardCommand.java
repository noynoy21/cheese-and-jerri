package com.cmsc122.cheeseAndJerri.model.commands;

import com.cmsc122.cheeseAndJerri.model.Maze;
import com.cmsc122.cheeseAndJerri.model.Mouse;

public class ForwardCommand extends Command {
    // @Override
    // public boolean execute(Mouse mouse) {
    //     Maze maze = mouse.getMaze();
    //     int currentRow = mouse.getRow();
    //     int currentColumn = mouse.getColumn();
    //     int nextRow = currentRow;
    //     int nextColumn = currentColumn;
    //     int wallBit;
    //     int oppositeWallBit;

    //     switch (mouse.getDirection()) {
    //         case UP -> {
    //             nextRow--;
    //             wallBit = Maze.NORTH_WALL;
    //             oppositeWallBit = Maze.SOUTH_WALL;
    //         }
    //         case RIGHT -> {
    //             nextColumn++;
    //             wallBit = Maze.EAST_WALL;
    //             oppositeWallBit = Maze.WEST_WALL;
    //         }
    //         case DOWN -> {
    //             nextRow++;
    //             wallBit = Maze.SOUTH_WALL;
    //             oppositeWallBit = Maze.NORTH_WALL;
    //         }
    //         case LEFT -> {
    //             nextColumn--;
    //             wallBit = Maze.WEST_WALL;
    //             oppositeWallBit = Maze.EAST_WALL;
    //         }
    //         default -> throw new IllegalStateException(
    //                 "Unknown mouse direction: " + mouse.getDirection());
    //     }

    //     if (!isInsideMaze(maze, nextRow, nextColumn)) {
    //         return false;
    //     }

    //     int currentWalls = maze.getWallMask(currentRow, currentColumn);
    //     int destinationWalls = maze.getWallMask(nextRow, nextColumn);
    //     if ((currentWalls & wallBit) != 0 || (destinationWalls & oppositeWallBit) != 0) {
    //         return false;
    //     }

    //     mouse.setPosition(nextRow, nextColumn);
    //     System.out.println("mouse has moved forward");
    //     return true;
    // }

    @Override 
    public boolean execute(Mouse mouse) {
        if (!mouse.canMoveForward()) {
            return false;
        }

        int nextRow = mouse.getRow() + mouse.getDirection().getDeltaRow();
        int nextCol = mouse.getColumn() + mouse.getDirection().getDeltaColumn();
        mouse.setPosition(nextRow, nextCol);
        System.out.println("mouse has moved forward");
        return true;
    }

    private boolean isInsideMaze(Maze maze, int row, int column) {
        return row >= 0 && row < maze.getRowCount()
                && column >= 0 && column < maze.getColumnCount();
    }
}
