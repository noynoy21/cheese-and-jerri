package com.cmsc122.cheeseAndJerri.model.commands;

import com.cmsc122.cheeseAndJerri.model.Mouse;

public class PickupCheeseCommand extends Command {
    @Override
    public boolean execute(Mouse mouse) {
        if (!mouse.pickUpCheese()) {
            return false;
        }
        System.out.println("mouse has picked up cheese");
        return true;
    }

}
