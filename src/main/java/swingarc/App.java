package swingarc;

import javafx.application.Application;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import swingarc.controllers.MasterController;

/**
 * JavaFX App
 */
public class App extends Application {

    public static void main(String[] args) {
        launch();
    }

    @Override
    public void start(Stage stage) {
        Font.loadFont(App.class.getResourceAsStream("/fonts/Outfit-Black.ttf"), 16);
        Font.loadFont(App.class.getResourceAsStream("/fonts/Outfit-Bold.ttf"), 16);
        Font.loadFont(App.class.getResourceAsStream("/fonts/Outfit-Light.ttf"), 16);
        Font.loadFont(App.class.getResourceAsStream("/fonts/Outfit-Regular.ttf"), 16);

        SoundEffect.startBackgroundMusic("/sounds/music.mp3");

        MasterController mc = new MasterController(stage);
        mc.loadScene("/scenes/main-menu.fxml", "Main menu");
    }

    @Override
    public void stop() {
        SoundEffect.stopBackgroundMusic();
    }
}
