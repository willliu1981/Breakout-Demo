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
    public static final int WINDOW_WIDTH = getInt("window.width", 1000);
    public static final int WINDOW_HEIGHT = getInt("window.height", 2000);
    public static final String WELCOME_MESSAGE = getString("screen.welcomeMessage", "\u7b2c\u4e00\u500bDemo\u904a\u6232 Breakout!");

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
}
