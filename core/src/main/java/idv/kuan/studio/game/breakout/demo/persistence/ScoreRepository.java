package idv.kuan.studio.game.breakout.demo.persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 負責讀寫累計分數，並將資料保存到 data 目錄下。
 */
public final class ScoreRepository {
    private static final String SCORE_PATH = "data/save/score.xml";
    private static final Pattern TOTAL_SCORE_PATTERN =
            Pattern.compile("<totalScore>(\\d+)</totalScore>");

    private int totalScore;

    /**
     * 建立分數儲存庫並載入既有累計分數。
     */
    public ScoreRepository() {
        totalScore = loadTotalScore();
    }

    /**
     * 取得目前已保存的累計總分。
     */
    public int getTotalScore() {
        return totalScore;
    }

    /**
     * 將一局分數累加到總分並立刻保存。
     */
    public void addScore(int score) {
        if (score <= 0) {
            return;
        }
        totalScore += score;
        save();
    }

    /**
     * 從 XML 檔案載入總分，若檔案不存在則建立預設內容。
     */
    private int loadTotalScore() {
        Path path = Paths.get(SCORE_PATH);
        if (!Files.exists(path)) {
            ensureParentDirectory(path);
            writeFile(path, buildXml(0));
            return 0;
        }

        try {
            String content = Files.readString(path, StandardCharsets.UTF_8);
            Matcher matcher = TOTAL_SCORE_PATTERN.matcher(content);
            if (matcher.find()) {
                return Integer.parseInt(matcher.group(1));
            }
            return 0;
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to load score file: " + path, exception);
        }
    }

    /**
     * 將目前總分保存回 XML 檔案。
     */
    private void save() {
        Path path = Paths.get(SCORE_PATH);
        ensureParentDirectory(path);
        writeFile(path, buildXml(totalScore));
    }

    /**
     * 確保保存路徑的父目錄存在。
     */
    private void ensureParentDirectory(Path path) {
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to create score directory: " + path, exception);
        }
    }

    /**
     * 寫入 XML 內容。
     */
    private void writeFile(Path path, String content) {
        try {
            Files.writeString(path, content, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to save score file: " + path, exception);
        }
    }

    /**
     * 建立分數保存用的 XML 字串。
     */
    private String buildXml(int score) {
        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <scoreData>
                    <!-- totalScore：所有對局累計的總分 -->
                    <totalScore>%d</totalScore>
                </scoreData>
                """.formatted(score);
    }
}
