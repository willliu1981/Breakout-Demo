package idv.kuan.studio.game.breakout.demo.model;

import com.badlogic.gdx.graphics.Color;

/**
 * 定義掉落道具的種類與顯示顏色。
 */
public enum ItemType {
    EXTRA_RESPAWN(Color.valueOf("90f29c")),
    BALL_DAMAGE(Color.valueOf("ff974d")),
    PADDLE_SCALE(Color.valueOf("7ee0ff")),
    PADDLE_SHRINK(Color.valueOf("ff7aa8")),
    PADDLE_FULL(Color.valueOf("9ef7ff")),
    BALL_SPLIT(Color.valueOf("fff3a1")),
    BALL_BLAST(Color.valueOf("ffca6e")),
    BALL_SPEED(Color.valueOf("7ebcff"));

    private final Color color;

    /**
     * 建立道具種類與其代表色。
     */
    ItemType(Color color) {
        this.color = color;
    }

    /**
     * 取得道具顯示顏色。
     */
    public Color getColor() {
        return color;
    }
}
