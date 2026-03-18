package idv.kuan.studio.game.breakout.demo.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * 集中管理遊戲與視窗設定。
 */
public final class AppConfig {
    private static final String CONFIG_PATH = "data/config/app.properties";
    private static final Properties PROPERTIES = loadProperties();

    public static final String WINDOW_TITLE = getString("window.title", "Breakout Demo");
    public static final int WINDOW_WIDTH = getInt("window.width", 1536);
    public static final int WINDOW_HEIGHT = getInt("window.height", 2048);
    public static final float WALL_THICKNESS = getFloat("game.wallThickness", 48f);
    public static final float PADDLE_WIDTH_RATIO = getFloat("game.paddleWidthRatio", 0.1f);
    public static final float PADDLE_HEIGHT = getFloat("game.paddleHeight", 36f);
    public static final float PADDLE_BOTTOM_MARGIN = getFloat("game.paddleBottomMargin", 144f);
    public static final float BALL_SIZE_RATIO_TO_PADDLE = getFloat("game.ballSizeRatioToPaddle", 0.1f);
    public static final int BRICK_ROWS = getInt("game.brickRows", 8);
    public static final int BRICK_COLUMNS = getInt("game.brickColumns", 10);
    public static final float BRICK_TOP_MARGIN = getFloat("game.brickTopMargin", 264f);
    public static final float BRICK_SIDE_MARGIN = getFloat("game.brickSideMargin", 96f);
    public static final float BRICK_HEIGHT = getFloat("game.brickHeight", 56f);
    public static final float BRICK_GAP = getFloat("game.brickGap", 20f);
    public static final int BRICK_HIT_POINTS = getInt("game.brickHitPoints", 1);
    public static final int BALL_RESPAWNS = getInt("game.ballRespawns", 3);
    public static final float BALL_SPEED = getFloat("game.ballSpeed", 1500f);
    public static final float PADDLE_SPEED = getFloat("game.paddleSpeed", 1600f);
    public static final float LAUNCH_ANGLE_LIMIT = getFloat("game.launchAngleLimit", 45f);

    /**
     * 避免被建立實例。
     */
    private AppConfig() {
    }

    /**
     * 從根目錄設定檔載入屬性。
     */
    private static Properties loadProperties() {
        Properties properties = new Properties();
        Path path = Paths.get(CONFIG_PATH);
        if (!Files.exists(path)) {
            return properties;
        }

        try (InputStream inputStream = Files.newInputStream(path)) {
            properties.load(inputStream);
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to load config: " + path, exception);
        }
        return properties;
    }

    /**
     * 讀取字串設定，若不存在則回傳預設值。
     */
    private static String getString(String key, String defaultValue) {
        return PROPERTIES.getProperty(key, defaultValue);
    }

    /**
     * 讀取整數設定，若不存在則回傳預設值。
     */
    private static int getInt(String key, int defaultValue) {
        String value = PROPERTIES.getProperty(key);
        if (value == null) {
            return defaultValue;
        }

        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalStateException("Invalid integer for config key: " + key, exception);
        }
    }

    /**
     * 讀取浮點數設定，若不存在則回傳預設值。
     */
    private static float getFloat(String key, float defaultValue) {
        String value = PROPERTIES.getProperty(key);
        if (value == null) {
            return defaultValue;
        }

        try {
            return Float.parseFloat(value.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalStateException("Invalid float for config key: " + key, exception);
        }
    }
}
