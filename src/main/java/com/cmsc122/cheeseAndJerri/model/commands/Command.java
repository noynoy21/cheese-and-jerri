package com.cmsc122.cheeseAndJerri.model.commands;

import com.cmsc122.cheeseAndJerri.model.Mouse;

public abstract class Command {
    /** Executes this command against the mouse; false means execution hit a wall or boundary. */
    public abstract boolean execute(Mouse mouse);
}
