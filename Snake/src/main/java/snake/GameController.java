package snake;

// Controller for the main game scene — manages the game loop, input, rendering, and state transitions.

import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class GameController {

    @FXML private Canvas gameCanvas;
    @FXML private Label scoreLabel;
    @FXML private Label highScoreLabel;
    @FXML private HBox topBar;
    @FXML private Button exitButton;
    @FXML private Button soundButton;
    @FXML private VBox gameOverPane;
    @FXML private Label finalScoreLabel;
    @FXML private Label newHighScoreLabel;
    @FXML private Button restartButton;
    @FXML private Button menuButton;

    private Stage primaryStage;
    private SoundManager soundManager;
    private ScoreManager scoreManager;

    private Snake snake;
    private Food food;
    private AnimationTimer gameTimer;
    private long lastUpdateTime;
    private Config.GameState gameState;
    private boolean isPaused;

    public void initGame() {
        if (gameTimer != null) gameTimer.stop();

        snake = new Snake();
        food = new Food();
        gameState = Config.GameState.PLAYING;
        isPaused = false;

        scoreManager.resetCurrentScore();
        updateScoreDisplay();
        positionFood();
        setupKeyboardInput();
        startGameLoop();
        soundManager.startBackgroundMusic();

        if (gameOverPane != null) gameOverPane.setVisible(false);
        render();
    }

    public void setPrimaryStage(Stage stage) { this.primaryStage = stage; }
    public void setSoundManager(SoundManager soundManager) { this.soundManager = soundManager; }
    public void setScoreManager(ScoreManager scoreManager) { this.scoreManager = scoreManager; }

    private void setupKeyboardInput() {
        if (primaryStage != null && primaryStage.getScene() != null) {
            primaryStage.getScene().addEventHandler(KeyEvent.KEY_PRESSED, event -> {
                if (gameState == Config.GameState.PLAYING && !isPaused) {
                    handleGameInput(event.getCode());
                } else if (event.getCode() == KeyCode.P) {
                    togglePause();
                }
                event.consume();
            });
            gameCanvas.requestFocus();
        }
    }

    private void handleGameInput(KeyCode code) {
        switch (code) {
            case UP:    case W: snake.setDirection(Config.Direction.UP);    break;
            case DOWN:  case S: snake.setDirection(Config.Direction.DOWN);  break;
            case LEFT:  case A: snake.setDirection(Config.Direction.LEFT);  break;
            case RIGHT: case D: snake.setDirection(Config.Direction.RIGHT); break;
            case P: togglePause(); break;
            default: break;
        }
    }

    private void togglePause() {
        isPaused = !isPaused;
        if (isPaused) {
            soundManager.pauseBackgroundMusic();
        } else {
            soundManager.resumeBackgroundMusic();
            lastUpdateTime = System.nanoTime();
        }
    }

    private void startGameLoop() {
        lastUpdateTime = System.nanoTime();
        gameTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (!isPaused && gameState == Config.GameState.PLAYING) {
                    if (now - lastUpdateTime >= Config.GAME_SPEED_NANOS) {
                        updateGame();
                        lastUpdateTime = now;
                    }
                    render();
                }
            }
        };
        gameTimer.start();
    }

    private void updateGame() {
        if (!snake.move()) {
            gameOver();
            return;
        }

        Snake.Segment head = snake.getHead();
        if (head.getX() == food.getX() && head.getY() == food.getY()) {
            snake.addScore(Config.FOOD_POINTS);
            scoreManager.setCurrentScore(snake.getScore());
            scoreManager.updateHighScore();
            updateScoreDisplay();
            soundManager.playEatSound();
            positionFood();
        } else {
            snake.removeTail();
        }
    }

    private void positionFood() {
        food.spawnAvoidingSnake(snake.getSegments());
    }

    private void gameOver() {
        gameState = Config.GameState.GAME_OVER;
        gameTimer.stop();
        soundManager.stopBackgroundMusic();
        soundManager.playGameOverSound();
        boolean isNewHighScore = scoreManager.updateHighScore();
        int finalScore = scoreManager.getCurrentScore();
        Main.showGameOver(finalScore, isNewHighScore);
    }

    private void render() {
        GraphicsContext gc = gameCanvas.getGraphicsContext2D();
        drawBackground(gc);
        drawFood(gc);
        drawSnake(gc);
    }

    private void drawBackground(GraphicsContext gc) {
        for (int row = 0; row < Config.GRID_SIZE; row++) {
            for (int col = 0; col < Config.GRID_SIZE; col++) {
                gc.setFill(((row + col) % 2 == 0)
                        ? Color.web(Config.BACKGROUND_COLOR_1)
                        : Color.web(Config.BACKGROUND_COLOR_2));
                gc.fillRect(col * Config.CELL_SIZE, row * Config.CELL_SIZE,
                            Config.CELL_SIZE, Config.CELL_SIZE);
            }
        }
    }

    private void drawFood(GraphicsContext gc) {
        int x = food.getX() * Config.CELL_SIZE;
        int y = food.getY() * Config.CELL_SIZE;
        int size = Config.CELL_SIZE;

        gc.setFill(Color.web(Config.FOOD_COLOR));
        gc.fillOval(x + size / 4, y + size / 4, size / 2, size / 2);

        gc.setFill(Color.web("#8B4513"));
        gc.fillRect(x + size / 2 - 2, y + size / 8, 4, size / 4);

        gc.setFill(Color.web("#228B22"));
        gc.fillOval(x + size / 2, y + size / 8, size / 4, size / 6);
    }

    private void drawSnake(GraphicsContext gc) {
        for (int i = 0; i < snake.getLength(); i++) {
            Snake.Segment segment = snake.getSegments().get(i);
            int x = segment.getX() * Config.CELL_SIZE;
            int y = segment.getY() * Config.CELL_SIZE;
            int size = Config.CELL_SIZE;

            gc.setFill(i == 0 ? Color.web(Config.SNAKE_HEAD_COLOR) : Color.web(Config.SNAKE_COLOR));
            gc.fillRect(x + 1, y + 1, size - 2, size - 2);

            if (i == 0) drawEyes(gc, x, y, size);
        }
    }

    private void drawEyes(GraphicsContext gc, int x, int y, int size) {
        gc.setFill(Color.WHITE);
        Config.Direction direction = snake.getDirection();
        int eyeSize = size / 5;
        int eyeOffset = size / 4;

        switch (direction) {
            case UP:
                gc.fillOval(x + eyeOffset, y + eyeOffset, eyeSize, eyeSize);
                gc.fillOval(x + size - eyeOffset - eyeSize, y + eyeOffset, eyeSize, eyeSize);
                break;
            case DOWN:
                gc.fillOval(x + eyeOffset, y + size - eyeOffset - eyeSize, eyeSize, eyeSize);
                gc.fillOval(x + size - eyeOffset - eyeSize, y + size - eyeOffset - eyeSize, eyeSize, eyeSize);
                break;
            case LEFT:
                gc.fillOval(x + eyeOffset, y + eyeOffset, eyeSize, eyeSize);
                gc.fillOval(x + eyeOffset, y + size - eyeOffset - eyeSize, eyeSize, eyeSize);
                break;
            case RIGHT:
                gc.fillOval(x + size - eyeOffset - eyeSize, y + eyeOffset, eyeSize, eyeSize);
                gc.fillOval(x + size - eyeOffset - eyeSize, y + size - eyeOffset - eyeSize, eyeSize, eyeSize);
                break;
        }

        gc.setFill(Color.BLACK);
        int pupilSize = eyeSize / 2;
        switch (direction) {
            case UP:
                gc.fillOval(x + eyeOffset + eyeSize / 4, y + eyeOffset + eyeSize / 4, pupilSize, pupilSize);
                gc.fillOval(x + size - eyeOffset - eyeSize + eyeSize / 4, y + eyeOffset + eyeSize / 4, pupilSize, pupilSize);
                break;
            case DOWN:
                gc.fillOval(x + eyeOffset + eyeSize / 4, y + size - eyeOffset - eyeSize + eyeSize / 4, pupilSize, pupilSize);
                gc.fillOval(x + size - eyeOffset - eyeSize + eyeSize / 4, y + size - eyeOffset - eyeSize + eyeSize / 4, pupilSize, pupilSize);
                break;
            case LEFT:
                gc.fillOval(x + eyeOffset + eyeSize / 4, y + eyeOffset + eyeSize / 4, pupilSize, pupilSize);
                gc.fillOval(x + eyeOffset + eyeSize / 4, y + size - eyeOffset - eyeSize + eyeSize / 4, pupilSize, pupilSize);
                break;
            case RIGHT:
                gc.fillOval(x + size - eyeOffset - eyeSize + eyeSize / 4, y + eyeOffset + eyeSize / 4, pupilSize, pupilSize);
                gc.fillOval(x + size - eyeOffset - eyeSize + eyeSize / 4, y + size - eyeOffset - eyeSize + eyeSize / 4, pupilSize, pupilSize);
                break;
        }
    }

    private void updateScoreDisplay() {
        if (scoreLabel != null) scoreLabel.setText("Score: " + scoreManager.getCurrentScore());
        if (highScoreLabel != null) highScoreLabel.setText("High Score: " + scoreManager.getHighScore());
    }

    @FXML
    private void onExitButtonClick() {
        gameTimer.stop();
        soundManager.stopBackgroundMusic();
        Main.showMainMenu();
    }

    @FXML
    private void onSoundButtonClick() {
        if (soundManager.isMusicEnabled()) {
            soundManager.setMusicEnabled(false);
            soundManager.stopBackgroundMusic();
            soundButton.setText("🔇");
        } else {
            soundManager.setMusicEnabled(true);
            soundManager.startBackgroundMusic();
            soundButton.setText("🔊");
        }
        soundManager.saveSettings();
    }

    @FXML
    private void onRestartButtonClick() {
        initGame();
    }

    @FXML
    private void onMenuButtonClick() {
        gameTimer.stop();
        soundManager.stopBackgroundMusic();
        Main.showMainMenu();
    }

    public void cleanup() {
        if (gameTimer != null) gameTimer.stop();
        soundManager.stopBackgroundMusic();
    }
}
