package idv.kuan.studio.game.breakout.demo.model;

/**
 * 定義磚塊材質與對應硬度。
 */
public enum BrickMaterial {
    NORMAL(1),
    HARD(2),
    REINFORCED(3),
    FORTIFIED(4);

    private final int hitPoints;

    BrickMaterial(int hitPoints) {
        this.hitPoints = hitPoints;
    }

    public int getHitPoints() {
        return hitPoints;
    }

    public boolean isReinforced() {
        return hitPoints > 1;
    }
}
