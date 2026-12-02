package com.cmsc122.cheeseAndJerri.model.commands;

import com.cmsc122.cheeseAndJerri.model.Mouse;
import com.cmsc122.cheeseAndJerri.model.Maze;

/** Turns the rat 90 degrees counterclockwise. */
public class CounterClockwiseCommand extends Command {
    @Override
    public boolean execute(Mouse mouse) {
        mouse.setDirection(switch (mouse.getDirection()) {
            case UP -> Maze.Direction.LEFT;
            case LEFT -> Maze.Direction.DOWN;
            case DOWN -> Maze.Direction.RIGHT;
            case RIGHT -> Maze.Direction.UP;
        });
        System.out.println("rat has turned counterclockwise");
        return true;
    }

}
