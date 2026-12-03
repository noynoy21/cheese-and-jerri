package com.cmsc122.cheeseAndJerri.model.commands;

import com.cmsc122.cheeseAndJerri.model.Mouse;

public class ForwardCommand extends Command {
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
}
