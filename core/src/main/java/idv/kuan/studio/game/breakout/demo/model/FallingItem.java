package idv.kuan.studio.game.breakout.demo.model;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/**
 * 表示從磚塊掉落中的道具實體。
 */
public final class FallingItem {
    private final ItemType type;
    private final Rectangle bounds;
    private final Vector2 velocity;

    /**
     * 建立掉落道具資料。
     */
    public FallingItem(ItemType type, Rectangle bounds, Vector2 velocity) {
        this.type = type;
        this.bounds = bounds;
        this.velocity = velocity;
    }

    /**
     * 取得道具類型。
     */
    public ItemType getType() {
        return type;
    }

    /**
     * 取得道具範圍。
     */
    public Rectangle getBounds() {
        return bounds;
    }

    /**
     * 取得道具速度。
     */
    public Vector2 getVelocity() {
        return velocity;
    }
}