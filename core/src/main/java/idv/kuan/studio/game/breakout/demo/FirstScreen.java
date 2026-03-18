package idv.kuan.studio.game.breakout.demo;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.FitViewport;

/**
 * 實際遊玩 Breakout 的主畫面。
 */
public class FirstScreen implements Screen {
    private static final Color WALL_COLOR = Color.valueOf("98c8ff");
    private static final Color PADDLE_COLOR = Color.valueOf("e8f5ff");
    private static final Color BALL_COLOR = Color.valueOf("fff0b3");
    private static final Color HUD_COLOR = Color.valueOf("d7f1ff");
    private static final Color OVERLAY_COLOR = new Color(0f, 0f, 0f, 0.55f);

    private final Main game;
    private final BreakoutSceneLayout layout;
    private final SpaceBackground background;
    private final BreakoutWorld world;
    private final BreakoutAudio audio;
    private final OrthographicCamera camera;
    private final FitViewport viewport;
    private final SpriteBatch batch;
    private final ShapeRenderer shapeRenderer;
    private final BitmapFont font;
    private final GlyphLayout glyphLayout;

    /**
     * 建立遊戲畫面與本局資源。
     */
    public FirstScreen(Main game) {
        this.game = game;
        layout = new BreakoutSceneLayout();
        background = new SpaceBackground(layout.getWorldWidth(), layout.getWorldHeight());
        world = new BreakoutWorld(layout);
        audio = new BreakoutAudio();
        camera = new OrthographicCamera();
        viewport = new FitViewport(layout.getWorldWidth(), layout.getWorldHeight(), camera);
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        font = FontSupport.createFont(56, HUD_COLOR, AppText.getAllDisplayTexts());
        glyphLayout = new GlyphLayout();
    }

    /**
     * 更新遊戲世界，並根據事件播放對應音效。
     */
    private void updateWorld(float delta) {
        if (world.isGameOver()) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                game.showLobbyScreen();
            }
            playPendingSounds();
            return;
        }

        float paddleDirection = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) {
            paddleDirection -= 1f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) {
            paddleDirection += 1f;
        }

        Float touchX = null;
        if (Gdx.input.isTouched()) {
            Vector2 pointer = viewport.unproject(new Vector2(Gdx.input.getX(), Gdx.input.getY()));
            touchX = pointer.x;
        }

        world.update(delta, paddleDirection, touchX, Gdx.input.isKeyJustPressed(Input.Keys.SPACE));
        playPendingSounds();
    }

    /**
     * 播放本幀累積的遊戲事件音效。
     */
    private void playPendingSounds() {
        if (world.consumeBounceEvent()) {
            audio.playBounce();
        }
        if (world.consumeMissEvent()) {
            audio.playMiss();
        }
        if (world.consumeVictoryEvent()) {
            audio.playVictory();
        }
        if (world.consumeDefeatEvent()) {
            audio.playDefeat();
        }
    }

    /**
     * 繪製牆壁。
     */
    private void renderWalls() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(WALL_COLOR);
        shapeRenderer.rect(0f, 0f, layout.getWallThickness(), layout.getWorldHeight());
        shapeRenderer.rect(
                layout.getWorldWidth() - layout.getWallThickness(),
                0f,
                layout.getWallThickness(),
                layout.getWorldHeight()
        );
        shapeRenderer.rect(0f, layout.getWorldHeight() - layout.getWallThickness(), layout.getWorldWidth(), layout.getWallThickness());
        shapeRenderer.end();
    }

    /**
     * 繪製剩餘磚塊。
     */
    private void renderBricks() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (BrickBlock brick : world.getBricks()) {
            shapeRenderer.setColor(brick.getColor());
            shapeRenderer.rect(brick.getBounds().x, brick.getBounds().y, brick.getBounds().width, brick.getBounds().height);
            shapeRenderer.setColor(1f, 1f, 1f, 0.18f);
            shapeRenderer.rect(brick.getBounds().x, brick.getBounds().y + brick.getBounds().height - 8f, brick.getBounds().width, 8f);
        }
        shapeRenderer.end();
    }

    /**
     * 繪製橫桿與球。
     */
    private void renderPaddleAndBall() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(PADDLE_COLOR);
        shapeRenderer.rect(
                world.getPaddleBounds().x,
                world.getPaddleBounds().y,
                world.getPaddleBounds().width,
                world.getPaddleBounds().height
        );
        shapeRenderer.setColor(0.72f, 0.88f, 1f, 0.35f);
        shapeRenderer.rect(
                world.getPaddleBounds().x,
                world.getPaddleBounds().y + world.getPaddleBounds().height - 8f,
                world.getPaddleBounds().width,
                8f
        );
        shapeRenderer.setColor(BALL_COLOR);
        shapeRenderer.circle(world.getBallCenter().x, world.getBallCenter().y, world.getBallRadius());
        shapeRenderer.end();
    }

    /**
     * 繪製遊戲中 HUD：分數、白球數與經過時間。
     */
    private void renderHud() {
        batch.begin();
        font.draw(batch, AppText.HUD_SCORE + world.getScore(), layout.getWallThickness() + 36f, layout.getWorldHeight() - layout.getWallThickness() - 36f);
        font.draw(batch, AppText.HUD_BALL + world.getCurrentBallCount() + "/" + world.getMaxBallCount(), layout.getWallThickness() + 36f, layout.getWallThickness() + 84f);
        font.draw(batch, AppText.HUD_TIME + formatElapsedTime(world.getElapsedTime()), layout.getWorldWidth() - 420f, layout.getWallThickness() + 84f);

        if (!world.isBallLaunched() && !world.isGameOver()) {
            glyphLayout.setText(font, AppText.HUD_LAUNCH);
            font.draw(
                    batch,
                    glyphLayout,
                    (layout.getWorldWidth() - glyphLayout.width) * 0.5f,
                    world.getPaddleBounds().y + 220f
            );
        }
        batch.end();
    }

    /**
     * 將經過秒數格式化為 MM:SS。
     */
    private String formatElapsedTime(float elapsedSeconds) {
        int totalSeconds = (int) elapsedSeconds;
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    /**
     * 繪製遊戲結束遮罩與結果文字。
     */
    private void renderGameOverOverlay() {
        if (!world.isGameOver()) {
            return;
        }

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(OVERLAY_COLOR);
        shapeRenderer.rect(0f, 0f, layout.getWorldWidth(), layout.getWorldHeight());
        shapeRenderer.end();

        String resultText = world.getResult() == GameResult.VICTORY
                ? AppText.RESULT_VICTORY
                : AppText.RESULT_DEFEAT;
        batch.begin();
        glyphLayout.setText(font, AppText.GAME_OVER);
        font.draw(batch, glyphLayout,
                (layout.getWorldWidth() - glyphLayout.width) * 0.5f,
                layout.getWorldHeight() * 0.58f);

        glyphLayout.setText(font, resultText);
        font.draw(batch, glyphLayout,
                (layout.getWorldWidth() - glyphLayout.width) * 0.5f,
                layout.getWorldHeight() * 0.52f);

        glyphLayout.setText(font, AppText.TOTAL_SCORE + world.getScore());
        font.draw(batch, glyphLayout,
                (layout.getWorldWidth() - glyphLayout.width) * 0.5f,
                layout.getWorldHeight() * 0.46f);

        glyphLayout.setText(font, AppText.BACK_TO_LOBBY);
        font.draw(batch, glyphLayout,
                (layout.getWorldWidth() - glyphLayout.width) * 0.5f,
                layout.getWorldHeight() * 0.4f);
        batch.end();
    }

    /**
     * 初始化攝影機與 viewport。
     */
    @Override
    public void show() {
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
        camera.position.set(layout.getWorldWidth() * 0.5f, layout.getWorldHeight() * 0.5f, 0f);
        camera.update();
    }

    /**
     * 更新與繪製每一幀畫面。
     */
    @Override
    public void render(float delta) {
        updateWorld(delta);

        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        viewport.apply();
        shapeRenderer.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);

        background.render(shapeRenderer);
        renderWalls();
        renderBricks();
        renderPaddleAndBall();
        renderHud();
        renderGameOverOverlay();
    }

    /**
     * 視窗尺寸改變時更新 viewport。
     */
    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    /**
     * 暫停時不需要額外處理。
     */
    @Override
    public void pause() {
    }

    /**
     * 恢復時不需要額外處理。
     */
    @Override
    public void resume() {
    }

    /**
     * 隱藏時不需要額外處理。
     */
    @Override
    public void hide() {
    }

    /**
     * 釋放遊戲畫面資源。
     */
    @Override
    public void dispose() {
        audio.dispose();
        shapeRenderer.dispose();
        batch.dispose();
        font.dispose();
    }
}
