package idv.kuan.studio.game.breakout.demo.ui;

/**
 * 集中管理所有會顯示在畫面上的文字。
 */
public final class AppText {
    public static final String TITLE_BREAKOUT = "Breakout Demo";
    public static final String LOBBY_TITLE = "Breakout 大廳";
    public static final String LOBBY_START = "按空白鍵開始";
    public static final String LOBBY_GUIDE = "方向鍵控制橫桿，接道具強化並清空所有磚塊";
    public static final String LEVEL_SELECT_TITLE = "選擇關卡";
    public static final String LEVEL_SELECT_HINT = "左右鍵切換，空白鍵進入，Esc 回到大廳";
    public static final String LEVEL_ONE_TITLE = "第一關";
    public static final String LEVEL_ONE_DESC = "經典磚牆";
    public static final String LEVEL_TWO_TITLE = "第二關";
    public static final String LEVEL_TWO_DESC = "散佈斜角磚塊";
    public static final String HUD_SCORE = "分數 ";
    public static final String HUD_BALL = "白球 ";
    public static final String HUD_TIME = "時間 ";
    public static final String HUD_DAMAGE = "攻擊 ";
    public static final String HUD_PADDLE = "橫桿 ";
    public static final String HUD_TOTAL = "累計總分 ";
    public static final String HUD_LAUNCH = "按空白鍵發射";
    public static final String PAUSE_TITLE = "遊戲暫停中";
    public static final String PAUSE_RESUME = "遊戲繼續";
    public static final String PAUSE_EXIT = "回到大廳";
    public static final String GAME_OVER = "遊戲結束";
    public static final String RESULT_VICTORY = "勝利";
    public static final String RESULT_DEFEAT = "失敗";
    public static final String TOTAL_SCORE = "獲得分數 ";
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
                LEVEL_SELECT_TITLE,
                LEVEL_SELECT_HINT,
                LEVEL_ONE_TITLE,
                LEVEL_ONE_DESC,
                LEVEL_TWO_TITLE,
                LEVEL_TWO_DESC,
                HUD_SCORE,
                HUD_BALL,
                HUD_TIME,
                HUD_DAMAGE,
                HUD_PADDLE,
                HUD_TOTAL,
                HUD_LAUNCH,
                PAUSE_TITLE,
                PAUSE_RESUME,
                PAUSE_EXIT,
                GAME_OVER,
                RESULT_VICTORY,
                RESULT_DEFEAT,
                TOTAL_SCORE,
                BACK_TO_LOBBY
        };
    }
}
