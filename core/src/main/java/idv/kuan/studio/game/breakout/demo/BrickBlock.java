package idv.kuan.studio.game.breakout.demo;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;

public final class BrickBlock {
    private final Rectangle bounds;
    private final Color color;
    private int hitPoints;

    public BrickBlock(Rectangle bounds, Color color, int hitPoints) {
        this.bounds = new Rectangle(bounds);
        this.color = new Color(color);
        this.hitPoints = hitPoints;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public Color getColor() {
        return color;
    }

    public boolean applyHit(int damage) {
        hitPoints -= damage;
        return hitPoints <= 0;
    }
}
