package com.cmsc122.cheeseAndJerri.model.commands;

/** @deprecated Use {@link CounterClockwiseCommand}. */
@Deprecated
public class TurnLeftCommand extends CounterClockwiseCommand {
    /** @deprecated Use {@link #turnCounterClockwise()}. */
    @Deprecated
    public void turnLeft() {
        turnCounterClockwise();
    }
}
