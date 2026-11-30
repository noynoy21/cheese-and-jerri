package com.cmsc122.cheeseAndJerri.model.blocks;

public enum BlockType {
    FORWARD("FORWARD", "instruction-forward"),
    TURN_LEFT("TURN LEFT", "instruction-turn-left"),
    TURN_RIGHT("TURN RIGHT", "instruction-turn-right"),
    PICKUP_CHEESE("PICK-UP CHEESE", "instruction-pickup"),
    REPEAT("REPEAT", "instruction-repeat");

    private final String label;
    private final String cssClass;

    BlockType(String label, String cssClass) {
        this.label = label;
        this.cssClass = cssClass;
    }

    public String getLabel() { return this.label; }
    public String getCssClass() { return this.cssClass; }
}