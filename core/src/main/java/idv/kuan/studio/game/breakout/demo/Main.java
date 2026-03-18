package idv.kuan.studio.game.breakout.demo;

import com.badlogic.gdx.Game;
import idv.kuan.studio.game.breakout.demo.persistence.ScoreRepository;
import idv.kuan.studio.game.breakout.demo.screen.FirstScreen;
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
     * 切換到遊戲畫面。
     */
    public void showGameScreen() {
        setScreen(new FirstScreen(this));
    }

    /**
     * 取得累計分數儲存庫。
     */
    public ScoreRepository getScoreRepository() {
        return scoreRepository;
    }
}
