package com.cmsc122.cheeseAndJerri.model.commands;

import com.cmsc122.cheeseAndJerri.model.Mouse;
import com.cmsc122.cheeseAndJerri.model.Direction;

/** Turns the mouse 90 degrees clockwise. */
public class ClockwiseCommand extends Command {
    @Override
    public boolean execute(Mouse mouse) {
        mouse.setDirection(switch (mouse.getDirection()) {
            case UP -> Direction.RIGHT;
            case RIGHT -> Direction.DOWN;
            case DOWN -> Direction.LEFT;
            case LEFT -> Direction.UP;
        });
        System.out.println("mouse has turned clockwise");
        return true;
    }

}
