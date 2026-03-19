package idv.kuan.studio.game.breakout.demo;

import com.badlogic.gdx.Game;
import idv.kuan.studio.game.breakout.demo.audio.BreakoutAudio;
import idv.kuan.studio.game.breakout.demo.model.GameLevel;
import idv.kuan.studio.game.breakout.demo.persistence.ScoreRepository;
import idv.kuan.studio.game.breakout.demo.screen.FirstScreen;
import idv.kuan.studio.game.breakout.demo.screen.LevelSelectScreen;
import idv.kuan.studio.game.breakout.demo.screen.LobbyScreen;

/**
 * 遊戲進入點，負責畫面切換。
 */
public class Main extends Game {
    private enum ScreenAudioMode {
        MENU,
        GAMEPLAY
    }

    private ScoreRepository scoreRepository;
    private BreakoutAudio audio;
    private ScreenAudioMode currentAudioMode;

    /**
     * 啟動時先進入大廳。
     */
    @Override
    public void create() {
        scoreRepository = new ScoreRepository();
        audio = new BreakoutAudio();
        showLobbyScreen();
    }

    /**
     * 切換到大廳畫面。
     */
    public void showLobbyScreen() {
        ensureBackgroundMusic(ScreenAudioMode.MENU);
        setScreen(new LobbyScreen(this));
    }

    /**
     * 切換到關卡選擇畫面。
     */
    public void showLevelSelectScreen() {
        ensureBackgroundMusic(ScreenAudioMode.MENU);
        setScreen(new LevelSelectScreen(this));
    }

    /**
     * 切換到指定關卡的遊戲畫面。
     */
    public void showGameScreen(GameLevel level) {
        ensureBackgroundMusic(ScreenAudioMode.GAMEPLAY);
        setScreen(new FirstScreen(this, level));
    }

    /**
     * 取得累計分數儲存庫。
     */
    public ScoreRepository getScoreRepository() {
        return scoreRepository;
    }

    public BreakoutAudio getAudio() {
        return audio;
    }

    private void ensureBackgroundMusic(ScreenAudioMode mode) {
        if (currentAudioMode != mode) {
            audio.stopBackgroundMusic();
            currentAudioMode = mode;
        }
        audio.startBackgroundMusic();
    }

    @Override
    public void dispose() {
        super.dispose();
        if (audio != null) {
            audio.dispose();
        }
        currentAudioMode = null;
    }
}
