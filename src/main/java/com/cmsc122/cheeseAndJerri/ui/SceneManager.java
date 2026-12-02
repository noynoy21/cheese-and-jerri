package com.cmsc122.cheeseAndJerri.ui;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.util.EnumMap;
import java.util.Map;

import com.cmsc122.cheeseAndJerri.model.Maze;
import com.cmsc122.cheeseAndJerri.view.GameInterfaceController;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class SceneManager {

    private static SceneManager instance;

    private final Stage primaryStage;
    private final Map<Screen, Stage> openSingles = new EnumMap<>(Screen.class);
    private final Map<Screen, Object> singleControllers = new EnumMap<>(Screen.class);

    private SceneManager(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    public static void init(Stage primaryStage) { instance = new SceneManager(primaryStage); }

    public static SceneManager get() {
        if (instance == null) throw new IllegalStateException("SceneManager.init(stage) was not called");
        return instance;
    }

    private record Zip(Parent root, Object controller) {}

    private Zip load(Screen screen) {
        URL url = SceneManager.class.getResource(screen.getFxmlPath());
        if (url == null) throw new IllegalArgumentException("FXML not found: " + screen.getFxmlPath());
        try {
            FXMLLoader loader = new FXMLLoader(url);
            Parent root = loader.load();
            return new Zip(root, loader.getController());
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load " + screen, e);
        }
    }

    public void show(Screen screen) {
        showLoadedScreen(screen, load(screen));
    }

    /** Loads the game screen, gives its controller the selected maze, then displays it. */
    public void showGameInterface(Maze maze) {
        Zip zippedScreen = load(Screen.GAME_INTERFACE);
        GameInterfaceController controller = (GameInterfaceController) zippedScreen.controller();
        controller.setMaze(maze);
        showLoadedScreen(Screen.GAME_INTERFACE, zippedScreen);
    }

    private void showLoadedScreen(Screen screen, Zip zippedScreen) {
        primaryStage.setTitle(screen.getTitle());
        primaryStage.setScene(new Scene(zippedScreen.root, screen.getWidth(), screen.getHeight()));
        primaryStage.show();
    }

    /** Opens a screen in its own window, owned by the desktop. Returns its controller. */
    @SuppressWarnings("unchecked")
    public <T> T openWindow(Screen screen) {
        if (screen.isSingleInstance()) {
            Stage existing = openSingles.get(screen);
            if (existing != null) {                    // already open: just focus it
                if (!existing.isShowing()) {
                    existing.show();
                }
                existing.toFront();
                existing.requestFocus();
                return (T) singleControllers.get(screen);
            }
        }

        Zip zippedScreen = load(screen);
        Stage window = new Stage();
        window.initOwner(primaryStage);
        window.initModality(Modality.NONE);
        window.setTitle(screen.getTitle());
        window.setScene(new Scene(zippedScreen.root, screen.getWidth(), screen.getHeight()));

        if (screen.isSingleInstance()) {
            openSingles.put(screen, window);
            singleControllers.put(screen, zippedScreen.controller);
        }

        window.show();
        return (T) zippedScreen.controller;
    }

    public Stage getPrimaryStage() { return primaryStage; }

    @SuppressWarnings("unchecked")
    public <T> T getSingleController(Screen screen) {
        return (T) singleControllers.get(screen);
    }
}
