package snake;

// Controller for the main menu — handles navigation to game, settings, and exit.

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class MenuController {

    @FXML private Button playButton;
    @FXML private Button settingsButton;
    @FXML private Button exitButton;
    @FXML private Label highScoreLabel;
    @FXML private Label titleLabel;

    private Stage primaryStage;
    private SoundManager soundManager;
    private ScoreManager scoreManager;

    @FXML
    public void initialize() {
        updateHighScoreDisplay();
    }

    public void setPrimaryStage(Stage stage) { this.primaryStage = stage; }
    public void setSoundManager(SoundManager soundManager) { this.soundManager = soundManager; }

    public void setScoreManager(ScoreManager scoreManager) {
        this.scoreManager = scoreManager;
        updateHighScoreDisplay();
    }

    private void updateHighScoreDisplay() {
        if (highScoreLabel != null && scoreManager != null) {
            highScoreLabel.setText("High Score: " + scoreManager.getHighScore());
        }
    }

    @FXML private void onPlayButtonClick()     { Main.showGame(); }
    @FXML private void onSettingsButtonClick() { Main.showSettings(); }

    @FXML
    private void onExitButtonClick() {
        if (primaryStage != null) primaryStage.close();
    }
}
