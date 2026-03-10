package snake;

// Manages the current score and high score — persists high score to a file.

import java.io.*;

public class ScoreManager {

    private int currentScore;
    private int highScore;

    public ScoreManager() {
        currentScore = 0;
        highScore = loadHighScore();
    }

    public boolean updateHighScore() {
        if (currentScore > highScore) {
            highScore = currentScore;
            saveHighScore(highScore);
            return true;
        }
        return false;
    }

    public boolean isNewHighScore() { return currentScore > highScore; }

    private int loadHighScore() {
        File file = new File(Config.HIGHSCORE_FILE);
        if (!file.exists()) {
            saveHighScore(0);
            return 0;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            if (line != null && !line.trim().isEmpty()) {
                return Integer.parseInt(line.trim());
            }
        } catch (IOException e) {
            System.err.println("Error loading high score: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Invalid high score format in file");
        }
        return 0;
    }

    private void saveHighScore(int score) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(Config.HIGHSCORE_FILE))) {
            writer.println(score);
        } catch (IOException e) {
            System.err.println("Error saving high score: " + e.getMessage());
        }
    }

    public int getCurrentScore() { return currentScore; }
    public void setCurrentScore(int score) { this.currentScore = score; }
    public void addScore(int points) { this.currentScore += points; }
    public int getHighScore() { return highScore; }
    public void resetCurrentScore() { this.currentScore = 0; }

    @Override
    public String toString() {
        return "ScoreManager{current=" + currentScore + ", high=" + highScore + "}";
    }
}
