package idv.kuan.studio.game.breakout.demo;

/**
 * 描述一場遊戲最後的結果類型。
 */
public enum GameResult {
    /** 遊戲仍在進行中。 */
    IN_PROGRESS,
    /** 玩家已清空所有磚塊。 */
    VICTORY,
    /** 玩家已耗盡所有白球。 */
    DEFEAT
}
