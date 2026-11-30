package com.cmsc122.cheeseAndJerri.view;

import com.cmsc122.cheeseAndJerri.App;
import com.cmsc122.cheeseAndJerri.ui.SceneManager;
import com.cmsc122.cheeseAndJerri.ui.Screen;

import javafx.fxml.FXML;

public class MainMenuController {
    @FXML
    private void openGameInterface() {
        SceneManager.get().show(Screen.GAME_INTERFACE);
    }

    @FXML
    private void onExit() {
        App.exitImmediately();
    }
}
