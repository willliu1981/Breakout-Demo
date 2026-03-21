package idv.kuan.studio.game.breakout.demo.model;

/**
 * 遊戲關卡定義。
 */
public enum GameLevel {
    LEVEL_ONE("第一關", "經典磚牆"),
    LEVEL_TWO("第二關", "散佈斜角磚塊"),
    LEVEL_THREE("第三關", "六排高硬度磚牆"),
    LEVEL_FOUR("第四關", "鋼陣錯角試煉"),
    LEVEL_FIVE("第五關", "加速與爆炸試煉"),
    LEVEL_SIX("第六關", "旋轉鋼陣"),
    LEVEL_SEVEN("第七關", "綜合演練");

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
