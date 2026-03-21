package idv.kuan.studio.game.breakout.demo.model;

/**
 * 定義可遊玩的關卡種類。
 */
public enum GameLevel {
    LEVEL_ONE("第一關", "經典磚牆"),
    LEVEL_TWO("第二關", "散佈斜角磚塊"),
    LEVEL_THREE("第三關", "六排高硬度磚牆"),
    LEVEL_FOUR("第四關", "旋角鋼陣"),
    LEVEL_FIVE("第五關", "分裂與爆炸試煉");

    private final String title;
    private final String subtitle;

    GameLevel(String title, String subtitle) {
        this.title = title;
        this.subtitle = subtitle;
    }

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }
}
