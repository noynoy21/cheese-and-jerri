package com.cmsc122.cheeseAndJerri;

import java.io.IOException;
import java.io.UncheckedIOException;

import com.cmsc122.cheeseAndJerri.audio.AudioManager;
import com.cmsc122.cheeseAndJerri.audio.MusicTrack;
import com.cmsc122.cheeseAndJerri.ui.SceneManager;
import com.cmsc122.cheeseAndJerri.ui.Screen;

import javafx.application.Application;
import javafx.scene.text.Font;
import javafx.stage.Stage;


/**
 * JavaFX App
 */
public class App extends Application {
    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.primaryStage.setTitle("Cheese and Jerri");

        SceneManager.init(primaryStage);
        AudioManager.init();

        primaryStage.getIcons().add(
            new javafx.scene.image.Image(
                App.class.getResourceAsStream("/images/mouse_app_icon.png")
            )
        );

        primaryStage.setOnCloseRequest(event -> {
            event.consume();
            exitImmediately();
        });

        try (var fontStream = App.class.getResourceAsStream("/fonts/CascadiaMono.ttf")) {
            if (fontStream == null) {
                throw new IllegalStateException("Cascadia Mono font resource not found");
            }

            Font font = Font.loadFont(fontStream, 13.5);
            if (font == null) {
                throw new IllegalStateException("Cascadia Mono font could not be loaded");
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load Cascadia Mono", e);
        }

        SceneManager.get().show(Screen.MAIN_MENU);
        AudioManager.get().playMusic(MusicTrack.SPLASH_SCREEN);
    }

    public static void main(String[] args) {
        launch();
    }

    public static void exitImmediately() {
        AudioManager.get().stopMusic();
        System.exit(0);
    }

}