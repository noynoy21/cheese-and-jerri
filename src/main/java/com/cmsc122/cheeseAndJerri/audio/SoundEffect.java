package com.cmsc122.cheeseAndJerri.audio;

public enum SoundEffect implements AudioAsset {
    BEEP_COUNTDOWN("/audio/sfx/TEST_countdown_beeping.mp3", 1.0);

    private final String resourcePath;
    private final double volume;

    SoundEffect(String resourcePath, double volume) {
        this.resourcePath = resourcePath;
        this.volume = volume;
    }

    @Override
    public String resourcePath() {
        return resourcePath;
    }

    @Override
    public double volume() {
        return volume;
    }
}
