package idv.kuan.studio.game.breakout.demo;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;

/**
 * 代表單一磚塊的外觀與生命值。
 */
public final class BrickBlock {
    private final Rectangle bounds;
    private final Color color;
    private int hitPoints;

    /**
     * 建立一個可受擊的磚塊。
     */
    public BrickBlock(Rectangle bounds, Color color, int hitPoints) {
        this.bounds = new Rectangle(bounds);
        this.color = new Color(color);
        this.hitPoints = hitPoints;
    }

    /** 取得磚塊碰撞範圍。 */
    public Rectangle getBounds() {
        return bounds;
    }

    /** 取得磚塊顏色。 */
    public Color getColor() {
        return color;
    }

    /**
     * 套用一次傷害，並回傳磚塊是否已被擊毀。
     */
    public boolean applyHit(int damage) {
        hitPoints -= damage;
        return hitPoints <= 0;
    }
}
