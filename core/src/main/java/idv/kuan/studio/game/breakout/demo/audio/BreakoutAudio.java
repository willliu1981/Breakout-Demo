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
    private static final String PICKUP_SPLIT_SOUND_PATH = "audio/pickup-split.wav";
    private static final String PICKUP_BLAST_SOUND_PATH = "audio/pickup-blast.wav";
    private static final String BLAST_IMPACT_SOUND_PATH = "audio/blast-impact.wav";
    private static final String PICKUP_SPEED_SOUND_PATH = "audio/pickup-speed.wav";
    private static final String PICKUP_WIDTH_SOUND_PATH = "audio/pickup-width.wav";
    private static final String PICKUP_FULL_SOUND_PATH = "audio/pickup-full.wav";
    private static final String PICKUP_SHRINK_SOUND_PATH = "audio/pickup-shrink.wav";
    private static final String VICTORY_SOUND_PATH = "audio/victory.wav";
    private static final String DEFEAT_SOUND_PATH = "audio/defeat.wav";
    private static final String BGM_PATH = "audio/bgm.wav";
    private static final float BACKGROUND_MUSIC_VOLUME = 1f;

    private final Sound bounceSound;
    private final Sound missSound;
    private final Sound pickupLifeSound;
    private final Sound pickupPowerSound;
    private final Sound pickupSplitSound;
    private final Sound pickupBlastSound;
    private final Sound blastImpactSound;
    private final Sound pickupSpeedSound;
    private final Sound pickupWidthSound;
    private final Sound pickupFullSound;
    private final Sound pickupShrinkSound;
    private final Sound victorySound;
    private final Sound defeatSound;
    private final Music backgroundMusic;
    private boolean backgroundMusicFadingOut;
    private float backgroundMusicFadeSpeed;

    /**
     * 頛????脖葉?蝙?典???獢?     */
    public BreakoutAudio() {
        bounceSound = Gdx.audio.newSound(Gdx.files.internal(BOUNCE_SOUND_PATH));
        missSound = Gdx.audio.newSound(Gdx.files.internal(MISS_SOUND_PATH));
        pickupLifeSound = Gdx.audio.newSound(Gdx.files.internal(PICKUP_LIFE_SOUND_PATH));
        pickupPowerSound = Gdx.audio.newSound(Gdx.files.internal(PICKUP_POWER_SOUND_PATH));
        pickupSplitSound = Gdx.audio.newSound(Gdx.files.internal(PICKUP_SPLIT_SOUND_PATH));
        pickupBlastSound = Gdx.audio.newSound(Gdx.files.internal(PICKUP_BLAST_SOUND_PATH));
        blastImpactSound = Gdx.audio.newSound(Gdx.files.internal(BLAST_IMPACT_SOUND_PATH));
        pickupSpeedSound = Gdx.audio.newSound(Gdx.files.internal(PICKUP_SPEED_SOUND_PATH));
        pickupWidthSound = Gdx.audio.newSound(Gdx.files.internal(PICKUP_WIDTH_SOUND_PATH));
        pickupFullSound = Gdx.audio.newSound(Gdx.files.internal(PICKUP_FULL_SOUND_PATH));
        pickupShrinkSound = Gdx.audio.newSound(Gdx.files.internal(PICKUP_SHRINK_SOUND_PATH));
        victorySound = Gdx.audio.newSound(Gdx.files.internal(VICTORY_SOUND_PATH));
        defeatSound = Gdx.audio.newSound(Gdx.files.internal(DEFEAT_SOUND_PATH));
        backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal(BGM_PATH));
        backgroundMusic.setLooping(true);
        backgroundMusic.setVolume(BACKGROUND_MUSIC_VOLUME);
    }

    /**
     * ?剜?賜????拚????單???     */
    public void playBounce() {
        bounceSound.play(0.55f);
    }

    public void playBrickHit(int hitPoints) {
        switch (Math.max(1, Math.min(4, hitPoints))) {
            case 1 -> bounceSound.play(0.48f, 1.08f, 0f);
            case 2 -> bounceSound.play(0.56f, 0.9f, 0f);
            case 3 -> bounceSound.play(0.64f, 0.74f, 0f);
            case 4 -> bounceSound.play(0.72f, 0.58f, 0f);
            default -> bounceSound.play(0.55f);
        }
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
            case EXTRA_RESPAWN -> pickupLifeSound.play(0.75f, 1.14f, 0f);
            case BALL_DAMAGE -> pickupPowerSound.play(0.75f);
            case PADDLE_SCALE -> pickupWidthSound.play(0.75f);
            case PADDLE_FULL -> pickupFullSound.play(0.8f);
            case PADDLE_SHRINK -> pickupShrinkSound.play(0.75f);
            case BALL_SPLIT -> pickupSplitSound.play(0.75f);
            case BALL_BLAST -> pickupBlastSound.play(0.78f);
            case BALL_SPEED -> pickupSpeedSound.play(0.8f);
        }
    }

    public void playBlastImpact() {
        blastImpactSound.play(0.78f);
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
        backgroundMusicFadingOut = false;
        backgroundMusicFadeSpeed = 0f;
        backgroundMusic.setVolume(BACKGROUND_MUSIC_VOLUME);
        if (!backgroundMusic.isPlaying()) {
            backgroundMusic.play();
        }
    }

    public void fadeOutBackgroundMusic(float durationSeconds) {
        if (!backgroundMusic.isPlaying()) {
            return;
        }
        backgroundMusicFadingOut = true;
        backgroundMusicFadeSpeed = durationSeconds <= 0f
                ? BACKGROUND_MUSIC_VOLUME
                : BACKGROUND_MUSIC_VOLUME / durationSeconds;
    }

    public void update(float delta) {
        if (!backgroundMusicFadingOut || !backgroundMusic.isPlaying()) {
            return;
        }
        float nextVolume = Math.max(0f, backgroundMusic.getVolume() - backgroundMusicFadeSpeed * delta);
        backgroundMusic.setVolume(nextVolume);
        if (nextVolume <= 0f) {
            stopBackgroundMusic();
        }
    }

    /**
     * 停止背景音樂，避免離開遊戲畫面後仍持續播放。
     */
    public void stopBackgroundMusic() {
        backgroundMusicFadingOut = false;
        backgroundMusicFadeSpeed = 0f;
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
        pickupSplitSound.dispose();
        pickupBlastSound.dispose();
        blastImpactSound.dispose();
        pickupSpeedSound.dispose();
        pickupWidthSound.dispose();
        pickupFullSound.dispose();
        pickupShrinkSound.dispose();
        victorySound.dispose();
        defeatSound.dispose();
        backgroundMusic.dispose();
    }
}
