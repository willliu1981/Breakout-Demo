package idv.kuan.studio.game.breakout.demo;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.FitViewport;

/** First screen of the application. Displayed after the application is created. */
public class FirstScreen implements Screen {
    private static final Color WALL_COLOR = Color.valueOf("98c8ff");
    private static final Color PADDLE_COLOR = Color.valueOf("e8f5ff");
    private static final Color BALL_COLOR = Color.valueOf("fff0b3");
    private static final Color HUD_COLOR = Color.valueOf("d7f1ff");
    private static final Color OVERLAY_COLOR = new Color(0f, 0f, 0f, 0.55f);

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

    public FirstScreen() {
        layout = new BreakoutSceneLayout();
        background = new SpaceBackground(layout.getWorldWidth(), layout.getWorldHeight());
        world = new BreakoutWorld(layout);
        audio = new BreakoutAudio();
        camera = new OrthographicCamera();
        viewport = new FitViewport(layout.getWorldWidth(), layout.getWorldHeight(), camera);
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        font = createFont();
        glyphLayout = new GlyphLayout();
        font.setColor(HUD_COLOR);
    }

    private BitmapFont createFont() {
        FreeTypeFontGenerator generator =
                new FreeTypeFontGenerator(Gdx.files.internal("font/SourceHanSansCN-Regular.otf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter =
                new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 56;
        parameter.characters = FreeTypeFontGenerator.DEFAULT_CHARS
                + "Breakout Demo\u5206\u6578\u91cd\u751f\u6309\u7a7a\u767d\u9375\u767c\u5c04\u904a\u6232\u7d50\u675f";
        parameter.minFilter = Texture.TextureFilter.Linear;
        parameter.magFilter = Texture.TextureFilter.Linear;

        BitmapFont generatedFont = generator.generateFont(parameter);
        generator.dispose();
        return generatedFont;
    }

    private void updateWorld(float delta) {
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

        if (world.consumeBounceEvent()) {
            audio.playBounce();
        }
        if (world.consumeMissEvent()) {
            audio.playMiss();
        }
    }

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

    private void renderHud() {
        batch.begin();
        font.draw(batch, "Breakout Demo", layout.getWallThickness() + 36f, layout.getWorldHeight() - layout.getWallThickness() - 36f);
        font.draw(batch, "\u5206\u6578 " + world.getScore(), layout.getWallThickness() + 36f, layout.getWallThickness() + 84f);
        font.draw(batch, "\u91cd\u751f " + world.getRespawnsRemaining(), layout.getWorldWidth() - 320f, layout.getWallThickness() + 84f);

        if (!world.isBallLaunched() && !world.isGameOver()) {
            glyphLayout.setText(font, "\u6309\u7a7a\u767d\u9375\u767c\u5c04");
            font.draw(
                    batch,
                    glyphLayout,
                    (layout.getWorldWidth() - glyphLayout.width) * 0.5f,
                    world.getPaddleBounds().y + 220f
            );
        }
        batch.end();
    }

    private void renderGameOverOverlay() {
        if (!world.isGameOver()) {
            return;
        }

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(OVERLAY_COLOR);
        shapeRenderer.rect(0f, 0f, layout.getWorldWidth(), layout.getWorldHeight());
        shapeRenderer.end();

        glyphLayout.setText(font, "\u904a\u6232\u7d50\u675f");
        batch.begin();
        font.draw(batch, glyphLayout, (layout.getWorldWidth() - glyphLayout.width) * 0.5f, layout.getWorldHeight() * 0.55f);
        glyphLayout.setText(font, "\u5206\u6578 " + world.getScore());
        font.draw(batch, glyphLayout, (layout.getWorldWidth() - glyphLayout.width) * 0.5f, layout.getWorldHeight() * 0.5f);
        batch.end();
    }

    @Override
    public void show() {
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
        camera.position.set(layout.getWorldWidth() * 0.5f, layout.getWorldHeight() * 0.5f, 0f);
        camera.update();
    }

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

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        audio.dispose();
        shapeRenderer.dispose();
        batch.dispose();
        font.dispose();
    }
}
