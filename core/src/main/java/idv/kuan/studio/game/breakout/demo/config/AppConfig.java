package idv.kuan.studio.game.breakout.demo.config;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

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
    public static final int BRICK_COLUMNS = getInt("game.brickColumns", 10);
    public static final float BRICK_TOP_MARGIN = getFloat("game.brickTopMargin", 264f);
    public static final float BRICK_SIDE_MARGIN = getFloat("game.brickSideMargin", 96f);
    public static final float BRICK_HEIGHT = getFloat("game.brickHeight", 56f);
    public static final float BRICK_GAP = getFloat("game.brickGap", 20f);
    public static final float BACKGROUND_PLANET_FRONT_SCALE_MIN = getFloat("background.planet.frontScaleMin", 0.62f);
    public static final float BACKGROUND_PLANET_FRONT_SCALE_RANGE = getFloat("background.planet.frontScaleRange", 0.6f);
    public static final float BACKGROUND_PLANET_ORBIT_SPEED_SCALE = getFloat("background.planet.orbitSpeedScale", 0.05f);
    public static final int BACKGROUND_PLANET_COUNT_MIN = getInt("background.planet.countMin", 1);
    public static final int BACKGROUND_PLANET_COUNT_MAX = getInt("background.planet.countMax", 5);
    public static final float BACKGROUND_MENU_PLANET_SCALE = getFloat("background.menu.planetScale", 0.5f);
    public static final float BACKGROUND_MENU_METEOR_INTERVAL_MIN = getFloat("background.menu.meteorIntervalMin", 5f);
    public static final float BACKGROUND_MENU_METEOR_INTERVAL_MAX = getFloat("background.menu.meteorIntervalMax", 10f);
    public static final float BACKGROUND_MENU_METEOR_SPEED_MIN = getFloat("background.menu.meteorSpeedMin", 1200f);
    public static final float BACKGROUND_MENU_METEOR_SPEED_MAX = getFloat("background.menu.meteorSpeedMax", 1700f);
    public static final float BACKGROUND_MENU_METEOR_LENGTH_MIN = getFloat("background.menu.meteorLengthMin", 140f);
    public static final float BACKGROUND_MENU_METEOR_LENGTH_MAX = getFloat("background.menu.meteorLengthMax", 260f);

    private AppConfig() {
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream inputStream = openConfigStream()) {
            if (inputStream == null) {
                return properties;
            }
            properties.load(inputStream);
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to load config: " + CONFIG_PATH, exception);
        }
        return properties;
    }

    private static InputStream openConfigStream() throws IOException {
        if (Gdx.files != null) {
            FileHandle file = Gdx.files.internal(CONFIG_PATH);
            if (file.exists()) {
                return file.read();
            }
        }

        InputStream classpathStream = AppConfig.class.getClassLoader().getResourceAsStream(CONFIG_PATH);
        if (classpathStream != null) {
            return classpathStream;
        }

        java.io.File localFile = new java.io.File(CONFIG_PATH);
        if (localFile.exists()) {
            return new FileInputStream(localFile);
        }
        return null;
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
