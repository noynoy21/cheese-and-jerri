package com.cmsc122.cheeseAndJerri.model.commands;

import com.cmsc122.cheeseAndJerri.model.Mouse;
import com.cmsc122.cheeseAndJerri.model.Direction;

/** Turns the mouse 90 degrees counterclockwise. */
public class CounterClockwiseCommand extends Command {
    @Override
    public boolean execute(Mouse mouse) {
        mouse.setDirection(switch (mouse.getDirection()) {
            case UP -> Direction.LEFT;
            case LEFT -> Direction.DOWN;
            case DOWN -> Direction.RIGHT;
            case RIGHT -> Direction.UP;
        });
        System.out.println("mouse has turned counterclockwise");
        return true;
    }

}
