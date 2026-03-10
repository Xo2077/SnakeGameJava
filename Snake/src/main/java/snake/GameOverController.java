package snake;

// Controller for the Game Over screen — displays final score and restart/menu options.

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.util.Duration;

public class GameOverController {

    @FXML private Label gameOverLabel;
    @FXML private Label scoreLabel;
    @FXML private Label highScoreLabel;
    @FXML private Label newHighScoreLabel;
    @FXML private Button restartButton;
    @FXML private Button menuButton;

    private Stage primaryStage;
    private SoundManager soundManager;
    private ScoreManager scoreManager;
    private Timeline blinkAnimation;
    private int finalScore;
    private boolean isNewHighScore;

    @FXML
    public void initialize() {}

    public void setFinalScore(int score, boolean newHighScore) {
        this.finalScore = score;
        this.isNewHighScore = newHighScore;
        updateDisplay();
    }

    private void updateDisplay() {
        if (scoreLabel != null) scoreLabel.setText("Score: " + finalScore);
        if (highScoreLabel != null) highScoreLabel.setText("High Score: " + scoreManager.getHighScore());
        if (newHighScoreLabel != null) {
            if (isNewHighScore) {
                newHighScoreLabel.setText("NEW HIGH SCORE: " + scoreManager.getHighScore() + "!");
                newHighScoreLabel.setVisible(true);
            } else {
                newHighScoreLabel.setVisible(false);
            }
        }
    }

    public void setPrimaryStage(Stage stage) { this.primaryStage = stage; }
    public void setSoundManager(SoundManager soundManager) { this.soundManager = soundManager; }
    public void setScoreManager(ScoreManager scoreManager) { this.scoreManager = scoreManager; }

    public void startBlinkAnimation() {
        if (gameOverLabel != null) {
            blinkAnimation = new Timeline(
                new KeyFrame(Duration.ZERO,       e -> gameOverLabel.setOpacity(1.0)),
                new KeyFrame(Duration.seconds(0.5), e -> gameOverLabel.setOpacity(0.3)),
                new KeyFrame(Duration.seconds(1.0), e -> gameOverLabel.setOpacity(1.0))
            );
            blinkAnimation.setCycleCount(Animation.INDEFINITE);
            blinkAnimation.play();
        }
    }

    public void stopBlinkAnimation() {
        if (blinkAnimation != null) blinkAnimation.stop();
    }

    @FXML
    private void onRestartButtonClick() {
        stopBlinkAnimation();
        soundManager.stopBackgroundMusic();
        Main.showGame();
    }

    @FXML
    private void onMenuButtonClick() {
        stopBlinkAnimation();
        soundManager.stopBackgroundMusic();
        Main.showMainMenu();
    }

    public void cleanup() { stopBlinkAnimation(); }
}
