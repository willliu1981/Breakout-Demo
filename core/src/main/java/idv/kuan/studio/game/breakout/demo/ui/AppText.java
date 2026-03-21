package idv.kuan.studio.game.breakout.demo.ui;

/**
 * 畫面上的固定文字。
 */
public final class AppText {
    public static final String TITLE_BREAKOUT = "Breakout Demo";
    public static final String LOBBY_TITLE = "Breakout 大廳";
    public static final String LOBBY_START = "開始遊戲";
    public static final String LOBBY_GUIDE = "按空白鍵開始，或先進入選關畫面。";
    public static final String LEVEL_SELECT_TITLE = "選擇關卡";
    public static final String LEVEL_SELECT_HINT = "左右切換關卡，按 Enter 或空白鍵開始，按 Esc 返回大廳";
    public static final String LEVEL_ONE_TITLE = "第一關";
    public static final String LEVEL_ONE_DESC = "經典磚牆";
    public static final String LEVEL_TWO_TITLE = "第二關";
    public static final String LEVEL_TWO_DESC = "散佈斜角磚塊";
    public static final String LEVEL_THREE_TITLE = "第三關";
    public static final String LEVEL_THREE_DESC = "六排高硬度磚牆";
    public static final String LEVEL_FOUR_TITLE = "第四關";
    public static final String LEVEL_FOUR_DESC = "鋼陣錯角試煉";
    public static final String LEVEL_FIVE_TITLE = "第五關";
    public static final String LEVEL_FIVE_DESC = "加速與爆炸試煉";
    public static final String LEVEL_SIX_TITLE = "第六關";
    public static final String LEVEL_SIX_DESC = "旋轉鋼陣";
    public static final String LEVEL_SEVEN_TITLE = "第七關";
    public static final String LEVEL_SEVEN_DESC = "綜合演練";
    public static final String HUD_SCORE = "得分 ";
    public static final String HUD_BALL = "白球 ";
    public static final String HUD_TIME = "時間 ";
    public static final String HUD_DAMAGE = "傷害 ";
    public static final String HUD_PADDLE = "球拍 ";
    public static final String HUD_TOTAL = "總分 ";
    public static final String HUD_LAUNCH = "按空白鍵發射白球";
    public static final String PAUSE_TITLE = "遊戲暫停";
    public static final String PAUSE_RESUME = "繼續遊戲";
    public static final String PAUSE_EXIT = "返回大廳";
    public static final String GAME_OVER = "遊戲結束";
    public static final String RESULT_VICTORY = "勝利";
    public static final String RESULT_DEFEAT = "失敗";
    public static final String TOTAL_SCORE = "本局得分 ";
    public static final String BACK_TO_LOBBY = "按空白鍵返回大廳";

    private AppText() {
    }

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
                LEVEL_THREE_TITLE,
                LEVEL_THREE_DESC,
                LEVEL_FOUR_TITLE,
                LEVEL_FOUR_DESC,
                LEVEL_FIVE_TITLE,
                LEVEL_FIVE_DESC,
                LEVEL_SIX_TITLE,
                LEVEL_SIX_DESC,
                LEVEL_SEVEN_TITLE,
                LEVEL_SEVEN_DESC,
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
