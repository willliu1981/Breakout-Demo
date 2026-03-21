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
import idv.kuan.studio.game.breakout.demo.model.BallState;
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
 * 鞎痊銝駁??脩?Ｙ??湔?葡??頛詨???? */
public final class FirstScreen implements Screen {
    private static final Color WALL_COLOR = Color.valueOf("98c8ff");
    private static final Color PADDLE_COLOR = Color.valueOf("e8f5ff");
    private static final Color BALL_COLOR = Color.valueOf("fff0b3");
    private static final Color HUD_COLOR = Color.valueOf("d7f1ff");
    private static final Color OVERLAY_COLOR = new Color(0f, 0f, 0f, 0.2f);
    private static final float HARD_STRIPE_SPACING = 22f;
    private static final float HARD_STRIPE_WIDTH = 8f;
    private static final float REINFORCED_STRIPE_WIDTH = 6f;
    private static final float FORTIFIED_BAND_HEIGHT = 16f;
    private static final int FLAME_PARTICLE_COUNT = 14;
    private static final int SMOKE_PARTICLE_COUNT = 10;
    private static final int BLAST_SMOKE_PARTICLE_COUNT = 6;
    private static final int MAX_CRACK_SEGMENTS = 5;
    private static final float ITEM_ICON_MARGIN = 10f;
    private static final float GAME_OVER_MUSIC_FADE_DURATION = 1.1f;
    private static final float MAX_POWER_TRAIL_LENGTH_MULTIPLIER = 1.5f;
    private static final float MAX_POWER_FLASH_STEP = 0.075f;
    private static final int[] MAX_POWER_FLASH_PATTERN = {
            1, 1, 1, 0, 0, 1, 0, 0, 0, 0,
            1, 1, 0, 0, 0, 0, 0, 0, 1, 1
    };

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
    private final Rectangle pauseButtonBounds;
    private final Rectangle resumeButtonBounds;
    private final Rectangle exitButtonBounds;
    private final Rectangle gameOverButtonBounds;
    private boolean paused;
    private boolean resultRecorded;
    private boolean gameOverMusicFadeStarted;

    /**
     * 撱箇???恍???????皜脫?鞈???     */
    public FirstScreen(Main game, GameLevel level) {
        this.game = game;
        this.level = level;
        scoreRepository = game.getScoreRepository();
        layout = new BreakoutSceneLayout();
        background = new SpaceBackground(layout.getWorldWidth(), layout.getWorldHeight());
        world = new BreakoutWorld(layout, level);
        audio = game.getAudio();
        camera = new OrthographicCamera();
        viewport = new FitViewport(layout.getWorldWidth(), layout.getWorldHeight(), camera);
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        font = FontSupport.createFont(56, HUD_COLOR, AppText.getAllDisplayTexts());
        glyphLayout = new GlyphLayout();
        pauseButtonBounds = new Rectangle(layout.getWorldWidth() - layout.getWallThickness() - 132f, layout.getWorldHeight() - layout.getWallThickness() - 132f, 96f, 96f);
        resumeButtonBounds = new Rectangle(layout.getWorldWidth() * 0.5f - 220f, layout.getWorldHeight() * 0.46f, 440f, 96f);
        exitButtonBounds = new Rectangle(layout.getWorldWidth() * 0.5f - 220f, layout.getWorldHeight() * 0.34f, 440f, 96f);
        gameOverButtonBounds = new Rectangle(layout.getWorldWidth() * 0.5f - 320f, layout.getWorldHeight() * 0.3f, 640f, 140f);
    }

    /**
     * ?湔?銝?嚗蒂靘?????撓?亥??單?鈭辣??     */
    private void updateWorld(float delta) {
        if (!world.isGameOver() && Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            paused = !paused;
        }
        if (!world.isGameOver() && isPauseButtonTouched()) {
            paused = !paused;
        }
        if (paused) {
            updatePauseOverlayInput();
            playPendingSounds();
            return;
        }
        if (world.isGameOver()) {
            recordFinishedScore();
            if (!gameOverMusicFadeStarted) {
                audio.fadeOutBackgroundMusic(GAME_OVER_MUSIC_FADE_DURATION);
                gameOverMusicFadeStarted = true;
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || isGameOverButtonTouched()) {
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

        boolean launchRequested = Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || isLaunchTouchRequested();
        world.update(delta, paddleDirection, touchX, launchRequested);
        playPendingSounds();
    }

    /**
     * 撠歇蝯?撠????貊敞?靽?鞈?嚗??芾???甈～?     */
    private void recordFinishedScore() {
        if (resultRecorded) {
            return;
        }
        scoreRepository.addScore(world.getScore());
        resultRecorded = true;
    }

    /**
     * ?剜??撟蝝舐??１??????蝞??     */
    private void playPendingSounds() {
        int brickHitPoints = world.consumeBrickHitPoints();
        if (brickHitPoints > 0) {
            audio.playBrickHit(brickHitPoints);
        }
        ItemType impactSoundType = world.consumeImpactSoundType();
        if (impactSoundType != null) {
            if (impactSoundType == ItemType.BALL_BLAST) {
                audio.playBlastImpact();
            } else {
                audio.playPickup(impactSoundType);
            }
        }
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
     * ???怠??桃蔗銝???鈭???     */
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

    private boolean isGameOverButtonTouched() {
        if (!Gdx.input.justTouched()) {
            return false;
        }
        Vector2 pointer = viewport.unproject(new Vector2(Gdx.input.getX(), Gdx.input.getY()));
        return gameOverButtonBounds.contains(pointer);
    }

    private boolean isPauseButtonTouched() {
        if (!Gdx.input.justTouched()) {
            return false;
        }
        Vector2 pointer = viewport.unproject(new Vector2(Gdx.input.getX(), Gdx.input.getY()));
        return pauseButtonBounds.contains(pointer);
    }

    private boolean isLaunchTouchRequested() {
        if (!Gdx.input.justTouched()) {
            return false;
        }
        Vector2 pointer = viewport.unproject(new Vector2(Gdx.input.getX(), Gdx.input.getY()));
        return !pauseButtonBounds.contains(pointer);
    }

    /**
     * 蝜芾ˊ撌血???函?憯?     */
    private void renderWalls() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(WALL_COLOR);
        shapeRenderer.rect(0f, 0f, layout.getWallThickness(), layout.getWorldHeight());
        shapeRenderer.rect(layout.getWorldWidth() - layout.getWallThickness(), 0f, layout.getWallThickness(), layout.getWorldHeight());
        shapeRenderer.rect(0f, layout.getWorldHeight() - layout.getWallThickness(), layout.getWorldWidth(), layout.getWallThickness());
        shapeRenderer.end();
    }

    /**
     * 蝜芾ˊ???摮暑??憛?蝖祈釭蝤???銝??脫?蝝?     */
    private void renderBricks() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (BrickBlock brick : world.getBricks()) {
            Rectangle bounds = brick.getBounds();
            float originX = bounds.width * 0.5f;
            float originY = bounds.height * 0.5f;
            if (brick.isMovable()) {
                shapeRenderer.setColor(0f, 0f, 0f, 0.24f);
                shapeRenderer.rect(bounds.x + 10f, bounds.y - 10f, originX, originY, bounds.width, bounds.height, 1f, 1f, brick.getRotationDegrees());
            }
            shapeRenderer.setColor(brick.getPrimaryColor());
            shapeRenderer.rect(bounds.x, bounds.y, originX, originY, bounds.width, bounds.height, 1f, 1f, brick.getRotationDegrees());
            if (brick.isHardMaterial()) {
                renderBrickArmor(brick, bounds);
            }
            renderBrickCracks(brick, bounds);
        }
        shapeRenderer.end();
    }

    private void renderBrickArmor(BrickBlock brick, Rectangle bounds) {
        renderForwardStripes(bounds, brick.getRotationDegrees(), brick.getSecondaryColor(), HARD_STRIPE_WIDTH, HARD_STRIPE_SPACING);
        if (brick.getMaxHitPoints() >= 3) {
            Color crossColor = new Color(brick.getSecondaryColor()).lerp(Color.WHITE, 0.18f);
            renderBackwardStripes(bounds, brick.getRotationDegrees(), crossColor, REINFORCED_STRIPE_WIDTH, HARD_STRIPE_SPACING + 4f);
        }
        if (brick.getMaxHitPoints() >= 4) {
            renderFortifiedCore(bounds, brick.getRotationDegrees(), brick.getSecondaryColor());
        }
    }

    private void renderForwardStripes(Rectangle bounds, float rotationDegrees, Color color, float stripeWidth, float spacing) {
        shapeRenderer.setColor(color);
        for (float offset = -bounds.height; offset < bounds.width; offset += spacing) {
            float localStartX = Math.max(0f, offset);
            float localEndX = Math.min(bounds.width, offset + bounds.height);
            if (localEndX <= localStartX) {
                continue;
            }
            float localStartY = localStartX - offset;
            float localEndY = localEndX - offset;
            Vector2 start = localToWorld(bounds, rotationDegrees, localStartX, localStartY);
            Vector2 end = localToWorld(bounds, rotationDegrees, localEndX, localEndY);
            shapeRenderer.rectLine(start.x, start.y, end.x, end.y, stripeWidth);
        }
    }

    private void renderBackwardStripes(Rectangle bounds, float rotationDegrees, Color color, float stripeWidth, float spacing) {
        shapeRenderer.setColor(color);
        for (float offset = 0f; offset < bounds.width + bounds.height; offset += spacing) {
            float localStartX = Math.max(0f, offset - bounds.height);
            float localEndX = Math.min(bounds.width, offset);
            if (localEndX <= localStartX) {
                continue;
            }
            float localStartY = offset - localStartX;
            float localEndY = offset - localEndX;
            Vector2 start = localToWorld(bounds, rotationDegrees, localStartX, localStartY);
            Vector2 end = localToWorld(bounds, rotationDegrees, localEndX, localEndY);
            shapeRenderer.rectLine(start.x, start.y, end.x, end.y, stripeWidth);
        }
    }

    private void renderFortifiedCore(Rectangle bounds, float rotationDegrees, Color color) {
        float insetX = bounds.width * 0.12f;
        float insetY = bounds.height * 0.18f;
        float coreWidth = bounds.width - insetX * 2f;
        float coreHeight = bounds.height - insetY * 2f;
        shapeRenderer.setColor(new Color(color).lerp(Color.WHITE, 0.12f));
        shapeRenderer.rect(bounds.x + insetX, bounds.y + insetY,
                coreWidth * 0.5f, coreHeight * 0.5f, coreWidth, coreHeight, 1f, 1f, rotationDegrees);
        shapeRenderer.setColor(0.96f, 0.98f, 1f, 0.34f);
        shapeRenderer.rect(bounds.x + insetX, bounds.y + bounds.height * 0.5f - FORTIFIED_BAND_HEIGHT * 0.5f,
                coreWidth * 0.5f, FORTIFIED_BAND_HEIGHT * 0.5f, coreWidth, FORTIFIED_BAND_HEIGHT, 1f, 1f, rotationDegrees);
    }

    /**
     * 蝜芾ˊ蝤?鋡急?瘥敺?賜?蝣????     */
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
     * 撠?憛?典??典漣璅???銝?摨扳???     */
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
     * 靘蝤??拚?銵?鼓鋆賜?鋆?頝～?     */
    private void renderBrickCracks(BrickBlock brick, Rectangle bounds) {
        if (brick.getHitPoints() >= brick.getMaxHitPoints()) {
            return;
        }
        float damageRatio = 1f - (brick.getHitPoints() / (float) brick.getMaxHitPoints());
        int crackSegments = Math.max(1, Math.round(MAX_CRACK_SEGMENTS * damageRatio));
        shapeRenderer.setColor(0.05f, 0.08f, 0.12f, 0.6f + 0.25f * damageRatio);
        for (int index = 0; index < crackSegments; index++) {
            float startX = bounds.width * (0.2f + 0.15f * index);
            float startY = bounds.height * (0.8f - 0.12f * index);
            float endX = startX + bounds.width * (0.08f + 0.05f * index);
            float endY = startY - bounds.height * (0.3f + 0.07f * index);
            Vector2 start = localToWorld(bounds, brick.getRotationDegrees(), startX, startY);
            Vector2 end = localToWorld(bounds, brick.getRotationDegrees(), endX, endY);
            shapeRenderer.rectLine(start.x, start.y, end.x, end.y, 3.8f);
            float branchX = endX - bounds.width * 0.06f;
            float branchY = endY + bounds.height * 0.08f;
            Vector2 branch = localToWorld(bounds, brick.getRotationDegrees(), branchX, branchY);
            shapeRenderer.rectLine(end.x, end.y, branch.x, branch.y, 2.6f);
        }
    }

    /**
     * 蝜芾ˊ敺銝??賜????     */
    private void renderItems() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (FallingItem item : world.getFallingItems()) {
            Rectangle bounds = item.getBounds();
            switch (item.getType()) {
                case EXTRA_RESPAWN -> renderLifeItemIcon(bounds);
                case PADDLE_SCALE -> renderWidthItemIcon(bounds);
                case PADDLE_FULL -> renderFullPaddleItemIcon(bounds);
                case PADDLE_SHRINK -> renderShrinkItemIcon(bounds);
                case BALL_DAMAGE -> renderPowerItemIcon(bounds);
                case BALL_SPLIT -> renderSplitItemIcon(bounds);
                case BALL_BLAST -> renderBlastItemIcon(bounds);
                case BALL_SPEED -> renderSpeedItemIcon(bounds);
            }
        }
        shapeRenderer.end();
    }

    /**
     * 蝜芾ˊ憓?????摮?蝷箝?     */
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
     * 蝜芾ˊ憓?璈急▼撖砍漲??椰?喟悌?剖?蝷箝?     */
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

    private void renderFullPaddleItemIcon(Rectangle bounds) {
        shapeRenderer.setColor(0.64f, 0.94f, 1f, 0.2f);
        shapeRenderer.circle(bounds.x + bounds.width * 0.5f, bounds.y + bounds.height * 0.5f, bounds.width * 0.45f);
        shapeRenderer.setColor(ItemType.PADDLE_FULL.getColor());
        float left = bounds.x + ITEM_ICON_MARGIN * 0.7f;
        float right = bounds.x + bounds.width - ITEM_ICON_MARGIN * 0.7f;
        float centerY = bounds.y + bounds.height * 0.5f;
        float halfHeight = bounds.height * 0.12f;
        shapeRenderer.rect(left, centerY - halfHeight, right - left, halfHeight * 2f);
        shapeRenderer.rect(left, centerY - bounds.height * 0.2f, bounds.width * 0.08f, bounds.height * 0.4f);
        shapeRenderer.rect(right - bounds.width * 0.08f, centerY - bounds.height * 0.2f, bounds.width * 0.08f, bounds.height * 0.4f);
    }

    /**
     * 蝜芾ˊ憓??餅????瑞??怎?內??     */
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

    private void renderShrinkItemIcon(Rectangle bounds) {
        shapeRenderer.setColor(1f, 0.56f, 0.72f, 0.18f);
        shapeRenderer.circle(bounds.x + bounds.width * 0.5f, bounds.y + bounds.height * 0.5f, bounds.width * 0.45f);
        shapeRenderer.setColor(ItemType.PADDLE_SHRINK.getColor());
        float centerY = bounds.y + bounds.height * 0.5f;
        float leftTip = bounds.x + ITEM_ICON_MARGIN;
        float rightTip = bounds.x + bounds.width - ITEM_ICON_MARGIN;
        float bodyLeft = bounds.x + bounds.width * 0.38f;
        float bodyRight = bounds.x + bounds.width * 0.62f;
        float halfHeight = bounds.height * 0.12f;
        float arrowSize = bounds.width * 0.16f;
        shapeRenderer.rect(bodyLeft, centerY - halfHeight, bodyRight - bodyLeft, halfHeight * 2f);
        shapeRenderer.triangle(bodyLeft, centerY, leftTip, centerY + arrowSize, leftTip, centerY - arrowSize);
        shapeRenderer.triangle(bodyRight, centerY, rightTip, centerY + arrowSize, rightTip, centerY - arrowSize);
    }

    private void renderSplitItemIcon(Rectangle bounds) {
        float centerX = bounds.x + bounds.width * 0.5f;
        float centerY = bounds.y + bounds.height * 0.5f;
        float radius = bounds.width * 0.12f;
        shapeRenderer.setColor(1f, 0.95f, 0.64f, 0.2f);
        shapeRenderer.circle(centerX, centerY, bounds.width * 0.48f);
        shapeRenderer.setColor(ItemType.BALL_SPLIT.getColor());
        shapeRenderer.circle(centerX, centerY + bounds.height * 0.18f, radius);
        shapeRenderer.circle(centerX - bounds.width * 0.22f, centerY - bounds.height * 0.12f, radius);
        shapeRenderer.circle(centerX + bounds.width * 0.22f, centerY - bounds.height * 0.12f, radius);
        shapeRenderer.setColor(1f, 0.98f, 0.9f, 0.7f);
        shapeRenderer.rectLine(centerX, centerY + bounds.height * 0.08f, centerX - bounds.width * 0.16f, centerY - bounds.height * 0.04f, 4f);
        shapeRenderer.rectLine(centerX, centerY + bounds.height * 0.08f, centerX + bounds.width * 0.16f, centerY - bounds.height * 0.04f, 4f);
    }

    private void renderBlastItemIcon(Rectangle bounds) {
        float centerX = bounds.x + bounds.width * 0.5f;
        float centerY = bounds.y + bounds.height * 0.5f;
        shapeRenderer.setColor(1f, 0.76f, 0.34f, 0.2f);
        shapeRenderer.circle(centerX, centerY, bounds.width * 0.48f);
        shapeRenderer.setColor(ItemType.BALL_BLAST.getColor());
        for (int index = 0; index < 8; index++) {
            float angle = index * 45f;
            float inner = bounds.width * 0.13f;
            float outer = bounds.width * 0.3f;
            float spread = index % 2 == 0 ? 10f : 0f;
            Vector2 start = new Vector2(centerX, centerY).mulAdd(new Vector2(1f, 0f).setAngleDeg(angle), inner);
            Vector2 left = new Vector2(centerX, centerY).mulAdd(new Vector2(1f, 0f).setAngleDeg(angle - 12f - spread), outer);
            Vector2 right = new Vector2(centerX, centerY).mulAdd(new Vector2(1f, 0f).setAngleDeg(angle + 12f + spread), outer);
            shapeRenderer.triangle(start.x, start.y, left.x, left.y, right.x, right.y);
        }
        shapeRenderer.setColor(1f, 0.96f, 0.78f, 0.95f);
        shapeRenderer.circle(centerX, centerY, bounds.width * 0.12f);
    }

    private void renderSpeedItemIcon(Rectangle bounds) {
        float centerX = bounds.x + bounds.width * 0.5f;
        float bottom = bounds.y + ITEM_ICON_MARGIN;
        float top = bounds.y + bounds.height - ITEM_ICON_MARGIN;
        shapeRenderer.setColor(0.48f, 0.76f, 1f, 0.2f);
        shapeRenderer.circle(centerX, bounds.y + bounds.height * 0.5f, bounds.width * 0.48f);
        shapeRenderer.setColor(0.82f, 0.94f, 1f, 0.9f);
        shapeRenderer.triangle(centerX, top, centerX - bounds.width * 0.1f, bounds.y + bounds.height * 0.42f, centerX + bounds.width * 0.1f, bounds.y + bounds.height * 0.42f);
        shapeRenderer.circle(centerX, bottom + bounds.height * 0.18f, bounds.width * 0.12f);
        shapeRenderer.setColor(ItemType.BALL_SPEED.getColor());
        shapeRenderer.triangle(centerX, bounds.y + bounds.height * 0.86f, centerX - bounds.width * 0.18f, bounds.y + bounds.height * 0.38f, centerX + bounds.width * 0.18f, bounds.y + bounds.height * 0.38f);
        shapeRenderer.circle(centerX, bottom + bounds.height * 0.18f, bounds.width * 0.08f);
        shapeRenderer.setColor(0.68f, 0.86f, 1f, 0.55f);
        shapeRenderer.rectLine(centerX - bounds.width * 0.2f, centerY(bounds, 0.36f), centerX - bounds.width * 0.33f, centerY(bounds, 0.24f), 4f);
        shapeRenderer.rectLine(centerX + bounds.width * 0.2f, centerY(bounds, 0.36f), centerX + bounds.width * 0.33f, centerY(bounds, 0.24f), 4f);
    }

    private float centerY(Rectangle bounds, float scale) {
        return bounds.y + bounds.height * scale;
    }

    /**
     * 蝜芾ˊ璈急▼????怎????憭???     */
    private void renderPaddleAndBall() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(PADDLE_COLOR);
        shapeRenderer.rect(world.getPaddleBounds().x, world.getPaddleBounds().y, world.getPaddleBounds().width, world.getPaddleBounds().height);
        shapeRenderer.setColor(0.72f, 0.88f, 1f, 0.35f);
        shapeRenderer.rect(world.getPaddleBounds().x, world.getPaddleBounds().y + world.getPaddleBounds().height - 8f, world.getPaddleBounds().width, 8f);
        for (BallState ball : world.getBalls()) {
            renderBallEffects(ball);
            shapeRenderer.setColor(ball.getColorTint());
            shapeRenderer.circle(ball.getCenter().x, ball.getCenter().y, world.getBallRadius(ball));
            renderBallHighlight(ball);
        }
        shapeRenderer.end();
    }

    private boolean isMaxPowerFlashOn(float elapsed) {
        int step = (int) Math.floor(elapsed / MAX_POWER_FLASH_STEP);
        return MAX_POWER_FLASH_PATTERN[Math.floorMod(step, MAX_POWER_FLASH_PATTERN.length)] == 1;
    }

    private void renderBallEffects(BallState ball) {
        if (ball.getVisualStyle() == BallState.VisualStyle.FIRE || ball.getVisualStyle() == BallState.VisualStyle.SPEED) {
            renderFlameTrail(ball);
        }
        if (ball.isExplosive()) {
            renderBlastSmokeTrail(ball);
            float pulse = 0.88f + 0.12f * MathUtils.sin(world.getElapsedTime() * 9f);
            float radius = world.getBallRadius(ball);
            shapeRenderer.setColor(1f, 0.72f, 0.24f, 0.18f);
            shapeRenderer.circle(ball.getCenter().x, ball.getCenter().y, radius * 1.85f * pulse);
        }
        if (ball.getDamage() >= 3 && isMaxPowerFlashOn(world.getElapsedTime())) {
            float radius = world.getBallRadius(ball);
            Color tint = ball.getVisualStyle() == BallState.VisualStyle.SPEED
                    ? Color.valueOf("9ad9ff")
                    : Color.valueOf("fff5d1");
            shapeRenderer.setColor(tint.r, tint.g, tint.b, 0.28f);
            shapeRenderer.circle(ball.getCenter().x, ball.getCenter().y, radius * 1.95f);
        }
    }

    private void renderBallHighlight(BallState ball) {
        float radius = world.getBallRadius(ball);
        if (ball.getDamage() >= 3) {
            if (isMaxPowerFlashOn(world.getElapsedTime())) {
                shapeRenderer.setColor(1f, 1f, 0.94f, 0.72f);
                shapeRenderer.circle(ball.getCenter().x - radius * 0.22f, ball.getCenter().y + radius * 0.24f, radius * 0.42f);
            } else {
                shapeRenderer.setColor(1f, 1f, 0.96f, 0.32f);
                shapeRenderer.circle(ball.getCenter().x - radius * 0.16f, ball.getCenter().y + radius * 0.18f, radius * 0.2f);
            }
            return;
        }
        if (ball.isExplosive()) {
            shapeRenderer.setColor(0.12f, 0.1f, 0.09f, 0.92f);
            shapeRenderer.circle(ball.getCenter().x, ball.getCenter().y, radius * 0.58f);
            for (int index = 0; index < 5; index++) {
                float angle = index * 72f + world.getElapsedTime() * 12f;
                Vector2 ember = new Vector2(ball.getCenter()).mulAdd(new Vector2(1f, 0f).setAngleDeg(angle), radius * 0.36f);
                shapeRenderer.setColor(index % 2 == 0 ? 0.24f : 0.16f, 0.14f, 0.12f, 0.85f);
                shapeRenderer.circle(ember.x, ember.y, radius * (index % 2 == 0 ? 0.13f : 0.1f));
            }
            shapeRenderer.setColor(1f, 0.96f, 0.76f, 0.52f);
            shapeRenderer.circle(ball.getCenter().x - radius * 0.14f, ball.getCenter().y + radius * 0.18f, radius * 0.18f);
            return;
        }
        shapeRenderer.setColor(1f, 1f, 1f, 0.3f);
        shapeRenderer.circle(ball.getCenter().x - radius * 0.14f, ball.getCenter().y + radius * 0.18f, radius * 0.18f);
    }

    /**
     * 蝜芾ˊ頝?賜??孵???啣偏瘚?摮?     */
    private void renderFlameTrail(BallState ball) {
        Vector2 direction = new Vector2(ball.getVelocity());
        if (direction.isZero(0.001f)) {
            direction.set(0f, 1f);
        } else {
            direction.nor();
        }
        Vector2 backward = new Vector2(direction).scl(-1f);
        Vector2 side = new Vector2(-direction.y, direction.x);
        float baseRadius = world.getBallRadius(ball);
        float elapsed = world.getElapsedTime();
        boolean speedStyle = ball.getVisualStyle() == BallState.VisualStyle.SPEED;
        float trailMultiplier = ball.getDamage() >= 3 ? MAX_POWER_TRAIL_LENGTH_MULTIPLIER : 1f;
        shapeRenderer.setColor(speedStyle ? 0.34f : 1f, speedStyle ? 0.72f : 0.48f, speedStyle ? 1f : 0.12f, ball.getDamage() >= 3 ? 0.24f : 0.18f);
        shapeRenderer.circle(ball.getCenter().x, ball.getCenter().y, baseRadius * (ball.getDamage() >= 3 ? 2.5f : 2.1f));
        for (int index = 0; index < FLAME_PARTICLE_COUNT; index++) {
            float progress = (index + MathUtils.random()) / FLAME_PARTICLE_COUNT;
            float distance = progress * (baseRadius * 8.5f * trailMultiplier);
            float lateralScale = speedStyle ? 0.55f : 0.9f;
            float lateralOffset = MathUtils.random(-1f, 1f) * baseRadius * (lateralScale - progress * 0.35f);
            float flicker = 0.8f + 0.2f * MathUtils.sin(elapsed * 18f + index * 1.7f);
            float radius = (baseRadius * (0.95f - progress * 0.65f)) * flicker;
            float alpha = 0.5f * (1f - progress);
            float x = ball.getCenter().x + backward.x * distance + side.x * lateralOffset;
            float y = ball.getCenter().y + backward.y * distance + side.y * lateralOffset;
            if (speedStyle) {
                shapeRenderer.setColor(0.38f, 0.68f + 0.22f * (1f - progress), 1f, alpha * 0.96f);
            } else if (ball.getDamage() >= 3) {
                shapeRenderer.setColor(1f, 0.36f + 0.32f * (1f - progress), 0.16f, alpha * 1.08f);
            } else {
                shapeRenderer.setColor(1f, 0.42f + 0.25f * (1f - progress), 0.12f, alpha);
            }
            shapeRenderer.circle(x, y, Math.max(radius, 2f));
            if (index < FLAME_PARTICLE_COUNT / 2) {
                if (speedStyle) {
                    shapeRenderer.setColor(0.82f, 0.94f, 1f, alpha * 0.55f);
                } else {
                    shapeRenderer.setColor(1f, 0.82f, ball.getDamage() >= 3 ? 0.52f : 0.35f, alpha * 0.65f);
                }
                shapeRenderer.circle(x, y, Math.max(radius * (speedStyle ? 0.32f : 0.45f), 1f));
            }
        }
        renderSmokeTrail(ball, backward, side, baseRadius, elapsed, trailMultiplier, speedStyle);
    }

    /**
     * 蝜芾ˊ?賜??怎敺??瘚??楚?箔蒂?郊蝮桀???     */
    private void renderSmokeTrail(BallState ball, Vector2 backward, Vector2 side, float baseRadius, float elapsed, float trailMultiplier, boolean speedStyle) {
        for (int index = 0; index < SMOKE_PARTICLE_COUNT; index++) {
            float progress = (index + MathUtils.random()) / SMOKE_PARTICLE_COUNT;
            float distance = baseRadius * (3.4f + progress * 10.5f) * trailMultiplier;
            float jitter = MathUtils.sin(elapsed * (8f + index) + index * 2.3f) * baseRadius * 0.25f;
            float lateralOffset = MathUtils.random(-1f, 1f) * baseRadius * ((speedStyle ? 0.9f : 1.4f) - progress * 0.5f) + jitter;
            float radius = baseRadius * (1.18f - progress * 0.74f);
            float alpha = 0.24f * (1f - progress);
            float x = ball.getCenter().x + backward.x * distance + side.x * lateralOffset;
            float y = ball.getCenter().y + backward.y * distance + side.y * lateralOffset;
            if (speedStyle) {
                shapeRenderer.setColor(0.72f, 0.84f, 1f, alpha * 0.9f);
            } else {
                shapeRenderer.setColor(0.9f, 0.93f, 0.96f, alpha);
            }
            shapeRenderer.circle(x, y, Math.max(radius, 1.4f));
        }
    }

    private void renderBlastSmokeTrail(BallState ball) {
        Vector2 direction = new Vector2(ball.getVelocity());
        if (direction.isZero(0.001f)) {
            direction.set(0f, 1f);
        } else {
            direction.nor();
        }
        Vector2 backward = new Vector2(direction).scl(-1f);
        Vector2 side = new Vector2(-direction.y, direction.x);
        float baseRadius = world.getBallRadius(ball);
        float elapsed = world.getElapsedTime();
        for (int index = 0; index < BLAST_SMOKE_PARTICLE_COUNT; index++) {
            float progress = (index + MathUtils.random()) / BLAST_SMOKE_PARTICLE_COUNT;
            float distance = baseRadius * (2.8f + progress * 8.6f);
            float lateralOffset = MathUtils.sin(elapsed * (6f + index) + index * 1.9f) * baseRadius * 0.2f
                    + MathUtils.random(-1f, 1f) * baseRadius * (0.9f - progress * 0.35f);
            float radius = baseRadius * (0.95f - progress * 0.45f);
            float alpha = 0.2f * (1f - progress);
            float x = ball.getCenter().x + backward.x * distance + side.x * lateralOffset;
            float y = ball.getCenter().y + backward.y * distance + side.y * lateralOffset;
            shapeRenderer.setColor(0.94f, 0.96f, 0.98f, alpha);
            shapeRenderer.circle(x, y, Math.max(radius, 1.2f));
        }
    }

    /**
     * 蝜芾ˊ???????皜祈岫?刻??閮?     */
    private void renderHud() {
        batch.begin();
        font.draw(batch, level.getTitle(), layout.getWallThickness() + 36f, layout.getWorldHeight() - layout.getWallThickness() - 36f);
        font.draw(batch, AppText.HUD_SCORE + world.getScore(), layout.getWallThickness() + 36f, layout.getWorldHeight() - layout.getWallThickness() - 96f);
        font.draw(batch, AppText.HUD_BALL + world.getCurrentBallCount() + "/" + world.getMaxBallCount(), layout.getWallThickness() + 36f, layout.getWallThickness() + 84f);
        font.draw(batch, AppText.HUD_DAMAGE + formatDamageHud(), layout.getWallThickness() + 36f, layout.getWallThickness() + 144f);
        font.draw(batch, AppText.HUD_PADDLE + formatPaddleHud(), layout.getWallThickness() + 36f, layout.getWallThickness() + 204f);
        font.draw(batch, AppText.HUD_TOTAL + scoreRepository.getTotalScore(), layout.getWorldWidth() - 420f, layout.getWallThickness() + 144f);
        font.draw(batch, AppText.HUD_TIME + formatElapsedTime(world.getElapsedTime()), layout.getWorldWidth() - 420f, layout.getWallThickness() + 84f);
        if (!world.isBallLaunched() && !world.isGameOver()) {
            glyphLayout.setText(font, AppText.HUD_LAUNCH);
            font.draw(batch, glyphLayout, (layout.getWorldWidth() - glyphLayout.width) * 0.5f, world.getPaddleBounds().y + 220f);
        }
        batch.end();

        if (!world.isGameOver()) {
            renderPauseButton();
        }
    }

    private void renderPauseButton() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.11f, 0.18f, 0.24f, 0.58f);
        shapeRenderer.rect(pauseButtonBounds.x, pauseButtonBounds.y, pauseButtonBounds.width, pauseButtonBounds.height);
        shapeRenderer.setColor(0.5f, 0.78f, 1f, 0.22f);
        shapeRenderer.rect(pauseButtonBounds.x, pauseButtonBounds.y + pauseButtonBounds.height - 10f, pauseButtonBounds.width, 10f);
        shapeRenderer.setColor(0.92f, 0.97f, 1f, 1f);
        float barWidth = 16f;
        float barHeight = 46f;
        float gap = 14f;
        float centerX = pauseButtonBounds.x + pauseButtonBounds.width * 0.5f;
        float centerY = pauseButtonBounds.y + pauseButtonBounds.height * 0.5f;
        shapeRenderer.rect(centerX - gap * 0.5f - barWidth, centerY - barHeight * 0.5f, barWidth, barHeight);
        shapeRenderer.rect(centerX + gap * 0.5f, centerY - barHeight * 0.5f, barWidth, barHeight);
        shapeRenderer.end();
    }

    /**
     * 蝜芾ˊ?怠?銝剔????桃蔗????     */
    private void renderPauseOverlay() {
        if (!paused || world.isGameOver()) {
            return;
        }
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0f, 0f, 0f, 0.18f);
        shapeRenderer.rect(0f, 0f, layout.getWorldWidth(), layout.getWorldHeight());
        shapeRenderer.setColor(0.11f, 0.18f, 0.24f, 0.45f);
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
     * 撠????豢撘???MM:SS 摮葡??     */
    private String formatElapsedTime(float elapsedSeconds) {
        int totalSeconds = (int) elapsedSeconds;
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    private String formatDamageHud() {
        if (world.getCurrentBallDamageRemaining() <= 0f || world.getCurrentBallDamage() <= 1) {
            return Integer.toString(world.getCurrentBallDamage());
        }
        return world.getCurrentBallDamage() + " (" + (int) Math.ceil(world.getCurrentBallDamageRemaining()) + "s)";
    }

    private String formatPaddleHud() {
        if (world.getCurrentFullPaddleRemaining() > 0f) {
            return "MAX (" + (int) Math.ceil(world.getCurrentFullPaddleRemaining()) + "s)";
        }
        return String.format("%.1fx", world.getCurrentPaddleScale());
    }

    /**
     * ?券??脩???蝜芾ˊ銝剖亢閬?閮??     */
    private void renderGameOverOverlay() {
        if (!world.isGameOver()) {
            return;
        }
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(OVERLAY_COLOR);
        shapeRenderer.rect(0f, 0f, layout.getWorldWidth(), layout.getWorldHeight());
        shapeRenderer.setColor(0.12f, 0.25f, 0.4f, 0.42f);
        shapeRenderer.rect(gameOverButtonBounds.x, gameOverButtonBounds.y, gameOverButtonBounds.width, gameOverButtonBounds.height);
        shapeRenderer.setColor(0.5f, 0.78f, 1f, 0.2f);
        shapeRenderer.rect(gameOverButtonBounds.x, gameOverButtonBounds.y + gameOverButtonBounds.height - 14f, gameOverButtonBounds.width, 14f);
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
     * 憿舐內?恍??甇交?敶望????????     */
    @Override
    public void show() {
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
        camera.position.set(layout.getWorldWidth() * 0.5f, layout.getWorldHeight() * 0.5f, 0f);
        camera.update();
    }

    /**
     * 瘥?撟?湔銝?銝虫?摨???Ｘ葡??     */
    @Override
    public void render(float delta) {
        audio.update(delta);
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
     * 閬?撠箏站?寡????唳?啗????     */
    @Override
    public void resize(int width, int height) { viewport.update(width, height, true); }

    /**
     * 靽? Screen ??望?隞嚗?⊿?憭???     */
    @Override
    public void pause() {
    }

    /**
     * 靽? Screen ??望?隞嚗?⊿?憭???     */
    @Override
    public void resume() {
    }

    /**
     * 靽? Screen ??望?隞嚗?⊿?憭???     */
    @Override
    public void hide() {
    }

    /**
     * ???恍?????皞?     */
    @Override
    public void dispose() {
        shapeRenderer.dispose();
        batch.dispose();
        font.dispose();
    }
}
