package idv.kuan.studio.game.breakout.demo.screen;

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
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.FitViewport;
import idv.kuan.studio.game.breakout.demo.Main;
import idv.kuan.studio.game.breakout.demo.config.AppConfig;
import idv.kuan.studio.game.breakout.demo.model.GameLevel;
import idv.kuan.studio.game.breakout.demo.ui.AppText;
import idv.kuan.studio.game.breakout.demo.ui.FontSupport;
import idv.kuan.studio.game.breakout.demo.world.BreakoutSceneLayout;
import idv.kuan.studio.game.breakout.demo.world.SpaceBackground;

public final class LevelSelectScreen implements Screen {
    private static final Color TITLE_COLOR = Color.valueOf("f4fbff");
    private static final Color BODY_COLOR = Color.valueOf("b2d8ff");
    private static final Color CARD_COLOR = Color.valueOf("173151");
    private static final Color CARD_ACTIVE = Color.valueOf("2b67b6");

    private final Main game;
    private final BreakoutSceneLayout layout;
    private final SpaceBackground background;
    private final OrthographicCamera camera;
    private final FitViewport viewport;
    private final SpriteBatch batch;
    private final ShapeRenderer shapeRenderer;
    private final BitmapFont titleFont;
    private final BitmapFont bodyFont;
    private final GlyphLayout glyphLayout;
    private final GameLevel[] levels;
    private final Rectangle[] cardBounds;
    private int selectedIndex;

    public LevelSelectScreen(Main game) {
        this.game = game;
        layout = new BreakoutSceneLayout();
        background = new SpaceBackground(layout.getWorldWidth(), layout.getWorldHeight(), AppConfig.BACKGROUND_MENU_PLANET_SCALE, true);
        camera = new OrthographicCamera();
        viewport = new FitViewport(layout.getWorldWidth(), layout.getWorldHeight(), camera);
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        titleFont = FontSupport.createFont(76, TITLE_COLOR, AppText.getAllDisplayTexts());
        bodyFont = FontSupport.createFont(42, BODY_COLOR, AppText.getAllDisplayTexts());
        glyphLayout = new GlyphLayout();
        levels = GameLevel.values();
        cardBounds = new Rectangle[levels.length];
        for (int index = 0; index < levels.length; index++) {
            cardBounds[index] = new Rectangle();
        }
    }

    private void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) || Gdx.input.isKeyJustPressed(Input.Keys.A)) {
            selectedIndex = Math.max(0, selectedIndex - 1);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) || Gdx.input.isKeyJustPressed(Input.Keys.D)) {
            selectedIndex = Math.min(levels.length - 1, selectedIndex + 1);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) {
            selectedIndex = 0;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2) && levels.length > 1) {
            selectedIndex = 1;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.showLobbyScreen();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            game.showGameScreen(levels[selectedIndex]);
        }
        if (Gdx.input.justTouched()) {
            Vector2 pointer = viewport.unproject(new Vector2(Gdx.input.getX(), Gdx.input.getY()));
            for (int index = 0; index < cardBounds.length; index++) {
                if (!cardBounds[index].contains(pointer)) {
                    continue;
                }
                if (selectedIndex == index) {
                    game.showGameScreen(levels[index]);
                } else {
                    selectedIndex = index;
                }
                return;
            }
        }
    }

    private void renderCards() {
        float cardWidth = 420f;
        float cardHeight = 260f;
        float gap = 72f;
        float startX = (layout.getWorldWidth() - (cardWidth * levels.length + gap * (levels.length - 1))) * 0.5f;
        float y = layout.getWorldHeight() * 0.42f;

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (int index = 0; index < levels.length; index++) {
            float x = startX + index * (cardWidth + gap);
            cardBounds[index].set(x, y, cardWidth, cardHeight);
            shapeRenderer.setColor(index == selectedIndex ? CARD_ACTIVE : CARD_COLOR);
            shapeRenderer.rect(x, y, cardWidth, cardHeight);
            shapeRenderer.setColor(1f, 1f, 1f, index == selectedIndex ? 0.22f : 0.12f);
            shapeRenderer.rect(x, y + cardHeight - 14f, cardWidth, 14f);
        }
        shapeRenderer.end();

        batch.begin();
        for (int index = 0; index < levels.length; index++) {
            GameLevel level = levels[index];
            float x = startX + index * (cardWidth + gap);

            glyphLayout.setText(bodyFont, level.getTitle());
            bodyFont.draw(batch, glyphLayout,
                    x + (cardWidth - glyphLayout.width) * 0.5f,
                    y + cardHeight * 0.68f);

            glyphLayout.setText(bodyFont, level.getSubtitle());
            bodyFont.draw(batch, glyphLayout,
                    x + (cardWidth - glyphLayout.width) * 0.5f,
                    y + cardHeight * 0.42f);
        }
        batch.end();
    }

    private void renderTexts() {
        batch.begin();
        glyphLayout.setText(titleFont, AppText.LEVEL_SELECT_TITLE);
        titleFont.draw(batch, glyphLayout,
                (layout.getWorldWidth() - glyphLayout.width) * 0.5f,
                layout.getWorldHeight() * 0.68f);

        glyphLayout.setText(bodyFont, AppText.LEVEL_SELECT_HINT);
        bodyFont.draw(batch, glyphLayout,
                (layout.getWorldWidth() - glyphLayout.width) * 0.5f,
                layout.getWorldHeight() * 0.28f);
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
        handleInput();
        background.update(delta);

        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        viewport.apply();
        shapeRenderer.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);

        background.render(shapeRenderer);
        renderCards();
        renderTexts();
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
        titleFont.dispose();
        bodyFont.dispose();
    }
}
