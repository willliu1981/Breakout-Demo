package idv.kuan.studio.game.breakout.demo.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import idv.kuan.studio.game.breakout.demo.model.ItemType;

/**
 * 管理 Breakout 遊戲中使用的音效資源與播放控制。
 */
public final class BreakoutAudio {
    private static final String BOUNCE_SOUND_PATH = "audio/bounce.wav";
    private static final String MISS_SOUND_PATH = "audio/miss.wav";
    private static final String PICKUP_LIFE_SOUND_PATH = "audio/pickup-life.wav";
    private static final String PICKUP_POWER_SOUND_PATH = "audio/pickup-power.wav";
    private static final String PICKUP_WIDTH_SOUND_PATH = "audio/pickup-width.wav";
    private static final String VICTORY_SOUND_PATH = "audio/victory.wav";
    private static final String DEFEAT_SOUND_PATH = "audio/defeat.wav";
    private static final String BGM_PATH = "audio/bgm.wav";

    private final Sound bounceSound;
    private final Sound missSound;
    private final Sound pickupLifeSound;
    private final Sound pickupPowerSound;
    private final Sound pickupWidthSound;
    private final Sound victorySound;
    private final Sound defeatSound;
    private final Music backgroundMusic;

    /**
     * 載入所有遊戲中會使用到的音效檔案。
     */
    public BreakoutAudio() {
        bounceSound = Gdx.audio.newSound(Gdx.files.internal(BOUNCE_SOUND_PATH));
        missSound = Gdx.audio.newSound(Gdx.files.internal(MISS_SOUND_PATH));
        pickupLifeSound = Gdx.audio.newSound(Gdx.files.internal(PICKUP_LIFE_SOUND_PATH));
        pickupPowerSound = Gdx.audio.newSound(Gdx.files.internal(PICKUP_POWER_SOUND_PATH));
        pickupWidthSound = Gdx.audio.newSound(Gdx.files.internal(PICKUP_WIDTH_SOUND_PATH));
        victorySound = Gdx.audio.newSound(Gdx.files.internal(VICTORY_SOUND_PATH));
        defeatSound = Gdx.audio.newSound(Gdx.files.internal(DEFEAT_SOUND_PATH));
        backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal(BGM_PATH));
        backgroundMusic.setLooping(true);
        backgroundMusic.setVolume(0.38f);
    }

    /**
     * 播放白球撞擊物體時的音效。
     */
    public void playBounce() {
        bounceSound.play(0.55f);
    }

    /**
     * 播放白球落到底部時的音效。
     */
    public void playMiss() {
        missSound.play(0.7f);
    }

    /**
     * 播放吃到道具時的音效。
     */
    public void playPickup(ItemType itemType) {
        switch (itemType) {
            case EXTRA_RESPAWN -> pickupLifeSound.play(0.75f);
            case BALL_DAMAGE -> pickupPowerSound.play(0.75f);
            case PADDLE_SCALE -> pickupWidthSound.play(0.75f);
        }
    }

    /**
     * 播放勝利結算音效。
     */
    public void playVictory() {
        victorySound.play(0.8f);
    }

    /**
     * 播放失敗結算音效。
     */
    public void playDefeat() {
        defeatSound.play(0.8f);
    }

    /**
     * 開始播放背景音樂並循環。
     */
    public void startBackgroundMusic() {
        if (!backgroundMusic.isPlaying()) {
            backgroundMusic.play();
        }
    }

    /**
     * 釋放所有音效資源，避免記憶體與音訊資源洩漏。
     */
    public void dispose() {
        bounceSound.dispose();
        missSound.dispose();
        pickupLifeSound.dispose();
        pickupPowerSound.dispose();
        pickupWidthSound.dispose();
        victorySound.dispose();
        defeatSound.dispose();
        backgroundMusic.dispose();
    }
}
