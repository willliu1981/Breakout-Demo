package idv.kuan.studio.game.breakout.demo;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;

public final class BreakoutAudio {
    private static final String BOUNCE_SOUND_PATH = "audio/bounce.wav";
    private static final String MISS_SOUND_PATH = "audio/miss.wav";

    private final Sound bounceSound;
    private final Sound missSound;

    public BreakoutAudio() {
        bounceSound = Gdx.audio.newSound(Gdx.files.internal(BOUNCE_SOUND_PATH));
        missSound = Gdx.audio.newSound(Gdx.files.internal(MISS_SOUND_PATH));
    }

    public void playBounce() {
        bounceSound.play(0.55f);
    }

    public void playMiss() {
        missSound.play(0.7f);
    }

    public void dispose() {
        bounceSound.dispose();
        missSound.dispose();
    }
}
