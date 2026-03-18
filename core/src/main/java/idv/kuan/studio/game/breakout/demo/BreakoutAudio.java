package idv.kuan.studio.game.breakout.demo;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;

/**
 * 管理碰撞、落底與勝負音效。
 */
public final class BreakoutAudio {
    private static final String BOUNCE_SOUND_PATH = "audio/bounce.wav";
    private static final String MISS_SOUND_PATH = "audio/miss.wav";
    private static final String VICTORY_SOUND_PATH = "audio/victory.wav";
    private static final String DEFEAT_SOUND_PATH = "audio/defeat.wav";

    private final Sound bounceSound;
    private final Sound missSound;
    private final Sound victorySound;
    private final Sound defeatSound;

    /**
     * 載入本局會使用到的音效資源。
     */
    public BreakoutAudio() {
        bounceSound = Gdx.audio.newSound(Gdx.files.internal(BOUNCE_SOUND_PATH));
        missSound = Gdx.audio.newSound(Gdx.files.internal(MISS_SOUND_PATH));
        victorySound = Gdx.audio.newSound(Gdx.files.internal(VICTORY_SOUND_PATH));
        defeatSound = Gdx.audio.newSound(Gdx.files.internal(DEFEAT_SOUND_PATH));
    }

    /** 播放碰撞音效。 */
    public void playBounce() {
        bounceSound.play(0.55f);
    }

    /** 播放落底音效。 */
    public void playMiss() {
        missSound.play(0.7f);
    }

    /** 播放勝利音效。 */
    public void playVictory() {
        victorySound.play(0.8f);
    }

    /** 播放失敗音效。 */
    public void playDefeat() {
        defeatSound.play(0.8f);
    }

    /**
     * 釋放所有音效資源。
     */
    public void dispose() {
        bounceSound.dispose();
        missSound.dispose();
        victorySound.dispose();
        defeatSound.dispose();
    }
}
