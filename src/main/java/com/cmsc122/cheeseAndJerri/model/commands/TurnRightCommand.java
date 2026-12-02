package com.cmsc122.cheeseAndJerri.model.commands;

/** @deprecated Use {@link ClockwiseCommand}. */
@Deprecated
public class TurnRightCommand extends ClockwiseCommand {
    /** @deprecated Use {@link #turnClockwise()}. */
    @Deprecated
    public void turnRight() {
        turnClockwise();
    }
}
