package idv.kuan.studio.game.breakout.demo;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public final class AppConfig {
    private static final String CONFIG_PATH = "data/config/app.properties";
    private static final Properties PROPERTIES = loadProperties();

    public static final String WINDOW_TITLE = getString("window.title", "Breakout Demo");
    public static final int WINDOW_WIDTH = getInt("window.width", 768);
    public static final int WINDOW_HEIGHT = getInt("window.height", 1024);
    public static final String WELCOME_MESSAGE =
            getString("screen.welcomeMessage", "\u7b2c\u4e00\u500bDemo\u904a\u6232 Breakout!");
    public static final int GAME_LIVES = getInt("game.lives", 1);
    public static final float WALL_THICKNESS = getFloat("game.wallThickness", 24f);
    public static final float PADDLE_WIDTH_RATIO = getFloat("game.paddleWidthRatio", 0.1f);
    public static final float PADDLE_HEIGHT = getFloat("game.paddleHeight", 18f);
    public static final float PADDLE_BOTTOM_MARGIN = getFloat("game.paddleBottomMargin", 72f);
    public static final float BALL_SIZE_RATIO_TO_PADDLE = getFloat("game.ballSizeRatioToPaddle", 0.1f);
    public static final int BRICK_ROWS = getInt("game.brickRows", 8);
    public static final int BRICK_COLUMNS = getInt("game.brickColumns", 10);
    public static final float BRICK_TOP_MARGIN = getFloat("game.brickTopMargin", 132f);
    public static final float BRICK_SIDE_MARGIN = getFloat("game.brickSideMargin", 48f);
    public static final float BRICK_HEIGHT = getFloat("game.brickHeight", 28f);
    public static final float BRICK_GAP = getFloat("game.brickGap", 10f);

    private AppConfig() {
    }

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

    private static String getString(String key, String defaultValue) {
        return PROPERTIES.getProperty(key, defaultValue);
    }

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
