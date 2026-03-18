package idv.kuan.studio.game.breakout.demo.config;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 從 XML 載入可調整的遊戲平衡參數。
 */
public final class GameBalanceConfig {
    private static final String CONFIG_PATH = "data/config/gameplay.xml";
    private static final Document DOCUMENT = loadDocument();

    public static final int BRICK_ROWS = getInt("brickRows", 1);
    public static final int BASE_BRICK_HIT_POINTS = getInt("baseBrickHitPoints", 1);
    public static final int BASE_RESPAWNS = getInt("baseRespawns", 5);
    public static final float BALL_SPEED = getFloat("ballSpeed", 1500f);
    public static final float PADDLE_SPEED = getFloat("paddleSpeed", 1600f);
    public static final float LAUNCH_ANGLE_LIMIT = getFloat("launchAngleLimit", 45f);
    public static final float HARD_BRICK_CHANCE = getFloat("hardBrickChance", 0.5f);
    public static final int HARD_BRICK_HIT_POINTS = getInt("hardBrickHitPoints", 2);
    public static final float ITEM_DROP_CHANCE = getFloat("itemDropChance", 0.8f);
    public static final float ITEM_FALL_SPEED = getFloat("itemFallSpeed", 720f);
    public static final int EXTRA_RESPAWN_GAIN = getInt("extraRespawnGain", 1);
    public static final int BALL_DAMAGE_GAIN = getInt("ballDamageGain", 1);
    public static final int MAX_BALL_DAMAGE = getInt("maxBallDamage", 3);
    public static final float PADDLE_SCALE_GAIN = getFloat("paddleScaleGain", 1f);
    public static final float MAX_PADDLE_SCALE = getFloat("maxPaddleScale", 3f);
    public static final float ITEM_SIZE = getFloat("itemSize", 52f);
    public static final int LEVEL_TWO_BRICK_COUNT = getInt("levelTwoBrickCount", 14);
    public static final float LEVEL_TWO_ROTATION_MIN = getFloat("levelTwoRotationMin", -38f);
    public static final float LEVEL_TWO_ROTATION_MAX = getFloat("levelTwoRotationMax", 38f);

    /**
     * 避免建立設定實例。
     */
    private GameBalanceConfig() {
    }

    /**
     * 載入 XML 文件，若缺失則中止啟動。
     */
    private static Document loadDocument() {
        Path path = Paths.get(CONFIG_PATH);
        if (!Files.exists(path)) {
            throw new IllegalStateException("Missing gameplay config: " + path);
        }

        try {
            Document document = DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder()
                    .parse(path.toFile());
            document.getDocumentElement().normalize();
            return document;
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to load gameplay config: " + path, exception);
        }
    }

    /**
     * 讀取 XML 中的單一節點文字。
     */
    private static String getText(String tagName, String defaultValue) {
        Element element = (Element) DOCUMENT.getDocumentElement().getElementsByTagName(tagName).item(0);
        if (element == null) {
            return defaultValue;
        }
        String value = element.getTextContent();
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }

    /**
     * 讀取整數設定。
     */
    private static int getInt(String tagName, int defaultValue) {
        return Integer.parseInt(getText(tagName, Integer.toString(defaultValue)));
    }

    /**
     * 讀取浮點數設定。
     */
    private static float getFloat(String tagName, float defaultValue) {
        return Float.parseFloat(getText(tagName, Float.toString(defaultValue)));
    }
}