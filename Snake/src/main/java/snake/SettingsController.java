package snake;

// Controller for the settings screen — adjusts SFX and music volume.

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class SettingsController {

    @FXML private Button sfxIncreaseButton;
    @FXML private Button sfxDecreaseButton;
    @FXML private Label sfxVolumeLabel;
    @FXML private Button musicIncreaseButton;
    @FXML private Button musicDecreaseButton;
    @FXML private Label musicVolumeLabel;
    @FXML private Button backButton;

    private Stage primaryStage;
    private SoundManager soundManager;

    @FXML
    public void initialize() {
        updateVolumeDisplays();
    }

    public void setPrimaryStage(Stage stage) { this.primaryStage = stage; }

    public void setSoundManager(SoundManager soundManager) {
        this.soundManager = soundManager;
        updateVolumeDisplays();
    }

    private void updateVolumeDisplays() {
        if (soundManager != null) {
            sfxVolumeLabel.setText(soundManager.getSfxVolumePercent() + "%");
            musicVolumeLabel.setText(soundManager.getMusicVolumePercent() + "%");
        }
    }

    @FXML
    private void onSfxIncreaseClick() {
        if (soundManager != null) { soundManager.increaseSfxVolume(); soundManager.saveSettings(); updateVolumeDisplays(); }
    }

    @FXML
    private void onSfxDecreaseClick() {
        if (soundManager != null) { soundManager.decreaseSfxVolume(); soundManager.saveSettings(); updateVolumeDisplays(); }
    }

    @FXML
    private void onMusicIncreaseClick() {
        if (soundManager != null) { soundManager.increaseMusicVolume(); soundManager.saveSettings(); updateVolumeDisplays(); }
    }

    @FXML
    private void onMusicDecreaseClick() {
        if (soundManager != null) { soundManager.decreaseMusicVolume(); soundManager.saveSettings(); updateVolumeDisplays(); }
    }

    @FXML
    private void onBackButtonClick() {
        Main.showMainMenu();
    }
}
