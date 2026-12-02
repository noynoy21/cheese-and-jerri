package com.cmsc122.cheeseAndJerri.model.commands;

import java.util.ArrayList;
import java.util.List;

import com.cmsc122.cheeseAndJerri.model.Mouse;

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

    @Override
    public boolean execute(Mouse mouse) {
        for (int iteration = 0; iteration < repeatCount; iteration++) {
            for (Command child : children) {
                if (!child.execute(mouse)) {
                    return false;
                }
            }
        }
        return true;
    }
}
