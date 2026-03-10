package snake;

// Application entry point — initializes the JavaFX stage and manages scene transitions.

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class Main extends Application {

    private static Stage primaryStage;
    private static SoundManager soundManager;
    private static ScoreManager scoreManager;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;

        scoreManager = new ScoreManager();
        soundManager = new SoundManager();
        soundManager.loadSettings();
        soundManager.startBackgroundMusic();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (soundManager != null) soundManager.saveSettings();
        }));

        try {
            stage.getIcons().add(new Image(Main.class.getResourceAsStream("/images/icon.png")));
        } catch (Exception e) {
            System.out.println("Icon not found, continuing without it");
        }

        stage.setTitle(Config.WINDOW_TITLE);
        stage.setResizable(false);

        showMainMenu();
        stage.sizeToScene();
        stage.centerOnScreen();
        stage.show();
    }

    public static void showMainMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/menu.fxml"));
            Parent root = loader.load();
            MenuController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);
            controller.setSoundManager(soundManager);
            controller.setScoreManager(scoreManager);
            primaryStage.setScene(new Scene(root, Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT));
        } catch (Exception e) {
            System.err.println("Failed to load main menu: " + e.getMessage());
        }
    }

    public static void showGame() {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/game.fxml"));
            Parent root = loader.load();
            GameController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);
            controller.setSoundManager(soundManager);
            controller.setScoreManager(scoreManager);
            primaryStage.setScene(new Scene(root, Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT));
            controller.initGame();
        } catch (Exception e) {
            System.err.println("Failed to load game: " + e.getMessage());
        }
    }

    public static void showSettings() {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/settings.fxml"));
            Parent root = loader.load();
            SettingsController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);
            controller.setSoundManager(soundManager);
            primaryStage.setScene(new Scene(root, Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT));
        } catch (Exception e) {
            System.err.println("Failed to load settings: " + e.getMessage());
        }
    }

    public static void showGameOver(int finalScore, boolean isNewHighScore) {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/gameover.fxml"));
            Parent root = loader.load();
            GameOverController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);
            controller.setSoundManager(soundManager);
            controller.setScoreManager(scoreManager);
            controller.setFinalScore(finalScore, isNewHighScore);
            primaryStage.setScene(new Scene(root, Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT));
            controller.startBlinkAnimation();
        } catch (Exception e) {
            System.err.println("Failed to load game over screen: " + e.getMessage());
        }
    }

    public static Stage getPrimaryStage() { return primaryStage; }
    public static SoundManager getSoundManager() { return soundManager; }
    public static ScoreManager getScoreManager() { return scoreManager; }

    public static void main(String[] args) {
        launch(args);
    }
}
