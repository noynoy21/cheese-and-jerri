package com.cmsc122.cheeseAndJerri.model.commands;

import java.util.ArrayList;
import java.util.List;

import com.cmsc122.cheeseAndJerri.model.Mouse;

/** Root node for a program's ordered command tree. */
public final class ProgramCommand extends Command {
    private final List<Command> children = new ArrayList<>();

    /** Adds one top-level instruction to this program. */
    public void addInstruction(Command instruction) {
        children.add(instruction);
    }

    /** Returns this program's top-level instructions in execution order. */
    public List<Command> getChildren() {
        return List.copyOf(children);
    }

    /** Executes top-level instructions in order, stopping if any instruction fails. */
    @Override
    public boolean execute(Mouse mouse) {
        for (Command child : children) {
            if (!child.execute(mouse)) {
                return false;
            }
        }
        return true;
    }
}
