package idv.kuan.studio.game.breakout.demo;

/**
 * 集中管理畫面上會顯示的文字，避免字型字元清單遺漏。
 */
public final class AppText {
    public static final String TITLE_BREAKOUT = "Breakout Demo";
    public static final String LOBBY_TITLE = "Breakout 大廳";
    public static final String LOBBY_START = "按空白鍵開始";
    public static final String LOBBY_GUIDE = "方向鍵控制橫桿，清空所有磚塊即勝利";
    public static final String HUD_SCORE = "分數 ";
    public static final String HUD_BALL = "白球 ";
    public static final String HUD_TIME = "時間 ";
    public static final String HUD_LAUNCH = "按空白鍵發射";
    public static final String GAME_OVER = "遊戲結束";
    public static final String RESULT_VICTORY = "勝利";
    public static final String RESULT_DEFEAT = "失敗";
    public static final String TOTAL_SCORE = "總分 ";
    public static final String BACK_TO_LOBBY = "按空白鍵回到大廳";

    private AppText() {
    }

    /**
     * 回傳目前所有畫面會使用到的字串，供字型預先收字。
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
                HUD_LAUNCH,
                GAME_OVER,
                RESULT_VICTORY,
                RESULT_DEFEAT,
                TOTAL_SCORE,
                BACK_TO_LOBBY
        };
    }
}
