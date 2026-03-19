package idv.kuan.studio.game.breakout.demo.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import idv.kuan.studio.game.breakout.demo.model.ItemType;

/**
 * 蝞∠? Breakout ?銝凋蝙?函??單?鞈???暹?嗚? */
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
     * 頛????脖葉?蝙?典???獢?     */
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
        backgroundMusic.setVolume(1f);
    }

    /**
     * ?剜?賜????拚????單???     */
    public void playBounce() {
        bounceSound.play(0.55f);
    }

    /**
     * ?剜?賜??賢摨???單???     */
    public void playMiss() {
        missSound.play(0.7f);
    }

    /**
     * ?剜?????單???     */
    public void playPickup(ItemType itemType) {
        switch (itemType) {
            case EXTRA_RESPAWN -> pickupLifeSound.play(0.75f);
            case BALL_DAMAGE -> pickupPowerSound.play(0.75f);
            case PADDLE_SCALE -> pickupWidthSound.play(0.75f);
        }
    }

    /**
     * ?剜?蝯??單???     */
    public void playVictory() {
        victorySound.play(0.8f);
    }

    /**
     * ?剜憭望?蝯??單???     */
    public void playDefeat() {
        defeatSound.play(0.8f);
    }

    /**
     * ???剜??單?銝血儐?啜?     */
    public void startBackgroundMusic() {
        if (!backgroundMusic.isPlaying()) {
            backgroundMusic.play();
        }
    }

    /**
     * 停止背景音樂，避免離開遊戲畫面後仍持續播放。
     */
    public void stopBackgroundMusic() {
        backgroundMusic.stop();
    }

    /**
     * ?????皞??踹?閮擃??唾?鞈?瘣拇???     */
    public void dispose() {
        stopBackgroundMusic();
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
