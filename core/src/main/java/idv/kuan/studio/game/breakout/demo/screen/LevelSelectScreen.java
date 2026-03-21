package idv.kuan.studio.game.breakout.demo.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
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
    private static final Color CARD_SHADOW = new Color(0f, 0f, 0f, 0.24f);
    private static final float CARD_WIDTH = 430f;
    private static final float CARD_HEIGHT = 260f;
    private static final float CARD_SPACING = 500f;
    private static final float DRAG_SELECT_THRESHOLD = 120f;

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
    private final InputAdapter inputAdapter;
    private int selectedIndex;
    private float carouselPosition;
    private int activePointer = -1;
    private float dragStartX;
    private float dragDeltaX;
    private boolean dragging;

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
        carouselPosition = selectedIndex;
        inputAdapter = createInputAdapter();
    }

    private InputAdapter createInputAdapter() {
        return new InputAdapter() {
            @Override
            public boolean scrolled(float amountX, float amountY) {
                if (amountY > 0f || amountX > 0f) {
                    moveSelection(1);
                    return true;
                }
                if (amountY < 0f || amountX < 0f) {
                    moveSelection(-1);
                    return true;
                }
                return false;
            }

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if (button != Input.Buttons.LEFT) {
                    return false;
                }
                activePointer = pointer;
                dragStartX = toWorldX(screenX, screenY);
                dragDeltaX = 0f;
                dragging = false;
                return true;
            }

            @Override
            public boolean touchDragged(int screenX, int screenY, int pointer) {
                if (pointer != activePointer) {
                    return false;
                }
                float currentX = toWorldX(screenX, screenY);
                dragDeltaX = currentX - dragStartX;
                dragging = Math.abs(dragDeltaX) > 18f;
                return true;
            }

            @Override
            public boolean touchUp(int screenX, int screenY, int pointer, int button) {
                if (pointer != activePointer) {
                    return false;
                }
                float releasedWorldX = toWorldX(screenX, screenY);
                float releasedWorldY = toWorldY(screenX, screenY);
                if (dragging) {
                    finalizeDragSelection();
                } else {
                    handleTap(releasedWorldX, releasedWorldY);
                }
                activePointer = -1;
                dragDeltaX = 0f;
                dragging = false;
                return true;
            }
        };
    }

    private void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) || Gdx.input.isKeyJustPressed(Input.Keys.A)) {
            moveSelection(-1);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) || Gdx.input.isKeyJustPressed(Input.Keys.D)) {
            moveSelection(1);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) {
            selectedIndex = 0;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2) && levels.length > 1) {
            selectedIndex = 1;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3) && levels.length > 2) {
            selectedIndex = 2;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_4) && levels.length > 3) {
            selectedIndex = 3;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_5) && levels.length > 4) {
            selectedIndex = 4;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_6) && levels.length > 5) {
            selectedIndex = 5;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_7) && levels.length > 6) {
            selectedIndex = 6;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.showLobbyScreen();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            game.showGameScreen(levels[selectedIndex]);
        }
    }

    private void moveSelection(int delta) {
        selectedIndex = MathUtils.clamp(selectedIndex + delta, 0, levels.length - 1);
    }

    private void finalizeDragSelection() {
        if (dragDeltaX <= -DRAG_SELECT_THRESHOLD) {
            moveSelection(1);
            return;
        }
        if (dragDeltaX >= DRAG_SELECT_THRESHOLD) {
            moveSelection(-1);
        }
    }

    private void handleTap(float worldX, float worldY) {
        Vector2 pointer = new Vector2(worldX, worldY);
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

    private float getDisplayCarouselPosition() {
        if (dragging) {
            return MathUtils.clamp(selectedIndex - dragDeltaX / CARD_SPACING, 0f, levels.length - 1f);
        }
        carouselPosition = MathUtils.lerp(carouselPosition, selectedIndex, 0.14f);
        if (Math.abs(carouselPosition - selectedIndex) < 0.001f) {
            carouselPosition = selectedIndex;
        }
        return carouselPosition;
    }

    private void renderCards() {
        float y = layout.getWorldHeight() * 0.4f;
        float centerX = layout.getWorldWidth() * 0.5f;
        float displayPosition = getDisplayCarouselPosition();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (int index = 0; index < levels.length; index++) {
            float relative = index - displayPosition;
            float normalized = Math.min(Math.abs(relative), 1.5f);
            float focus = 1f - normalized / 1.5f;
            float scale = 0.84f + focus * 0.16f;
            float cardWidth = CARD_WIDTH * scale;
            float cardHeight = CARD_HEIGHT * scale;
            float x = centerX + relative * CARD_SPACING - cardWidth * 0.5f;
            float cardY = y + (1f - scale) * 60f;

            cardBounds[index].set(x, cardY, cardWidth, cardHeight);
            shapeRenderer.setColor(CARD_SHADOW);
            shapeRenderer.rect(x + 14f, cardY - 14f, cardWidth, cardHeight);
            shapeRenderer.setColor(index == selectedIndex ? CARD_ACTIVE : CARD_COLOR);
            shapeRenderer.rect(x, cardY, cardWidth, cardHeight);
            shapeRenderer.setColor(1f, 1f, 1f, index == selectedIndex ? 0.24f : 0.1f);
            shapeRenderer.rect(x, cardY + cardHeight - 14f, cardWidth, 14f);
        }
        shapeRenderer.end();

        batch.begin();
        for (int index = 0; index < levels.length; index++) {
            GameLevel level = levels[index];
            Rectangle bounds = cardBounds[index];
            float alpha = index == selectedIndex ? 1f : 0.82f;
            bodyFont.setColor(1f, 1f, 1f, alpha);

            glyphLayout.setText(bodyFont, level.getTitle());
            bodyFont.draw(batch, glyphLayout,
                    bounds.x + (bounds.width - glyphLayout.width) * 0.5f,
                    bounds.y + bounds.height * 0.68f);

            glyphLayout.setText(bodyFont, level.getSubtitle());
            bodyFont.draw(batch, glyphLayout,
                    bounds.x + (bounds.width - glyphLayout.width) * 0.5f,
                    bounds.y + bounds.height * 0.42f);
        }
        bodyFont.setColor(BODY_COLOR);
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
                layout.getWorldHeight() * 0.24f);

        glyphLayout.setText(bodyFont, (selectedIndex + 1) + " / " + levels.length);
        bodyFont.draw(batch, glyphLayout,
                (layout.getWorldWidth() - glyphLayout.width) * 0.5f,
                layout.getWorldHeight() * 0.32f);
        batch.end();
    }

    private float toWorldX(int screenX, int screenY) {
        return viewport.unproject(new Vector2(screenX, screenY)).x;
    }

    private float toWorldY(int screenX, int screenY) {
        return viewport.unproject(new Vector2(screenX, screenY)).y;
    }

    @Override
    public void show() {
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
        camera.position.set(layout.getWorldWidth() * 0.5f, layout.getWorldHeight() * 0.5f, 0f);
        camera.update();
        Gdx.input.setInputProcessor(inputAdapter);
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
        if (Gdx.input.getInputProcessor() == inputAdapter) {
            Gdx.input.setInputProcessor(null);
        }
    }

    @Override
    public void dispose() {
        shapeRenderer.dispose();
        batch.dispose();
        titleFont.dispose();
        bodyFont.dispose();
    }
}
