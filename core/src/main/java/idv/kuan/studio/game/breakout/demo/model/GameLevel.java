package idv.kuan.studio.game.breakout.demo.model;

/**
 * 定義可遊玩的關卡種類。
 */
public enum GameLevel {
    LEVEL_ONE("第一關", "經典磚牆"),
    LEVEL_TWO("第二關", "散佈斜角磚塊");

    private final String title;
    private final String subtitle;

    /**
     * 建立關卡顯示資訊。
     */
    GameLevel(String title, String subtitle) {
        this.title = title;
        this.subtitle = subtitle;
    }

    /**
     * 取得關卡名稱。
     */
    public String getTitle() {
        return title;
    }

    /**
     * 取得關卡副標題。
     */
    public String getSubtitle() {
        return subtitle;
    }
}