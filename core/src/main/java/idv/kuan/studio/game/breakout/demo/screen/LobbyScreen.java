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
import idv.kuan.studio.game.breakout.demo.ui.AppText;
import idv.kuan.studio.game.breakout.demo.ui.FontSupport;
import idv.kuan.studio.game.breakout.demo.world.BreakoutSceneLayout;
import idv.kuan.studio.game.breakout.demo.world.SpaceBackground;

public final class LobbyScreen implements Screen {
    private static final Color TITLE_COLOR = Color.valueOf("f4fbff");
    private static final Color SUBTITLE_COLOR = Color.valueOf("b2d8ff");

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
    private final Rectangle startButtonBounds;

    public LobbyScreen(Main game) {
        this.game = game;
        layout = new BreakoutSceneLayout();
        background = new SpaceBackground(layout.getWorldWidth(), layout.getWorldHeight(), AppConfig.BACKGROUND_MENU_PLANET_SCALE, true);
        camera = new OrthographicCamera();
        viewport = new FitViewport(layout.getWorldWidth(), layout.getWorldHeight(), camera);
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        titleFont = FontSupport.createFont(84, TITLE_COLOR, AppText.getAllDisplayTexts());
        bodyFont = FontSupport.createFont(48, SUBTITLE_COLOR, AppText.getAllDisplayTexts());
        glyphLayout = new GlyphLayout();
        startButtonBounds = new Rectangle(layout.getWorldWidth() * 0.5f - 280f, layout.getWorldHeight() * 0.47f, 560f, 180f);
    }

    private void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            game.showLevelSelectScreen();
            return;
        }
        if (Gdx.input.justTouched()) {
            Vector2 pointer = viewport.unproject(new Vector2(Gdx.input.getX(), Gdx.input.getY()));
            if (startButtonBounds.contains(pointer)) {
                game.showLevelSelectScreen();
            }
        }
    }

    private void renderTexts() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.12f, 0.25f, 0.4f, 0.42f);
        shapeRenderer.rect(startButtonBounds.x, startButtonBounds.y, startButtonBounds.width, startButtonBounds.height);
        shapeRenderer.setColor(0.5f, 0.78f, 1f, 0.2f);
        shapeRenderer.rect(startButtonBounds.x, startButtonBounds.y + startButtonBounds.height - 14f, startButtonBounds.width, 14f);
        shapeRenderer.end();

        batch.begin();
        glyphLayout.setText(titleFont, AppText.LOBBY_TITLE);
        titleFont.draw(batch, glyphLayout,
                (layout.getWorldWidth() - glyphLayout.width) * 0.5f,
                layout.getWorldHeight() * 0.62f);

        glyphLayout.setText(bodyFont, AppText.LOBBY_START);
        bodyFont.draw(batch, glyphLayout,
                (layout.getWorldWidth() - glyphLayout.width) * 0.5f,
                layout.getWorldHeight() * 0.52f);

        glyphLayout.setText(bodyFont, AppText.LOBBY_GUIDE);
        bodyFont.draw(batch, glyphLayout,
                (layout.getWorldWidth() - glyphLayout.width) * 0.5f,
                layout.getWorldHeight() * 0.46f);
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
