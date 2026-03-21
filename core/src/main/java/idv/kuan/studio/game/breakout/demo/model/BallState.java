package idv.kuan.studio.game.breakout.demo.model;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;

/**
 * 定義場上單顆白球的狀態。
 */
public final class BallState {
    public enum VisualStyle {
        NORMAL,
        FIRE,
        SPEED
    }

    private final Vector2 center;
    private final Vector2 velocity;
    private final Color colorTint;
    private float radiusScale;
    private float speedMultiplier;
    private VisualStyle visualStyle;
    private int damage;
    private boolean explosive;
    private boolean split;

    public BallState(
            Vector2 center,
            Vector2 velocity,
            int damage,
            float radiusScale,
            float speedMultiplier,
            VisualStyle visualStyle,
            Color colorTint
    ) {
        this.center = new Vector2(center);
        this.velocity = new Vector2(velocity);
        this.damage = damage;
        this.radiusScale = radiusScale;
        this.speedMultiplier = speedMultiplier;
        this.visualStyle = visualStyle;
        this.colorTint = new Color(colorTint);
        this.explosive = false;
        this.split = false;
    }

    public BallState copy() {
        BallState copy = new BallState(center, velocity, damage, radiusScale, speedMultiplier, visualStyle, colorTint);
        copy.setExplosive(explosive);
        copy.setSplit(split);
        return copy;
    }

    public Vector2 getCenter() {
        return center;
    }

    public Vector2 getVelocity() {
        return velocity;
    }

    public int getDamage() {
        return damage;
    }

    public void setDamage(int damage) {
        this.damage = damage;
    }

    public float getRadiusScale() {
        return radiusScale;
    }

    public void setRadiusScale(float radiusScale) {
        this.radiusScale = radiusScale;
    }

    public float getSpeedMultiplier() {
        return speedMultiplier;
    }

    public void setSpeedMultiplier(float speedMultiplier) {
        this.speedMultiplier = speedMultiplier;
    }

    public VisualStyle getVisualStyle() {
        return visualStyle;
    }

    public void setVisualStyle(VisualStyle visualStyle) {
        this.visualStyle = visualStyle;
    }

    public Color getColorTint() {
        return colorTint;
    }

    public void setColorTint(Color colorTint) {
        this.colorTint.set(colorTint);
    }

    public boolean isExplosive() {
        return explosive;
    }

    public void setExplosive(boolean explosive) {
        this.explosive = explosive;
    }

    public boolean isSplit() {
        return split;
    }

    public void setSplit(boolean split) {
        this.split = split;
    }
}
