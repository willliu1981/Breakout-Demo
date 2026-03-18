package idv.kuan.studio.game.breakout.demo.model;

/**
 * 表示一局 Breakout 的最終結果。
 */
public enum GameResult {
    /** 遊戲仍在進行中。 */
    IN_PROGRESS,
    /** 玩家已清空所有磚塊。 */
    VICTORY,
    /** 玩家白球重生數量已歸零。 */
    DEFEAT
}
