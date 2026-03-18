package idv.kuan.studio.game.breakout.demo.ui;

/**
 * 集中管理所有會顯示在畫面上的文字。
 */
public final class AppText {
    public static final String TITLE_BREAKOUT = "Breakout Demo";
    public static final String LOBBY_TITLE = "Breakout 大廳";
    public static final String LOBBY_START = "按空白鍵開始";
    public static final String LOBBY_GUIDE = "方向鍵控制橫桿，接道具強化並清空所有磚塊";
    public static final String HUD_SCORE = "分數 ";
    public static final String HUD_BALL = "白球 ";
    public static final String HUD_TIME = "時間 ";
    public static final String HUD_DAMAGE = "攻擊 ";
    public static final String HUD_PADDLE = "橫桿 ";
    public static final String HUD_TOTAL = "累計 ";
    public static final String HUD_LAUNCH = "按空白鍵發射";
    public static final String GAME_OVER = "遊戲結束";
    public static final String RESULT_VICTORY = "勝利";
    public static final String RESULT_DEFEAT = "失敗";
    public static final String TOTAL_SCORE = "總分 ";
    public static final String BACK_TO_LOBBY = "按空白鍵回到大廳";

    private AppText() {
    }

    /**
     * 回傳所有畫面可能會使用到的字串，供字型工具預先收字。
     */
    public static String[] getAllDisplayTexts() {
        return new String[] {
                TITLE_BREAKOUT,
                LOBBY_TITLE,
                LOBBY_START,
                LOBBY_GUIDE,
                HUD_SCORE,
                HUD_BALL,
                HUD_TIME,
                HUD_DAMAGE,
                HUD_PADDLE,
                HUD_TOTAL,
                HUD_LAUNCH,
                GAME_OVER,
                RESULT_VICTORY,
                RESULT_DEFEAT,
                TOTAL_SCORE,
                BACK_TO_LOBBY
        };
    }
}
