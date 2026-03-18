package idv.kuan.studio.game.breakout.demo;

import com.badlogic.gdx.Game;
import idv.kuan.studio.game.breakout.demo.model.GameLevel;
import idv.kuan.studio.game.breakout.demo.persistence.ScoreRepository;
import idv.kuan.studio.game.breakout.demo.screen.FirstScreen;
import idv.kuan.studio.game.breakout.demo.screen.LevelSelectScreen;
import idv.kuan.studio.game.breakout.demo.screen.LobbyScreen;

/**
 * 遊戲進入點，負責畫面切換。
 */
public class Main extends Game {
    private ScoreRepository scoreRepository;

    /**
     * 啟動時先進入大廳。
     */
    @Override
    public void create() {
        scoreRepository = new ScoreRepository();
        showLobbyScreen();
    }

    /**
     * 切換到大廳畫面。
     */
    public void showLobbyScreen() {
        setScreen(new LobbyScreen(this));
    }

    /**
     * 切換到關卡選擇畫面。
     */
    public void showLevelSelectScreen() {
        setScreen(new LevelSelectScreen(this));
    }

    /**
     * 切換到指定關卡的遊戲畫面。
     */
    public void showGameScreen(GameLevel level) {
        setScreen(new FirstScreen(this, level));
    }

    /**
     * 取得累計分數儲存庫。
     */
    public ScoreRepository getScoreRepository() {
        return scoreRepository;
    }
}