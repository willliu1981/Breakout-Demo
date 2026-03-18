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
    private static final Color BACKGROUND_TOP = Color.valueOf("091425");
    private static final Color BACKGROUND_BOTTOM = Color.valueOf("02050b");
    private static final Color WALL_COLOR = Color.valueOf("98c8ff");
    private static final Color PADDLE_COLOR = Color.valueOf("e8f5ff");
    private static final Color BALL_COLOR = Color.valueOf("fff0b3");
    private static final Color HUD_COLOR = Color.valueOf("d7f1ff");
    private static final int STAR_COUNT = 96;

    private final OrthographicCamera camera;
    private final FitViewport viewport;
    private final SpriteBatch batch;
    private final ShapeRenderer shapeRenderer;
    private final BitmapFont font;
    private final GlyphLayout glyphLayout;
    private final Array<Rectangle> bricks;
    private final Array<Color> brickColors;
    private final Array<Vector2> stars;
    private final Array<Float> starSizes;
    private final Array<Vector2> nebulas;
    private final Array<Float> nebulaSizes;
    private final Color[] colorPool;
    private final Rectangle paddleBounds;
    private final Vector2 ballCenter;
    private final float worldWidth;
    private final float worldHeight;
    private final float wallThickness;
    private final float paddleWidth;
    private final float paddleHeight;
    private final float paddleBottom;
    private final float ballDiameter;
    private final int lives;

    public FirstScreen() {
        worldWidth = AppConfig.WINDOW_WIDTH;
        worldHeight = AppConfig.WINDOW_HEIGHT;
        wallThickness = AppConfig.WALL_THICKNESS;
        paddleWidth = worldWidth * AppConfig.PADDLE_WIDTH_RATIO;
        paddleHeight = AppConfig.PADDLE_HEIGHT;
        paddleBottom = AppConfig.PADDLE_BOTTOM_MARGIN;
        ballDiameter = paddleWidth * AppConfig.BALL_SIZE_RATIO_TO_PADDLE;
        lives = AppConfig.GAME_LIVES;

        camera = new OrthographicCamera();
        viewport = new FitViewport(worldWidth, worldHeight, camera);
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        font = createFont();
        glyphLayout = new GlyphLayout();
        bricks = new Array<>();
        brickColors = new Array<>();
        stars = new Array<>();
        starSizes = new Array<>();
        nebulas = new Array<>();
        nebulaSizes = new Array<>();
        colorPool = createColorPool();
        paddleBounds = new Rectangle();
        ballCenter = new Vector2();

        font.setColor(HUD_COLOR);
        initializeStarfield();
        initializeBricks();
        resetPaddleAndBall();
    }

    private BitmapFont createFont() {
        FreeTypeFontGenerator generator =
                new FreeTypeFontGenerator(Gdx.files.internal("font/SourceHanSansCN-Regular.otf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter =
                new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 28;
        parameter.characters = FreeTypeFontGenerator.DEFAULT_CHARS + "Breakout Demo\u751f\u547d\u503c ";
        parameter.minFilter = Texture.TextureFilter.Linear;
        parameter.magFilter = Texture.TextureFilter.Linear;

        BitmapFont generatedFont = generator.generateFont(parameter);
        generator.dispose();
        return generatedFont;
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

    private void initializeStarfield() {
        for (int index = 0; index < STAR_COUNT; index++) {
            stars.add(new Vector2(MathUtils.random(worldWidth), MathUtils.random(worldHeight)));
            starSizes.add(MathUtils.random(1.5f, 4.5f));
        }

        for (int index = 0; index < 5; index++) {
            nebulas.add(new Vector2(
                    MathUtils.random(80f, worldWidth - 80f),
                    MathUtils.random(180f, worldHeight - 80f)
            ));
            nebulaSizes.add(MathUtils.random(90f, 180f));
        }
    }

    private void initializeBricks() {
        bricks.clear();
        brickColors.clear();

        float brickAreaWidth = worldWidth - wallThickness * 2f - AppConfig.BRICK_SIDE_MARGIN * 2f;
        float brickWidth = (brickAreaWidth - (AppConfig.BRICK_COLUMNS - 1) * AppConfig.BRICK_GAP)
                / AppConfig.BRICK_COLUMNS;
        float startX = wallThickness + AppConfig.BRICK_SIDE_MARGIN;
        float startY = worldHeight - AppConfig.BRICK_TOP_MARGIN - AppConfig.BRICK_HEIGHT;

        for (int row = 0; row < AppConfig.BRICK_ROWS; row++) {
            for (int column = 0; column < AppConfig.BRICK_COLUMNS; column++) {
                float x = startX + column * (brickWidth + AppConfig.BRICK_GAP);
                float y = startY - row * (AppConfig.BRICK_HEIGHT + AppConfig.BRICK_GAP);
                bricks.add(new Rectangle(x, y, brickWidth, AppConfig.BRICK_HEIGHT));
                brickColors.add(colorPool[MathUtils.random(colorPool.length - 1)]);
            }
        }
    }

    private void resetPaddleAndBall() {
        paddleBounds.set(
                (worldWidth - paddleWidth) * 0.5f,
                paddleBottom,
                paddleWidth,
                paddleHeight
        );
        ballCenter.set(
                paddleBounds.x + paddleBounds.width * 0.5f,
                paddleBounds.y + paddleBounds.height + ballDiameter * 0.5f + 6f
        );
    }

    private void updatePaddle(float delta) {
        float speed = 520f * delta;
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
                wallThickness,
                worldWidth - wallThickness - paddleBounds.width
        );
        ballCenter.set(
                paddleBounds.x + paddleBounds.width * 0.5f,
                paddleBounds.y + paddleBounds.height + ballDiameter * 0.5f + 6f
        );
    }

    private void renderBackground() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.rect(0f, 0f, worldWidth, worldHeight,
                BACKGROUND_BOTTOM, BACKGROUND_BOTTOM, BACKGROUND_TOP, BACKGROUND_TOP);

        for (int index = 0; index < nebulas.size; index++) {
            Vector2 nebula = nebulas.get(index);
            float radius = nebulaSizes.get(index);
            shapeRenderer.setColor(0.24f, 0.32f + 0.05f * index, 0.55f + 0.05f * index, 0.13f);
            shapeRenderer.circle(nebula.x, nebula.y, radius);
        }

        for (int index = 0; index < stars.size; index++) {
            Vector2 star = stars.get(index);
            float size = starSizes.get(index);
            float alpha = 0.45f + (index % 5) * 0.08f;
            shapeRenderer.setColor(0.84f, 0.92f, 1f, alpha);
            shapeRenderer.circle(star.x, star.y, size);
        }
        shapeRenderer.end();
    }

    private void renderWalls() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(WALL_COLOR);
        shapeRenderer.rect(0f, 0f, wallThickness, worldHeight);
        shapeRenderer.rect(worldWidth - wallThickness, 0f, wallThickness, worldHeight);
        shapeRenderer.rect(0f, worldHeight - wallThickness, worldWidth, wallThickness);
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
            shapeRenderer.rect(brick.x, brick.y + brick.height - 4f, brick.width, 4f);
        }
        shapeRenderer.end();
    }

    private void renderPaddleAndBall() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(PADDLE_COLOR);
        shapeRenderer.rect(paddleBounds.x, paddleBounds.y, paddleBounds.width, paddleBounds.height);
        shapeRenderer.setColor(0.72f, 0.88f, 1f, 0.35f);
        shapeRenderer.rect(paddleBounds.x, paddleBounds.y + paddleBounds.height - 4f, paddleBounds.width, 4f);
        shapeRenderer.setColor(BALL_COLOR);
        shapeRenderer.circle(ballCenter.x, ballCenter.y, ballDiameter * 0.5f);
        shapeRenderer.end();
    }

    private void renderHud() {
        glyphLayout.setText(font, "Breakout Demo");
        batch.begin();
        font.draw(batch, glyphLayout, wallThickness + 18f, worldHeight - wallThickness - 18f);
        font.draw(batch, "\u751f\u547d\u503c " + lives, wallThickness + 18f, wallThickness + 42f);
        batch.end();
    }

    @Override
    public void show() {
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
        camera.position.set(worldWidth * 0.5f, worldHeight * 0.5f, 0f);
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

        renderBackground();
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
