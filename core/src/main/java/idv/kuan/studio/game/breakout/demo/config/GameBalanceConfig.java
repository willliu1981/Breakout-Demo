package idv.kuan.studio.game.breakout.demo.config;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;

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
    public static final float BALL_DAMAGE_DURATION = getFloat("ballDamageDuration", 10f);
    public static final float PADDLE_SCALE_GAIN = getFloat("paddleScaleGain", 1f);
    public static final float PADDLE_SHRINK_GAIN = getFloat("paddleShrinkGain", 0.35f);
    public static final float MAX_PADDLE_SCALE = getFloat("maxPaddleScale", 3f);
    public static final float MIN_PADDLE_SCALE = getFloat("minPaddleScale", 0.65f);
    public static final float ITEM_SIZE = getFloat("itemSize", 52f);
    public static final int LEVEL_TWO_BRICK_COUNT = getInt("levelTwoBrickCount", 14);
    public static final float LEVEL_TWO_ROTATION_MIN = getFloat("levelTwoRotationMin", -38f);
    public static final float LEVEL_TWO_ROTATION_MAX = getFloat("levelTwoRotationMax", 38f);
    public static final int LEVEL_THREE_ROWS = getInt("levelThreeRows", 6);
    public static final int LEVEL_FOUR_ROWS = getInt("levelFourRows", 6);
    public static final int LEVEL_FIVE_ROWS = getInt("levelFiveRows", 6);
    public static final int LEVEL_SIX_BRICK_COUNT = getInt("levelSixBrickCount", 30);
    public static final float LEVEL_SIX_AUTO_ROTATE_CHANCE = getFloat("levelSixAutoRotateChance", 0.1f);
    public static final float LEVEL_SIX_MOVABLE_HARD_CHANCE = getFloat("levelSixMovableHardChance", 0.5f);
    public static final int LEVEL_SEVEN_ROWS = getInt("levelSevenRows", 9);
    public static final int SPLIT_BALL_COUNT = getInt("splitBallCount", 3);
    public static final float SPLIT_BALL_SCALE = getFloat("splitBallScale", 0.6f);
    public static final float BLAST_RADIUS = getFloat("blastRadius", 190f);
    public static final float SPEED_BALL_SCALE = getFloat("speedBallScale", 0.8f);
    public static final float SPEED_BALL_MULTIPLIER = getFloat("speedBallMultiplier", 1.5f);
    public static final float FULL_PADDLE_DURATION = getFloat("fullPaddleDuration", 10f);
    public static final float BRICK_LINEAR_FRICTION = getFloat("brickLinearFriction", 0.9f);
    public static final float BRICK_BOUNCE_FACTOR = getFloat("brickBounceFactor", 0.82f);
    public static final float BRICK_MIN_SPEED = getFloat("brickMinSpeed", 18f);
    public static final float BRICK_IMPACT_IMPULSE = getFloat("brickImpactImpulse", 420f);
    public static final float BRICK_ROTATION_SPEED_MIN = getFloat("brickRotationSpeedMin", 24f);
    public static final float BRICK_ROTATION_SPEED_MAX = getFloat("brickRotationSpeedMax", 58f);

    /**
     * 避免建立設定實例。
     */
    private GameBalanceConfig() {
    }

    /**
     * 載入 XML 文件，若缺失則中止啟動。
     */
    private static Document loadDocument() {
        FileHandle file = Gdx.files.internal(CONFIG_PATH);
        if (!file.exists()) {
            logError("Missing gameplay config; using built-in defaults: " + file.path(), null);
            return null;
        }

        try (var inputStream = file.read()) {
            Document document = DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder()
                    .parse(inputStream);
            document.getDocumentElement().normalize();
            return document;
        } catch (Exception exception) {
            logError("Failed to load gameplay config; using built-in defaults: " + file.path(), exception);
            return null;
        }
    }

    /**
     * 讀取 XML 中的單一節點文字。
     */
    private static String getText(String tagName, String defaultValue) {
        if (DOCUMENT == null) {
            return defaultValue;
        }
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

    private static void logError(String message, Exception exception) {
        if (Gdx.app != null) {
            Gdx.app.error("GameBalanceConfig", message, exception);
        }
    }
}
