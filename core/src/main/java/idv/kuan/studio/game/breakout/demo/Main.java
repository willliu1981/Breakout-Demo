package idv.kuan.studio.game.breakout.demo;

import com.badlogic.gdx.Game;

/**
 * 負責管理畫面切換的遊戲進入點。
 */
public class Main extends Game {
    /**
     * 啟動時先進入大廳畫面。
     */
    @Override
    public void create() {
        showLobbyScreen();
    }

    /**
     * 切換到大廳畫面。
     */
    public void showLobbyScreen() {
        setScreen(new LobbyScreen(this));
    }

    /**
     * 切換到實際遊戲畫面。
     */
    public void showGameScreen() {
        setScreen(new FirstScreen(this));
    }
}
