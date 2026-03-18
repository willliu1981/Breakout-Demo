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
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.FitViewport;
import idv.kuan.studio.game.breakout.demo.Main;
import idv.kuan.studio.game.breakout.demo.audio.BreakoutAudio;
import idv.kuan.studio.game.breakout.demo.model.BrickBlock;
import idv.kuan.studio.game.breakout.demo.model.BrickFragment;
import idv.kuan.studio.game.breakout.demo.model.FallingItem;
import idv.kuan.studio.game.breakout.demo.model.GameLevel;
import idv.kuan.studio.game.breakout.demo.model.GameResult;
import idv.kuan.studio.game.breakout.demo.model.ItemType;
import idv.kuan.studio.game.breakout.demo.persistence.ScoreRepository;
import idv.kuan.studio.game.breakout.demo.ui.AppText;
import idv.kuan.studio.game.breakout.demo.ui.FontSupport;
import idv.kuan.studio.game.breakout.demo.world.BreakoutSceneLayout;
import idv.kuan.studio.game.breakout.demo.world.BreakoutWorld;
import idv.kuan.studio.game.breakout.demo.world.SpaceBackground;

/**
 * 負責主遊戲畫面的更新、渲染與輸入處理。
 */
public final class FirstScreen implements Screen {
    private static final Color WALL_COLOR = Color.valueOf("98c8ff");
    private static final Color PADDLE_COLOR = Color.valueOf("e8f5ff");
    private static final Color BALL_COLOR = Color.valueOf("fff0b3");
    private static final Color HUD_COLOR = Color.valueOf("d7f1ff");
    private static final Color OVERLAY_COLOR = new Color(0f, 0f, 0f, 0.55f);
    private static final float HARD_STRIPE_SPACING = 22f;
    private static final float HARD_STRIPE_WIDTH = 8f;
    private static final int FLAME_PARTICLE_COUNT = 14;
    private static final int SMOKE_PARTICLE_COUNT = 10;
    private static final int MAX_CRACK_SEGMENTS = 5;
    private static final float ITEM_ICON_MARGIN = 10f;

    private final Main game;
    private final ScoreRepository scoreRepository;
    private final BreakoutSceneLayout layout;
    private final GameLevel level;
    private final SpaceBackground background;
    private final BreakoutWorld world;
    private final BreakoutAudio audio;
    private final OrthographicCamera camera;
    private final FitViewport viewport;
    private final SpriteBatch batch;
    private final ShapeRenderer shapeRenderer;
    private final BitmapFont font;
    private final GlyphLayout glyphLayout;
    private final Rectangle resumeButtonBounds;
    private final Rectangle exitButtonBounds;
    private boolean paused;
    private boolean resultRecorded;

    /**
     * 建立遊戲畫面所需的世界、音效與渲染資源。
     */
    public FirstScreen(Main game, GameLevel level) {
        this.game = game;
        this.level = level;
        scoreRepository = game.getScoreRepository();
        layout = new BreakoutSceneLayout();
        background = new SpaceBackground(layout.getWorldWidth(), layout.getWorldHeight());
        world = new BreakoutWorld(layout, level);
        audio = new BreakoutAudio();
        camera = new OrthographicCamera();
        viewport = new FitViewport(layout.getWorldWidth(), layout.getWorldHeight(), camera);
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        font = FontSupport.createFont(56, HUD_COLOR, AppText.getAllDisplayTexts());
        glyphLayout = new GlyphLayout();
        resumeButtonBounds = new Rectangle(layout.getWorldWidth() * 0.5f - 220f, layout.getWorldHeight() * 0.46f, 440f, 96f);
        exitButtonBounds = new Rectangle(layout.getWorldWidth() * 0.5f - 220f, layout.getWorldHeight() * 0.34f, 440f, 96f);
    }

    /**
     * 更新遊戲世界，並依據狀態處理輸入與音效事件。
     */
    private void updateWorld(float delta) {
        if (!world.isGameOver() && Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            paused = !paused;
        }
        if (paused) {
            updatePauseOverlayInput();
            playPendingSounds();
            return;
        }
        if (world.isGameOver()) {
            recordFinishedScore();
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
     * 將已結束對局的分數累加到保存資料，且只記錄一次。
     */
    private void recordFinishedScore() {
        if (resultRecorded) {
            return;
        }
        scoreRepository.addScore(world.getScore());
        resultRecorded = true;
    }

    /**
     * 播放這一幀累積的碰撞、落球、吃道具與結算音效。
     */
    private void playPendingSounds() {
        if (world.consumeBounceEvent()) {
            audio.playBounce();
        }
        if (world.consumeMissEvent()) {
            audio.playMiss();
        }
        ItemType pickupType = world.consumePickupType();
        if (pickupType != null) {
            audio.playPickup(pickupType);
        }
        if (world.consumeVictoryEvent()) {
            audio.playVictory();
        }
        if (world.consumeDefeatEvent()) {
            audio.playDefeat();
        }
    }

    /**
     * 處理暫停遮罩上的按鈕互動。
     */
    private void updatePauseOverlayInput() {
        if (!Gdx.input.justTouched()) {
            return;
        }
        Vector2 pointer = viewport.unproject(new Vector2(Gdx.input.getX(), Gdx.input.getY()));
        if (resumeButtonBounds.contains(pointer)) {
            paused = false;
            return;
        }
        if (exitButtonBounds.contains(pointer)) {
            paused = false;
            game.showLobbyScreen();
        }
    }

    /**
     * 繪製左右與頂部牆壁。
     */
    private void renderWalls() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(WALL_COLOR);
        shapeRenderer.rect(0f, 0f, layout.getWallThickness(), layout.getWorldHeight());
        shapeRenderer.rect(layout.getWorldWidth() - layout.getWallThickness(), 0f, layout.getWallThickness(), layout.getWorldHeight());
        shapeRenderer.rect(0f, layout.getWorldHeight() - layout.getWallThickness(), layout.getWorldWidth(), layout.getWallThickness());
        shapeRenderer.end();
    }

    /**
     * 繪製所有仍存活的磚塊，硬質磚塊會加上雙色斜紋。
     */
    private void renderBricks() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (BrickBlock brick : world.getBricks()) {
            Rectangle bounds = brick.getBounds();
            float originX = bounds.width * 0.5f;
            float originY = bounds.height * 0.5f;
            shapeRenderer.setColor(brick.getPrimaryColor());
            shapeRenderer.rect(bounds.x, bounds.y, originX, originY, bounds.width, bounds.height, 1f, 1f, brick.getRotationDegrees());
            if (brick.isHardMaterial()) {
                shapeRenderer.setColor(brick.getSecondaryColor());
                for (float offset = -bounds.height; offset < bounds.width; offset += HARD_STRIPE_SPACING) {
                    float localStartX = Math.max(0f, offset);
                    float localEndX = Math.min(bounds.width, offset + bounds.height);
                    if (localEndX <= localStartX) {
                        continue;
                    }
                    float localStartY = localStartX - offset;
                    float localEndY = localEndX - offset;
                    Vector2 start = localToWorld(bounds, brick.getRotationDegrees(), localStartX, localStartY);
                    Vector2 end = localToWorld(bounds, brick.getRotationDegrees(), localEndX, localEndY);
                    shapeRenderer.rectLine(start.x, start.y, end.x, end.y, HARD_STRIPE_WIDTH);
                }
            }
            Vector2 shineOrigin = localToWorld(bounds, brick.getRotationDegrees(), 0f, bounds.height - 8f);
            shapeRenderer.setColor(1f, 1f, 1f, 0.2f);
            shapeRenderer.rect(shineOrigin.x, shineOrigin.y, originX, originY, bounds.width, 8f, 1f, 1f, brick.getRotationDegrees());
            renderBrickCracks(brick, bounds);
        }
        shapeRenderer.end();
    }

    /**
     * 繪製磚塊被擊毀後散落的碎片動畫。
     */
    private void renderBrickFragments() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (BrickFragment fragment : world.getBrickFragments()) {
            Color color = fragment.getColor();
            shapeRenderer.setColor(color.r, color.g, color.b, fragment.getAlpha());
            shapeRenderer.rect(
                    fragment.getCenter().x - fragment.getWidth() * 0.5f,
                    fragment.getCenter().y - fragment.getHeight() * 0.5f,
                    fragment.getWidth() * 0.5f,
                    fragment.getHeight() * 0.5f,
                    fragment.getWidth(),
                    fragment.getHeight(),
                    1f,
                    1f,
                    fragment.getRotationDegrees()
            );
        }
        shapeRenderer.end();
    }

    /**
     * 將磚塊內部局部座標轉換成世界座標。
     */
    private Vector2 localToWorld(Rectangle bounds, float rotationDegrees, float localX, float localY) {
        float centeredX = localX - bounds.width * 0.5f;
        float centeredY = localY - bounds.height * 0.5f;
        float radians = rotationDegrees * MathUtils.degreesToRadians;
        float cos = MathUtils.cos(radians);
        float sin = MathUtils.sin(radians);
        float rotatedX = centeredX * cos - centeredY * sin;
        float rotatedY = centeredX * sin + centeredY * cos;
        return new Vector2(bounds.x + bounds.width * 0.5f + rotatedX, bounds.y + bounds.height * 0.5f + rotatedY);
    }

    /**
     * 依照磚塊剩餘血量繪製碎裂痕跡。
     */
    private void renderBrickCracks(BrickBlock brick, Rectangle bounds) {
        if (brick.getHitPoints() >= brick.getMaxHitPoints()) {
            return;
        }
        float damageRatio = 1f - (brick.getHitPoints() / (float) brick.getMaxHitPoints());
        int crackSegments = Math.max(1, Math.round(MAX_CRACK_SEGMENTS * damageRatio));
        shapeRenderer.setColor(1f, 1f, 1f, 0.35f + 0.2f * damageRatio);
        for (int index = 0; index < crackSegments; index++) {
            float startX = bounds.width * (0.2f + 0.15f * index);
            float startY = bounds.height * (0.8f - 0.12f * index);
            float endX = startX + bounds.width * (0.08f + 0.05f * index);
            float endY = startY - bounds.height * (0.3f + 0.07f * index);
            Vector2 start = localToWorld(bounds, brick.getRotationDegrees(), startX, startY);
            Vector2 end = localToWorld(bounds, brick.getRotationDegrees(), endX, endY);
            shapeRenderer.rectLine(start.x, start.y, end.x, end.y, 2.5f);
            float branchX = endX - bounds.width * 0.06f;
            float branchY = endY + bounds.height * 0.08f;
            Vector2 branch = localToWorld(bounds, brick.getRotationDegrees(), branchX, branchY);
            shapeRenderer.rectLine(end.x, end.y, branch.x, branch.y, 1.8f);
        }
    }

    /**
     * 繪製往下掉落的道具。
     */
    private void renderItems() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (FallingItem item : world.getFallingItems()) {
            Rectangle bounds = item.getBounds();
            switch (item.getType()) {
                case EXTRA_RESPAWN -> renderLifeItemIcon(bounds);
                case PADDLE_SCALE -> renderWidthItemIcon(bounds);
                case BALL_DAMAGE -> renderPowerItemIcon(bounds);
            }
        }
        shapeRenderer.end();
    }

    /**
     * 繪製增加生命道具的十字圖示。
     */
    private void renderLifeItemIcon(Rectangle bounds) {
        shapeRenderer.setColor(0.56f, 0.95f, 0.64f, 0.18f);
        shapeRenderer.circle(bounds.x + bounds.width * 0.5f, bounds.y + bounds.height * 0.5f, bounds.width * 0.45f);
        shapeRenderer.setColor(ItemType.EXTRA_RESPAWN.getColor());
        float armWidth = bounds.width * 0.2f;
        float armHeight = bounds.height - ITEM_ICON_MARGIN * 2f;
        float horizontalWidth = bounds.width - ITEM_ICON_MARGIN * 2f;
        float horizontalHeight = bounds.height * 0.2f;
        shapeRenderer.rect(bounds.x + bounds.width * 0.5f - armWidth * 0.5f, bounds.y + ITEM_ICON_MARGIN, armWidth, armHeight);
        shapeRenderer.rect(bounds.x + ITEM_ICON_MARGIN, bounds.y + bounds.height * 0.5f - horizontalHeight * 0.5f, horizontalWidth, horizontalHeight);
    }

    /**
     * 繪製增加橫桿寬度道具的左右箭頭圖示。
     */
    private void renderWidthItemIcon(Rectangle bounds) {
        shapeRenderer.setColor(0.5f, 0.88f, 1f, 0.18f);
        shapeRenderer.circle(bounds.x + bounds.width * 0.5f, bounds.y + bounds.height * 0.5f, bounds.width * 0.45f);
        shapeRenderer.setColor(ItemType.PADDLE_SCALE.getColor());
        float centerY = bounds.y + bounds.height * 0.5f;
        float left = bounds.x + ITEM_ICON_MARGIN;
        float right = bounds.x + bounds.width - ITEM_ICON_MARGIN;
        float bodyLeft = bounds.x + bounds.width * 0.28f;
        float bodyRight = bounds.x + bounds.width * 0.72f;
        float halfHeight = bounds.height * 0.12f;
        float arrowSize = bounds.width * 0.16f;
        shapeRenderer.rect(bodyLeft, centerY - halfHeight, bodyRight - bodyLeft, halfHeight * 2f);
        shapeRenderer.triangle(left, centerY, bodyLeft, centerY + arrowSize, bodyLeft, centerY - arrowSize);
        shapeRenderer.triangle(right, centerY, bodyRight, centerY + arrowSize, bodyRight, centerY - arrowSize);
    }

    /**
     * 繪製增加攻擊力道具的火焰圖示。
     */
    private void renderPowerItemIcon(Rectangle bounds) {
        float centerX = bounds.x + bounds.width * 0.5f;
        float bottom = bounds.y + ITEM_ICON_MARGIN;
        float top = bounds.y + bounds.height - ITEM_ICON_MARGIN;
        float left = bounds.x + bounds.width * 0.28f;
        float right = bounds.x + bounds.width * 0.72f;
        shapeRenderer.setColor(1f, 0.55f, 0.14f, 0.18f);
        shapeRenderer.circle(centerX, bounds.y + bounds.height * 0.5f, bounds.width * 0.5f);
        shapeRenderer.setColor(1f, 0.95f, 0.72f, 1f);
        shapeRenderer.triangle(centerX, top, left, bounds.y + bounds.height * 0.48f, right, bounds.y + bounds.height * 0.48f);
        shapeRenderer.circle(centerX, bottom + bounds.height * 0.2f, bounds.width * 0.18f);
        shapeRenderer.setColor(1f, 0.58f, 0.18f, 1f);
        shapeRenderer.triangle(centerX, bounds.y + bounds.height * 0.84f, centerX - bounds.width * 0.13f, bounds.y + bounds.height * 0.44f, centerX + bounds.width * 0.13f, bounds.y + bounds.height * 0.44f);
        shapeRenderer.circle(centerX, bottom + bounds.height * 0.18f, bounds.width * 0.1f);
    }

    /**
     * 繪製橫桿與白球，火焰球會有額外光暈。
     */
    private void renderPaddleAndBall() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(PADDLE_COLOR);
        shapeRenderer.rect(world.getPaddleBounds().x, world.getPaddleBounds().y, world.getPaddleBounds().width, world.getPaddleBounds().height);
        shapeRenderer.setColor(0.72f, 0.88f, 1f, 0.35f);
        shapeRenderer.rect(world.getPaddleBounds().x, world.getPaddleBounds().y + world.getPaddleBounds().height - 8f, world.getPaddleBounds().width, 8f);
        if (world.getCurrentBallDamage() > 1) {
            renderFlameTrail();
        }
        shapeRenderer.setColor(BALL_COLOR);
        shapeRenderer.circle(world.getBallCenter().x, world.getBallCenter().y, world.getBallRadius());
        shapeRenderer.end();
    }

    /**
     * 繪製跟隨白球方向的火焰尾流粒子。
     */
    private void renderFlameTrail() {
        Vector2 direction = new Vector2(world.getBallVelocity());
        if (direction.isZero(0.001f)) {
            direction.set(0f, 1f);
        } else {
            direction.nor();
        }
        Vector2 backward = new Vector2(direction).scl(-1f);
        Vector2 side = new Vector2(-direction.y, direction.x);
        float baseRadius = world.getBallRadius();
        float elapsed = world.getElapsedTime();
        shapeRenderer.setColor(1f, 0.48f, 0.12f, 0.18f);
        shapeRenderer.circle(world.getBallCenter().x, world.getBallCenter().y, baseRadius * 2.1f);
        for (int index = 0; index < FLAME_PARTICLE_COUNT; index++) {
            float progress = (index + MathUtils.random()) / FLAME_PARTICLE_COUNT;
            float distance = progress * (baseRadius * 8.5f);
            float lateralOffset = MathUtils.random(-1f, 1f) * baseRadius * (0.9f - progress * 0.55f);
            float flicker = 0.8f + 0.2f * MathUtils.sin(elapsed * 18f + index * 1.7f);
            float radius = (baseRadius * (0.95f - progress * 0.65f)) * flicker;
            float alpha = 0.5f * (1f - progress);
            float x = world.getBallCenter().x + backward.x * distance + side.x * lateralOffset;
            float y = world.getBallCenter().y + backward.y * distance + side.y * lateralOffset;
            shapeRenderer.setColor(1f, 0.42f + 0.25f * (1f - progress), 0.12f, alpha);
            shapeRenderer.circle(x, y, Math.max(radius, 2f));
            if (index < FLAME_PARTICLE_COUNT / 2) {
                shapeRenderer.setColor(1f, 0.82f, 0.35f, alpha * 0.65f);
                shapeRenderer.circle(x, y, Math.max(radius * 0.45f, 1f));
            }
        }
        renderSmokeTrail(backward, side, baseRadius, elapsed);
    }

    /**
     * 繪製白球火焰後方的白煙噴流，會淡出並逐步縮小。
     */
    private void renderSmokeTrail(Vector2 backward, Vector2 side, float baseRadius, float elapsed) {
        for (int index = 0; index < SMOKE_PARTICLE_COUNT; index++) {
            float progress = (index + MathUtils.random()) / SMOKE_PARTICLE_COUNT;
            float distance = baseRadius * (3.4f + progress * 10.5f);
            float jitter = MathUtils.sin(elapsed * (8f + index) + index * 2.3f) * baseRadius * 0.25f;
            float lateralOffset = MathUtils.random(-1f, 1f) * baseRadius * (1.4f - progress * 0.75f) + jitter;
            float radius = baseRadius * (1.18f - progress * 0.74f);
            float alpha = 0.24f * (1f - progress);
            float x = world.getBallCenter().x + backward.x * distance + side.x * lateralOffset;
            float y = world.getBallCenter().y + backward.y * distance + side.y * lateralOffset;
            shapeRenderer.setColor(0.9f, 0.93f, 0.96f, alpha);
            shapeRenderer.circle(x, y, Math.max(radius, 1.4f));
        }
    }

    /**
     * 繪製分數、白球數量、時間與測試用能力資訊。
     */
    private void renderHud() {
        batch.begin();
        font.draw(batch, level.getTitle(), layout.getWallThickness() + 36f, layout.getWorldHeight() - layout.getWallThickness() - 36f);
        font.draw(batch, AppText.HUD_SCORE + world.getScore(), layout.getWallThickness() + 36f, layout.getWorldHeight() - layout.getWallThickness() - 96f);
        font.draw(batch, AppText.HUD_BALL + world.getCurrentBallCount() + "/" + world.getMaxBallCount(), layout.getWallThickness() + 36f, layout.getWallThickness() + 84f);
        font.draw(batch, AppText.HUD_DAMAGE + world.getCurrentBallDamage(), layout.getWallThickness() + 36f, layout.getWallThickness() + 144f);
        font.draw(batch, AppText.HUD_PADDLE + String.format("%.1fx", world.getCurrentPaddleScale()), layout.getWallThickness() + 36f, layout.getWallThickness() + 204f);
        font.draw(batch, AppText.HUD_TOTAL + scoreRepository.getTotalScore(), layout.getWorldWidth() - 420f, layout.getWallThickness() + 144f);
        font.draw(batch, AppText.HUD_TIME + formatElapsedTime(world.getElapsedTime()), layout.getWorldWidth() - 420f, layout.getWallThickness() + 84f);
        if (!world.isBallLaunched() && !world.isGameOver()) {
            glyphLayout.setText(font, AppText.HUD_LAUNCH);
            font.draw(batch, glyphLayout, (layout.getWorldWidth() - glyphLayout.width) * 0.5f, world.getPaddleBounds().y + 220f);
        }
        batch.end();
    }

    /**
     * 繪製暫停中的半透明遮罩與按鈕。
     */
    private void renderPauseOverlay() {
        if (!paused || world.isGameOver()) {
            return;
        }
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0f, 0f, 0f, 0.58f);
        shapeRenderer.rect(0f, 0f, layout.getWorldWidth(), layout.getWorldHeight());
        shapeRenderer.setColor(Color.valueOf("24425c"));
        shapeRenderer.rect(layout.getWorldWidth() * 0.5f - 320f, layout.getWorldHeight() * 0.28f, 640f, 520f);
        shapeRenderer.setColor(Color.valueOf("7fc7ff"));
        shapeRenderer.rect(resumeButtonBounds.x, resumeButtonBounds.y, resumeButtonBounds.width, resumeButtonBounds.height);
        shapeRenderer.setColor(Color.valueOf("ff8c66"));
        shapeRenderer.rect(exitButtonBounds.x, exitButtonBounds.y, exitButtonBounds.width, exitButtonBounds.height);
        shapeRenderer.end();

        batch.begin();
        glyphLayout.setText(font, AppText.PAUSE_TITLE);
        font.draw(batch, glyphLayout, (layout.getWorldWidth() - glyphLayout.width) * 0.5f, layout.getWorldHeight() * 0.62f);
        glyphLayout.setText(font, AppText.PAUSE_RESUME);
        font.draw(batch, glyphLayout, resumeButtonBounds.x + (resumeButtonBounds.width - glyphLayout.width) * 0.5f, resumeButtonBounds.y + resumeButtonBounds.height * 0.68f);
        glyphLayout.setText(font, AppText.PAUSE_EXIT);
        font.draw(batch, glyphLayout, exitButtonBounds.x + (exitButtonBounds.width - glyphLayout.width) * 0.5f, exitButtonBounds.y + exitButtonBounds.height * 0.68f);
        batch.end();
    }

    /**
     * 將經過秒數格式化為 MM:SS 字串。
     */
    private String formatElapsedTime(float elapsedSeconds) {
        int totalSeconds = (int) elapsedSeconds;
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    /**
     * 在遊戲結束時繪製中央覆蓋訊息。
     */
    private void renderGameOverOverlay() {
        if (!world.isGameOver()) {
            return;
        }
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(OVERLAY_COLOR);
        shapeRenderer.rect(0f, 0f, layout.getWorldWidth(), layout.getWorldHeight());
        shapeRenderer.end();
        String resultText = world.getResult() == GameResult.VICTORY ? AppText.RESULT_VICTORY : AppText.RESULT_DEFEAT;
        int totalScore = scoreRepository.getTotalScore();
        batch.begin();
        glyphLayout.setText(font, AppText.GAME_OVER);
        font.draw(batch, glyphLayout, (layout.getWorldWidth() - glyphLayout.width) * 0.5f, layout.getWorldHeight() * 0.58f);
        glyphLayout.setText(font, resultText);
        font.draw(batch, glyphLayout, (layout.getWorldWidth() - glyphLayout.width) * 0.5f, layout.getWorldHeight() * 0.52f);
        glyphLayout.setText(font, AppText.TOTAL_SCORE + world.getScore());
        font.draw(batch, glyphLayout, (layout.getWorldWidth() - glyphLayout.width) * 0.5f, layout.getWorldHeight() * 0.46f);
        glyphLayout.setText(font, AppText.HUD_TOTAL + totalScore);
        font.draw(batch, glyphLayout, (layout.getWorldWidth() - glyphLayout.width) * 0.5f, layout.getWorldHeight() * 0.42f);
        glyphLayout.setText(font, AppText.BACK_TO_LOBBY);
        font.draw(batch, glyphLayout, (layout.getWorldWidth() - glyphLayout.width) * 0.5f, layout.getWorldHeight() * 0.36f);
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
        audio.startBackgroundMusic();
    }

    /**
     * 每一幀更新世界並依序完成畫面渲染。
     */
    @Override
    public void render(float delta) {
        background.update(delta);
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
        renderBrickFragments();
        renderItems();
        renderPaddleAndBall();
        renderHud();
        renderGameOverOverlay();
        renderPauseOverlay();
    }

    /**
     * 視窗尺寸改變時重新更新視口。
     */
    @Override
    public void resize(int width, int height) { viewport.update(width, height, true); }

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
     * 釋放遊戲畫面所持有的資源。
     */
    @Override
    public void dispose() {
        audio.dispose();
        shapeRenderer.dispose();
        batch.dispose();
        font.dispose();
    }
}
