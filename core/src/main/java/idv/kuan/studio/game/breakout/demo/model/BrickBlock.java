package idv.kuan.studio.game.breakout.demo.model;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/**
 * 遊戲中的磚塊資料，包含外觀、耐久與第六關用的動態狀態。
 */
public final class BrickBlock {
    private final Rectangle bounds;
    private final Color primaryColor;
    private final Color secondaryColor;
    private final BrickMaterial material;
    private final int maxHitPoints;
    private final Vector2 velocity;
    private float rotationDegrees;
    private float angularVelocityDegrees;
    private int hitPoints;
    private boolean movable;
    private boolean autoRotating;

    public BrickBlock(
            Rectangle bounds,
            Color primaryColor,
            Color secondaryColor,
            BrickMaterial material,
            float rotationDegrees,
            int hitPoints
    ) {
        this.bounds = new Rectangle(bounds);
        this.primaryColor = new Color(primaryColor);
        this.secondaryColor = new Color(secondaryColor);
        this.material = material;
        this.rotationDegrees = rotationDegrees;
        this.maxHitPoints = hitPoints;
        this.hitPoints = hitPoints;
        this.velocity = new Vector2();
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public Color getPrimaryColor() {
        return primaryColor;
    }

    public Color getSecondaryColor() {
        return secondaryColor;
    }

    public BrickMaterial getMaterial() {
        return material;
    }

    public float getRotationDegrees() {
        return rotationDegrees;
    }

    public void setRotationDegrees(float rotationDegrees) {
        this.rotationDegrees = rotationDegrees;
    }

    public float getAngularVelocityDegrees() {
        return angularVelocityDegrees;
    }

    public void setAngularVelocityDegrees(float angularVelocityDegrees) {
        this.angularVelocityDegrees = angularVelocityDegrees;
    }

    public int getHitPoints() {
        return hitPoints;
    }

    public int getMaxHitPoints() {
        return maxHitPoints;
    }

    public boolean isHardMaterial() {
        return material.isReinforced();
    }

    public boolean applyHit(int damage) {
        hitPoints -= damage;
        return hitPoints <= 0;
    }

    public Vector2 getVelocity() {
        return velocity;
    }

    public boolean isMovable() {
        return movable;
    }

    public void setMovable(boolean movable) {
        this.movable = movable;
    }

    public boolean isAutoRotating() {
        return autoRotating;
    }

    public void setAutoRotating(boolean autoRotating) {
        this.autoRotating = autoRotating;
    }
}
