package idv.kuan.studio.game.breakout.demo.persistence;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ScoreRepository {
    private static final String SCORE_PATH = "save/score.xml";
    private static final Pattern TOTAL_SCORE_PATTERN =
            Pattern.compile("<totalScore>(\\d+)</totalScore>");

    private int totalScore;

    public ScoreRepository() {
        totalScore = loadTotalScore();
    }

    public int getTotalScore() {
        return totalScore;
    }

    public void addScore(int score) {
        if (score <= 0) {
            return;
        }
        totalScore += score;
        save();
    }

    private int loadTotalScore() {
        try {
            FileHandle file = getScoreFile();
            if (!file.exists()) {
                ensureParentDirectory(file);
                writeFile(file, buildXml(0));
                return 0;
            }

            String content = file.readString("UTF-8");
            Matcher matcher = TOTAL_SCORE_PATTERN.matcher(content);
            if (matcher.find()) {
                return Integer.parseInt(matcher.group(1));
            }
        } catch (Exception exception) {
            logError("Failed to load score file; using default score.", exception);
        }
        return 0;
    }

    private void save() {
        try {
            FileHandle file = getScoreFile();
            ensureParentDirectory(file);
            writeFile(file, buildXml(totalScore));
        } catch (Exception exception) {
            logError("Failed to persist score file.", exception);
        }
    }

    private void ensureParentDirectory(FileHandle file) {
        FileHandle parent = file.parent();
        if (parent == null) {
            return;
        }
        if (!parent.exists()) {
            parent.mkdirs();
        }
        if (!parent.exists()) {
            throw new IllegalStateException("Failed to create score directory: " + file.path());
        }
    }

    private void writeFile(FileHandle file, String content) {
        try {
            file.writeString(content, false, "UTF-8");
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to save score file: " + file.path(), exception);
        }
    }

    private FileHandle getScoreFile() {
        return Gdx.files.local(SCORE_PATH);
    }

    private String buildXml(int score) {
        return String.format("""
                <?xml version="1.0" encoding="UTF-8"?>
                <scoreData>
                    <totalScore>%d</totalScore>
                </scoreData>
                """, score);
    }

    private void logError(String message, Exception exception) {
        if (Gdx.app != null) {
            Gdx.app.error("ScoreRepository", message, exception);
        }
    }
}
