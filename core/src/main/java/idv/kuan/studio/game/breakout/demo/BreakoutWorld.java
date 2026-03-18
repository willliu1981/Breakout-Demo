package idv.kuan.studio.game.breakout.demo;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

import java.util.Random;

/**
 * 管理 Breakout 一局遊戲的狀態、球體物理與碰撞結果。
 */
public final class BreakoutWorld {
    private static final int COLLISION_DAMAGE = 1;

    private final BreakoutSceneLayout layout;
    private final Array<BrickBlock> bricks;
    private final Rectangle paddleBounds;
    private final Vector2 ballCenter;
    private final Vector2 ballVelocity;
    private final float ballRadius;
    private final int maxBallCount;
    private final Random random;
    private boolean ballLaunched;
    private boolean bouncePending;
    private boolean missPending;
    private boolean victoryPending;
    private boolean defeatPending;
    private int score;
    private int respawnsRemaining;
    private float elapsedTime;
    private GameResult result;

    /**
     * 建立一局新的遊戲世界。
     */
    public BreakoutWorld(BreakoutSceneLayout layout) {
        this.layout = layout;
        random = new Random();
        bricks = createBricks(layout.createBrickBounds());
        paddleBounds = layout.createInitialPaddle();
        ballCenter = layout.createBallAbovePaddle(paddleBounds);
        ballVelocity = new Vector2();
        ballRadius = layout.getBallDiameter() * 0.5f;
        maxBallCount = AppConfig.BALL_RESPAWNS + 1;
        respawnsRemaining = AppConfig.BALL_RESPAWNS;
        result = GameResult.IN_PROGRESS;
    }

    /**
     * 依照版面建立帶顏色與血量的磚塊清單。
     */
    private Array<BrickBlock> createBricks(Array<Rectangle> boundsList) {
        Array<BrickBlock> created = new Array<>(boundsList.size);
        Color[] colorPool = createColorPool();
        for (Rectangle bounds : boundsList) {
            created.add(new BrickBlock(
                    bounds,
                    colorPool[MathUtils.random(colorPool.length - 1)],
                    AppConfig.BRICK_HIT_POINTS
            ));
        }
        return created;
    }

    /**
     * 產生本局使用的七種隨機磚塊顏色。
     */
    private Color[] createColorPool() {
        Color[] colors = new Color[7];
        for (int index = 0; index < colors.length; index++) {
            float hue = random.nextFloat() * 360f;
            float saturation = MathUtils.random(0.6f, 0.85f);
            float value = MathUtils.random(0.85f, 1f);
            colors[index] = hsvToColor(hue, saturation, value);
        }
        return colors;
    }

    /**
     * 將 HSV 色相轉成 libGDX 可用的 RGB 顏色。
     */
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

    /**
     * 推進一幀遊戲邏輯。
     */
    public void update(float delta, float paddleDirection, Float paddleTargetX, boolean launchRequested) {
        updatePaddle(delta, paddleDirection, paddleTargetX);
        if (result != GameResult.IN_PROGRESS) {
            return;
        }

        elapsedTime += delta;
        if (!ballLaunched) {
            ballCenter.set(layout.createBallAbovePaddle(paddleBounds));
            if (launchRequested) {
                launchBall();
            }
            return;
        }

        Vector2 previousCenter = new Vector2(ballCenter);
        ballCenter.mulAdd(ballVelocity, delta);

        handleWallCollisions();
        handlePaddleCollision();
        handleBrickCollision(previousCenter);
        handleBallLoss();
    }

    /**
     * 更新橫桿位置，支援鍵盤與觸控兩種控制。
     */
    private void updatePaddle(float delta, float paddleDirection, Float paddleTargetX) {
        paddleBounds.x += paddleDirection * AppConfig.PADDLE_SPEED * delta;
        if (paddleTargetX != null) {
            paddleBounds.x = paddleTargetX - paddleBounds.width * 0.5f;
        }
        paddleBounds.x = MathUtils.clamp(
                paddleBounds.x,
                layout.getWallThickness(),
                layout.getWorldWidth() - layout.getWallThickness() - paddleBounds.width
        );
    }

    /**
     * 依照需求從法線左右 45 度內隨機發射球。
     */
    private void launchBall() {
        float directionSign = random.nextBoolean() ? 1f : -1f;
        float angleOffset = random.nextFloat() * AppConfig.LAUNCH_ANGLE_LIMIT;
        float radians = angleOffset * MathUtils.degreesToRadians;
        ballVelocity.set(
                directionSign * MathUtils.sin(radians) * AppConfig.BALL_SPEED,
                MathUtils.cos(radians) * AppConfig.BALL_SPEED
        );
        ballLaunched = true;
    }

    /**
     * 處理左右牆與上牆反彈。
     */
    private void handleWallCollisions() {
        if (ballCenter.x - ballRadius <= layout.getWallThickness()) {
            ballCenter.x = layout.getWallThickness() + ballRadius;
            ballVelocity.x = Math.abs(ballVelocity.x);
            queueBounce();
        }
        if (ballCenter.x + ballRadius >= layout.getWorldWidth() - layout.getWallThickness()) {
            ballCenter.x = layout.getWorldWidth() - layout.getWallThickness() - ballRadius;
            ballVelocity.x = -Math.abs(ballVelocity.x);
            queueBounce();
        }
        if (ballCenter.y + ballRadius >= layout.getWorldHeight() - layout.getWallThickness()) {
            ballCenter.y = layout.getWorldHeight() - layout.getWallThickness() - ballRadius;
            ballVelocity.y = -Math.abs(ballVelocity.y);
            queueBounce();
        }
    }

    /**
     * 處理球撞到橫桿時的反彈角度。
     */
    private void handlePaddleCollision() {
        if (ballVelocity.y >= 0f || !intersectsCircleRectangle(ballCenter, ballRadius, paddleBounds)) {
            return;
        }

        ballCenter.y = paddleBounds.y + paddleBounds.height + ballRadius + 2f;
        float relativeHit = (ballCenter.x - paddleBounds.x) / paddleBounds.width;
        float normalized = MathUtils.clamp(relativeHit * 2f - 1f, -1f, 1f);
        float angle = normalized * AppConfig.LAUNCH_ANGLE_LIMIT;
        float radians = angle * MathUtils.degreesToRadians;
        ballVelocity.set(
                MathUtils.sin(radians) * AppConfig.BALL_SPEED,
                MathUtils.cos(radians) * AppConfig.BALL_SPEED
        );
        queueBounce();
    }

    /**
     * 處理球撞磚塊、扣血、加分與勝利判定。
     */
    private void handleBrickCollision(Vector2 previousCenter) {
        for (int index = 0; index < bricks.size; index++) {
            BrickBlock brick = bricks.get(index);
            Rectangle bounds = brick.getBounds();
            if (!intersectsCircleRectangle(ballCenter, ballRadius, bounds)) {
                continue;
            }

            reflectFromRectangle(bounds, previousCenter);
            if (brick.applyHit(COLLISION_DAMAGE)) {
                bricks.removeIndex(index);
            }
            score += 1;
            queueBounce();

            if (bricks.isEmpty()) {
                result = GameResult.VICTORY;
                ballLaunched = false;
                ballVelocity.setZero();
                victoryPending = true;
            }
            break;
        }
    }

    /**
     * 依球進入磚塊的方向修正反彈向量。
     */
    private void reflectFromRectangle(Rectangle rectangle, Vector2 previousCenter) {
        float left = rectangle.x;
        float right = rectangle.x + rectangle.width;
        float bottom = rectangle.y;
        float top = rectangle.y + rectangle.height;

        if (previousCenter.x + ballRadius <= left) {
            ballCenter.x = left - ballRadius;
            ballVelocity.x = -Math.abs(ballVelocity.x);
            return;
        }
        if (previousCenter.x - ballRadius >= right) {
            ballCenter.x = right + ballRadius;
            ballVelocity.x = Math.abs(ballVelocity.x);
            return;
        }
        if (previousCenter.y + ballRadius <= bottom) {
            ballCenter.y = bottom - ballRadius;
            ballVelocity.y = -Math.abs(ballVelocity.y);
            return;
        }
        if (previousCenter.y - ballRadius >= top) {
            ballCenter.y = top + ballRadius;
            ballVelocity.y = Math.abs(ballVelocity.y);
            return;
        }

        float overlapLeft = Math.abs((ballCenter.x + ballRadius) - left);
        float overlapRight = Math.abs(right - (ballCenter.x - ballRadius));
        float overlapBottom = Math.abs((ballCenter.y + ballRadius) - bottom);
        float overlapTop = Math.abs(top - (ballCenter.y - ballRadius));
        float minOverlap = Math.min(Math.min(overlapLeft, overlapRight), Math.min(overlapBottom, overlapTop));

        if (minOverlap == overlapLeft) {
            ballCenter.x = left - ballRadius;
            ballVelocity.x = -Math.abs(ballVelocity.x);
        } else if (minOverlap == overlapRight) {
            ballCenter.x = right + ballRadius;
            ballVelocity.x = Math.abs(ballVelocity.x);
        } else if (minOverlap == overlapBottom) {
            ballCenter.y = bottom - ballRadius;
            ballVelocity.y = -Math.abs(ballVelocity.y);
        } else {
            ballCenter.y = top + ballRadius;
            ballVelocity.y = Math.abs(ballVelocity.y);
        }
    }

    /**
     * 檢查球與矩形是否相交。
     */
    private boolean intersectsCircleRectangle(Vector2 center, float radius, Rectangle rectangle) {
        float closestX = MathUtils.clamp(center.x, rectangle.x, rectangle.x + rectangle.width);
        float closestY = MathUtils.clamp(center.y, rectangle.y, rectangle.y + rectangle.height);
        float dx = center.x - closestX;
        float dy = center.y - closestY;
        return dx * dx + dy * dy <= radius * radius;
    }

    /**
     * 檢查球是否落出下邊界，並處理重生或失敗。
     */
    private void handleBallLoss() {
        if (ballCenter.y + ballRadius >= 0f) {
            return;
        }

        missPending = true;
        respawnsRemaining -= 1;
        ballLaunched = false;
        ballVelocity.setZero();
        if (respawnsRemaining < 0) {
            respawnsRemaining = 0;
        }
        if (respawnsRemaining == 0) {
            result = GameResult.DEFEAT;
            defeatPending = true;
            return;
        }
        ballCenter.set(layout.createBallAbovePaddle(paddleBounds));
    }

    /** 標記本幀發生碰撞音效。 */
    private void queueBounce() {
        bouncePending = true;
    }

    /** 讀取並清除碰撞事件。 */
    public boolean consumeBounceEvent() {
        boolean value = bouncePending;
        bouncePending = false;
        return value;
    }

    /** 讀取並清除落底事件。 */
    public boolean consumeMissEvent() {
        boolean value = missPending;
        missPending = false;
        return value;
    }

    /** 讀取並清除勝利事件。 */
    public boolean consumeVictoryEvent() {
        boolean value = victoryPending;
        victoryPending = false;
        return value;
    }

    /** 讀取並清除失敗事件。 */
    public boolean consumeDefeatEvent() {
        boolean value = defeatPending;
        defeatPending = false;
        return value;
    }

    /** 取得剩餘磚塊。 */
    public Array<BrickBlock> getBricks() {
        return bricks;
    }

    /** 取得橫桿碰撞範圍。 */
    public Rectangle getPaddleBounds() {
        return paddleBounds;
    }

    /** 取得球心位置。 */
    public Vector2 getBallCenter() {
        return ballCenter;
    }

    /** 取得球半徑。 */
    public float getBallRadius() {
        return ballRadius;
    }

    /** 取得目前分數。 */
    public int getScore() {
        return score;
    }

    /** 取得白球當前數量。 */
    public int getCurrentBallCount() {
        return result == GameResult.DEFEAT ? 0 : respawnsRemaining;
    }

    /** 取得白球最大數量。 */
    public int getMaxBallCount() {
        return maxBallCount - 1;
    }

    /** 取得已經經過的秒數。 */
    public float getElapsedTime() {
        return elapsedTime;
    }

    /** 取得當前是否仍有飛行中的球。 */
    public boolean isBallLaunched() {
        return ballLaunched;
    }

    /** 取得遊戲結果。 */
    public GameResult getResult() {
        return result;
    }

    /** 取得遊戲是否已結束。 */
    public boolean isGameOver() {
        return result != GameResult.IN_PROGRESS;
    }
}
