package com.cmsc122.cheeseAndJerri.model.commands;

import java.util.ArrayList;
import java.util.List;

public class RepeatCommand extends Command {

    private int repeatCount;
    private List<Command> children;

    public RepeatCommand(int repeatCount) {
        this.repeatCount = repeatCount;
        this.children = new ArrayList<>();
    }

    public void addInstruction(Command instruction) {
        children.add(instruction);
    }

    public int getRepeatCount() {
        return repeatCount;
    }

    public List<Command> getChildren() {
        return children;
    }
}