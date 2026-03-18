package idv.kuan.studio.game.breakout.demo.model;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;

/**
 * 表示單一磚塊的範圍、材質、顏色與生命值。
 */
public final class BrickBlock {
    private final Rectangle bounds;
    private final Color primaryColor;
    private final Color secondaryColor;
    private final BrickMaterial material;
    private final float rotationDegrees;
    private final int maxHitPoints;
    private int hitPoints;

    /**
     * 建立磚塊資料。
     */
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
    }

    /**
     * 取得磚塊範圍。
     */
    public Rectangle getBounds() {
        return bounds;
    }

    /**
     * 取得主要顏色。
     */
    public Color getPrimaryColor() {
        return primaryColor;
    }

    /**
     * 取得斜紋顏色。
     */
    public Color getSecondaryColor() {
        return secondaryColor;
    }

    /**
     * 取得磚塊材質。
     */
    public BrickMaterial getMaterial() {
        return material;
    }

    /**
     * 取得磚塊旋轉角度。
     */
    public float getRotationDegrees() {
        return rotationDegrees;
    }

    /**
     * 取得目前生命值。
     */
    public int getHitPoints() {
        return hitPoints;
    }

    /**
     * 取得最大生命值。
     */
    public int getMaxHitPoints() {
        return maxHitPoints;
    }

    /**
     * 判斷是否為硬質磚塊。
     */
    public boolean isHardMaterial() {
        return material == BrickMaterial.HARD;
    }

    /**
     * 套用傷害，若生命值歸零則回傳 true。
     */
    public boolean applyHit(int damage) {
        hitPoints -= damage;
        return hitPoints <= 0;
    }
}