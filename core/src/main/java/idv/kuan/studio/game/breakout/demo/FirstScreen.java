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
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;

import java.util.Random;

/** First screen of the application. Displayed after the application is created. */
public class FirstScreen implements Screen {
    private static final Color WALL_COLOR = Color.valueOf("98c8ff");
    private static final Color PADDLE_COLOR = Color.valueOf("e8f5ff");
    private static final Color BALL_COLOR = Color.valueOf("fff0b3");
    private static final Color HUD_COLOR = Color.valueOf("d7f1ff");

    private final BreakoutSceneLayout layout;
    private final SpaceBackground background;
    private final OrthographicCamera camera;
    private final FitViewport viewport;
    private final SpriteBatch batch;
    private final ShapeRenderer shapeRenderer;
    private final BitmapFont font;
    private final GlyphLayout glyphLayout;
    private final Array<Rectangle> bricks;
    private final Array<Color> brickColors;
    private final Rectangle paddleBounds;
    private final Vector2 ballCenter;

    public FirstScreen() {
        layout = new BreakoutSceneLayout();
        background = new SpaceBackground(layout.getWorldWidth(), layout.getWorldHeight());
        camera = new OrthographicCamera();
        viewport = new FitViewport(layout.getWorldWidth(), layout.getWorldHeight(), camera);
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        font = createFont();
        glyphLayout = new GlyphLayout();
        bricks = layout.createBricks();
        brickColors = createBrickColors(bricks.size);
        paddleBounds = layout.createInitialPaddle();
        ballCenter = layout.createBallAbovePaddle(paddleBounds);
        font.setColor(HUD_COLOR);
    }

    private BitmapFont createFont() {
        FreeTypeFontGenerator generator =
                new FreeTypeFontGenerator(Gdx.files.internal("font/SourceHanSansCN-Regular.otf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter =
                new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 56;
        parameter.characters = FreeTypeFontGenerator.DEFAULT_CHARS + "Breakout Demo\u751f\u547d\u503c ";
        parameter.minFilter = Texture.TextureFilter.Linear;
        parameter.magFilter = Texture.TextureFilter.Linear;

        BitmapFont generatedFont = generator.generateFont(parameter);
        generator.dispose();
        return generatedFont;
    }

    private Array<Color> createBrickColors(int brickCount) {
        Array<Color> colors = new Array<>(brickCount);
        Color[] colorPool = createColorPool();
        for (int index = 0; index < brickCount; index++) {
            colors.add(colorPool[MathUtils.random(colorPool.length - 1)]);
        }
        return colors;
    }

    private Color[] createColorPool() {
        Random random = new Random();
        Color[] colors = new Color[7];
        for (int index = 0; index < colors.length; index++) {
            float hue = random.nextFloat() * 360f;
            float saturation = MathUtils.random(0.6f, 0.85f);
            float value = MathUtils.random(0.85f, 1f);
            colors[index] = hsvToColor(hue, saturation, value);
        }
        return colors;
    }

    private Color hsvToColor(float hue, float saturation, float value) {
        float normalizedHue = (hue % 360f + 360f) % 360f;
        int region = (int) Math.floor(normalizedHue / 60f) % 6;
        float fraction = (normalizedHue / 60f) - (float) Math.floor(normalizedHue / 60f);
        float p = value * (1f - saturation);
        float q = value * (1f - fraction * saturation);
        float t = value * (1f - (1f - fraction) * saturation);

        return switch (region) {
            case 0 -> new Color(value, t, p, 1f);
            case 1 -> new Color(q, value, p, 1f);
            case 2 -> new Color(p, value, t, 1f);
            case 3 -> new Color(p, q, value, 1f);
            case 4 -> new Color(t, p, value, 1f);
            default -> new Color(value, p, q, 1f);
        };
    }

    private void updatePaddle(float delta) {
        float speed = 1040f * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) {
            paddleBounds.x -= speed;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) {
            paddleBounds.x += speed;
        }
        if (Gdx.input.isTouched()) {
            Vector2 pointer = viewport.unproject(new Vector2(Gdx.input.getX(), Gdx.input.getY()));
            paddleBounds.x = pointer.x - paddleBounds.width * 0.5f;
        }

        paddleBounds.x = MathUtils.clamp(
                paddleBounds.x,
                layout.getWallThickness(),
                layout.getWorldWidth() - layout.getWallThickness() - paddleBounds.width
        );
        ballCenter.set(layout.createBallAbovePaddle(paddleBounds));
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
        for (int index = 0; index < bricks.size; index++) {
            Rectangle brick = bricks.get(index);
            Color brickColor = brickColors.get(index);
            shapeRenderer.setColor(brickColor);
            shapeRenderer.rect(brick.x, brick.y, brick.width, brick.height);
            shapeRenderer.setColor(1f, 1f, 1f, 0.18f);
            shapeRenderer.rect(brick.x, brick.y + brick.height - 8f, brick.width, 8f);
        }
        shapeRenderer.end();
    }

    private void renderPaddleAndBall() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(PADDLE_COLOR);
        shapeRenderer.rect(paddleBounds.x, paddleBounds.y, paddleBounds.width, paddleBounds.height);
        shapeRenderer.setColor(0.72f, 0.88f, 1f, 0.35f);
        shapeRenderer.rect(paddleBounds.x, paddleBounds.y + paddleBounds.height - 8f, paddleBounds.width, 8f);
        shapeRenderer.setColor(BALL_COLOR);
        shapeRenderer.circle(ballCenter.x, ballCenter.y, layout.getBallDiameter() * 0.5f);
        shapeRenderer.end();
    }

    private void renderHud() {
        glyphLayout.setText(font, "Breakout Demo");
        batch.begin();
        font.draw(batch, glyphLayout, layout.getWallThickness() + 36f, layout.getWorldHeight() - layout.getWallThickness() - 36f);
        font.draw(batch, "\u751f\u547d\u503c " + layout.getLives(), layout.getWallThickness() + 36f, layout.getWallThickness() + 84f);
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
        updatePaddle(delta);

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
        shapeRenderer.dispose();
        batch.dispose();
        font.dispose();
    }
}
