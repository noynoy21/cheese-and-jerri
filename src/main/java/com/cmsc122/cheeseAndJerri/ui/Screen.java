package com.cmsc122.cheeseAndJerri.ui;

public enum Screen {
    MAIN_MENU("/fxml/main-menu.fxml",      "Main Menu", 500, 600, true),
    GAME_INTERFACE("/fxml/game-interface.fxml",      "Game Interface", 750, 450, true);

    private final String fxmlPath, title;
    private final double w, h;
    private final boolean singleInstance;

    Screen(String fxmlPath, String title, double w, double h, boolean singleInstance) {
        this.fxmlPath = fxmlPath;
        this.title = title;
        this.w = w;
        this.h = h;
        this.singleInstance = singleInstance;
        // testign
    }

    public String getFxmlPath() { return fxmlPath; }
    public String getTitle() { return title; }
    public double getWidth() { return w; }
    public double getHeight() { return h; }
    public boolean isSingleInstance() { return singleInstance; }
}
