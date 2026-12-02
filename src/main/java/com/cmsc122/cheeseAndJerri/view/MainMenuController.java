package com.cmsc122.cheeseAndJerri.view;

import com.cmsc122.cheeseAndJerri.App;
import com.cmsc122.cheeseAndJerri.model.Maze;
import com.cmsc122.cheeseAndJerri.ui.SceneManager;

import javafx.fxml.FXML;

public class MainMenuController {
    @FXML
    private void openMaze1() {
        openMaze(Maze.Maze1);
    }

    @FXML
    private void openMaze2() {
        openMaze(Maze.Maze2);
    }

    @FXML
    private void openMaze3() {
        openMaze(Maze.Maze3);
    }

    @FXML
    private void openMaze4() {
        openMaze(Maze.Maze4);
    }

    private void openMaze(Maze maze) {
        SceneManager.get().showGameInterface(maze);
    }

    @FXML
    private void onExit() {
        App.exitImmediately();
    }
}
