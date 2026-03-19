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
import com.badlogic.gdx.utils.viewport.FitViewport;
import idv.kuan.studio.game.breakout.demo.Main;
import idv.kuan.studio.game.breakout.demo.ui.AppText;
import idv.kuan.studio.game.breakout.demo.ui.FontSupport;
import idv.kuan.studio.game.breakout.demo.world.BreakoutSceneLayout;
import idv.kuan.studio.game.breakout.demo.world.SpaceBackground;

/**
 * 顯示遊戲大廳，提供玩家閱讀說明並開始遊戲。
 */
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

    /**
     * 建立大廳畫面所需的渲染與字型資源。
     */
    public LobbyScreen(Main game) {
        this.game = game;
        layout = new BreakoutSceneLayout();
        background = new SpaceBackground(layout.getWorldWidth(), layout.getWorldHeight(), 0.5f);
        camera = new OrthographicCamera();
        viewport = new FitViewport(layout.getWorldWidth(), layout.getWorldHeight(), camera);
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        titleFont = FontSupport.createFont(84, TITLE_COLOR, AppText.getAllDisplayTexts());
        bodyFont = FontSupport.createFont(48, SUBTITLE_COLOR, AppText.getAllDisplayTexts());
        glyphLayout = new GlyphLayout();
    }

    /**
     * 處理大廳輸入，按下空白鍵後切換到關卡選擇畫面。
     */
    private void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            game.showLevelSelectScreen();
        }
    }

    /**
     * 繪製大廳中的標題與操作說明文字。
     */
    private void renderTexts() {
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

    /**
     * 顯示畫面時同步攝影機與視口狀態。
     */
    @Override
    public void show() {
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
        camera.position.set(layout.getWorldWidth() * 0.5f, layout.getWorldHeight() * 0.5f, 0f);
        camera.update();
    }

    /**
     * 每一幀更新輸入並渲染大廳畫面。
     */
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

    /**
     * 視窗尺寸改變時重新更新視口。
     */
    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    /**
     * 保留 Screen 生命週期介面，暫無額外處理。
     */
    @Override
    public void pause() {
    }

    /**
     * 保留 Screen 生命週期介面，暫無額外處理。
     */
    @Override
    public void resume() {
    }

    /**
     * 保留 Screen 生命週期介面，暫無額外處理。
     */
    @Override
    public void hide() {
    }

    /**
     * 釋放大廳畫面所建立的資源。
     */
    @Override
    public void dispose() {
        shapeRenderer.dispose();
        batch.dispose();
        titleFont.dispose();
        bodyFont.dispose();
    }
}
