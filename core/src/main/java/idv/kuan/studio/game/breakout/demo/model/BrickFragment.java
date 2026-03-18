package idv.kuan.studio.game.breakout.demo.model;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;

/**
 * 表示磚塊被擊毀後散落的碎片效果。
 */
public final class BrickFragment {
    private final Vector2 center;
    private final Vector2 velocity;
    private final Color color;
    private final float width;
    private final float height;
    private final float maxLife;
    private float rotationDegrees;
    private float angularVelocity;
    private float remainingLife;

    /**
     * 建立單一碎片資料。
     */
    public BrickFragment(
            Vector2 center,
            Vector2 velocity,
            Color color,
            float width,
            float height,
            float rotationDegrees,
            float angularVelocity,
            float lifeSeconds
    ) {
        this.center = center;
        this.velocity = velocity;
        this.color = color;
        this.width = width;
        this.height = height;
        this.rotationDegrees = rotationDegrees;
        this.angularVelocity = angularVelocity;
        this.maxLife = lifeSeconds;
        this.remainingLife = lifeSeconds;
    }

    /**
     * 更新碎片位置與生命週期。
     */
    public void update(float delta) {
        center.mulAdd(velocity, delta);
        velocity.y -= 900f * delta;
        rotationDegrees += angularVelocity * delta;
        remainingLife -= delta;
    }

    /**
     * 判斷碎片是否仍然有效。
     */
    public boolean isAlive() {
        return remainingLife > 0f;
    }

    /**
     * 取得碎片中心點。
     */
    public Vector2 getCenter() {
        return center;
    }

    /**
     * 取得碎片顏色。
     */
    public Color getColor() {
        return color;
    }

    /**
     * 取得碎片寬度。
     */
    public float getWidth() {
        return width;
    }

    /**
     * 取得碎片高度。
     */
    public float getHeight() {
        return height;
    }

    /**
     * 取得碎片旋轉角度。
     */
    public float getRotationDegrees() {
        return rotationDegrees;
    }

    /**
     * 取得碎片剩餘透明度比例。
     */
    public float getAlpha() {
        return Math.max(0f, remainingLife / maxLife);
    }
}
