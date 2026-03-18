package idv.kuan.studio.game.breakout.demo.world;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import idv.kuan.studio.game.breakout.demo.config.GameBalanceConfig;
import idv.kuan.studio.game.breakout.demo.model.BrickBlock;
import idv.kuan.studio.game.breakout.demo.model.BrickMaterial;
import idv.kuan.studio.game.breakout.demo.model.FallingItem;
import idv.kuan.studio.game.breakout.demo.model.GameResult;
import idv.kuan.studio.game.breakout.demo.model.ItemType;

import java.util.Random;

/**
 * 管理 Breakout 的遊戲規則、碰撞判定、道具與狀態流轉。
 */
public final class BreakoutWorld {
    private final BreakoutSceneLayout layout;
    private final Array<BrickBlock> bricks;
    private final Array<FallingItem> fallingItems;
    private final Rectangle paddleBounds;
    private final Vector2 ballCenter;
    private final Vector2 ballVelocity;
    private final float ballRadius;
    private final float basePaddleWidth;
    private final int maxRespawns;
    private final Random random;
    private boolean ballLaunched;
    private boolean bouncePending;
    private boolean missPending;
    private boolean pickupPending;
    private boolean victoryPending;
    private boolean defeatPending;
    private int score;
    private int respawnsRemaining;
    private int currentBallDamage;
    private float currentPaddleScale;
    private float elapsedTime;
    private GameResult result;

    /**
     * 建立遊戲世界，並初始化磚塊、橫桿、白球與計分狀態。
     */
    public BreakoutWorld(BreakoutSceneLayout layout) {
        this.layout = layout;
        random = new Random();
        bricks = createBricks(layout.createBrickBounds());
        fallingItems = new Array<>();
        paddleBounds = layout.createInitialPaddle();
        ballCenter = layout.createBallAbovePaddle(paddleBounds);
        ballVelocity = new Vector2();
        ballRadius = layout.getBallDiameter() * 0.5f;
        basePaddleWidth = layout.getBasePaddleWidth();
        maxRespawns = GameBalanceConfig.BASE_RESPAWNS;
        respawnsRemaining = maxRespawns;
        currentBallDamage = 1;
        currentPaddleScale = 1f;
        result = GameResult.IN_PROGRESS;
    }

    /**
     * 依照版面資料建立每一顆磚塊，並套用材質與顏色。
     */
    private Array<BrickBlock> createBricks(Array<Rectangle> boundsList) {
        Array<BrickBlock> created = new Array<>(boundsList.size);
        Color[] colorPool = createColorPool();
        for (Rectangle bounds : boundsList) {
            Color primaryColor = colorPool[MathUtils.random(colorPool.length - 1)];
            boolean hardMaterial = random.nextFloat() < GameBalanceConfig.HARD_BRICK_CHANCE;
            BrickMaterial material = hardMaterial ? BrickMaterial.HARD : BrickMaterial.NORMAL;
            int hitPoints = hardMaterial
                    ? GameBalanceConfig.HARD_BRICK_HIT_POINTS
                    : GameBalanceConfig.BASE_BRICK_HIT_POINTS;
            Color secondaryColor = new Color(primaryColor).lerp(Color.WHITE, 0.35f);
            created.add(new BrickBlock(bounds, primaryColor, secondaryColor, material, hitPoints));
        }
        return created;
    }

    /**
     * 建立七種隨機顏色，供磚塊初始化時挑選。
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
     * 將 HSV 顏色轉換為 libGDX 可直接使用的 RGB 顏色。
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
     * 更新橫桿、白球、掉落道具、碰撞與勝負結果。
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
        } else {
            Vector2 previousCenter = new Vector2(ballCenter);
            ballCenter.mulAdd(ballVelocity, delta);

            handleWallCollisions();
            handlePaddleCollision();
            handleBrickCollision(previousCenter);
            handleBallLoss();
        }

        updateFallingItems(delta);
    }

    /**
     * 更新橫桿位置，並限制其不可超出左右牆壁。
     */
    private void updatePaddle(float delta, float paddleDirection, Float paddleTargetX) {
        paddleBounds.x += paddleDirection * GameBalanceConfig.PADDLE_SPEED * delta;
        if (paddleTargetX != null) {
            paddleBounds.x = paddleTargetX - paddleBounds.width * 0.5f;
        }
        clampPaddleWithinWalls();
    }

    /**
     * 依據目前寬度限制橫桿位置。
     */
    private void clampPaddleWithinWalls() {
        paddleBounds.x = MathUtils.clamp(
                paddleBounds.x,
                layout.getWallThickness(),
                layout.getWorldWidth() - layout.getWallThickness() - paddleBounds.width
        );
    }

    /**
     * 以向上法線左右各四十五度內的隨機角度發射白球。
     */
    private void launchBall() {
        float directionSign = random.nextBoolean() ? 1f : -1f;
        float angleOffset = random.nextFloat() * GameBalanceConfig.LAUNCH_ANGLE_LIMIT;
        float radians = angleOffset * MathUtils.degreesToRadians;
        ballVelocity.set(
                directionSign * MathUtils.sin(radians) * GameBalanceConfig.BALL_SPEED,
                MathUtils.cos(radians) * GameBalanceConfig.BALL_SPEED
        );
        ballLaunched = true;
    }

    /**
     * 處理白球與左右牆、頂牆的反彈。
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
     * 處理白球撞擊橫桿後的反彈角度。
     */
    private void handlePaddleCollision() {
        if (ballVelocity.y >= 0f || !intersectsCircleRectangle(ballCenter, ballRadius, paddleBounds)) {
            return;
        }

        ballCenter.y = paddleBounds.y + paddleBounds.height + ballRadius + 2f;
        float relativeHit = (ballCenter.x - paddleBounds.x) / paddleBounds.width;
        float normalized = MathUtils.clamp(relativeHit * 2f - 1f, -1f, 1f);
        float angle = normalized * GameBalanceConfig.LAUNCH_ANGLE_LIMIT;
        float radians = angle * MathUtils.degreesToRadians;
        ballVelocity.set(
                MathUtils.sin(radians) * GameBalanceConfig.BALL_SPEED,
                MathUtils.cos(radians) * GameBalanceConfig.BALL_SPEED
        );
        queueBounce();
    }

    /**
     * 處理白球撞擊磚塊、扣血、得分、掉落道具與勝利判定。
     */
    private void handleBrickCollision(Vector2 previousCenter) {
        for (int index = 0; index < bricks.size; index++) {
            BrickBlock brick = bricks.get(index);
            Rectangle bounds = brick.getBounds();
            if (!intersectsCircleRectangle(ballCenter, ballRadius, bounds)) {
                continue;
            }

            reflectFromRectangle(bounds, previousCenter);
            boolean destroyed = brick.applyHit(currentBallDamage);
            score += 1;
            queueBounce();

            if (destroyed) {
                trySpawnItem(brick);
                bricks.removeIndex(index);
                if (bricks.isEmpty()) {
                    result = GameResult.VICTORY;
                    ballLaunched = false;
                    ballVelocity.setZero();
                    victoryPending = true;
                }
            }
            break;
        }
    }

    /**
     * 依據機率建立掉落道具。
     */
    private void trySpawnItem(BrickBlock brick) {
        if (random.nextFloat() > GameBalanceConfig.ITEM_DROP_CHANCE) {
            return;
        }

        ItemType[] itemTypes = ItemType.values();
        ItemType type = itemTypes[random.nextInt(itemTypes.length)];
        float size = GameBalanceConfig.ITEM_SIZE;
        Rectangle bounds = brick.getBounds();
        float x = bounds.x + (bounds.width - size) * 0.5f;
        float y = bounds.y + (bounds.height - size) * 0.5f;
        fallingItems.add(new FallingItem(
                type,
                new Rectangle(x, y, size, size),
                new Vector2(0f, -GameBalanceConfig.ITEM_FALL_SPEED)
        ));
    }

    /**
     * 更新掉落道具位置，並判斷是否被橫桿吃到。
     */
    private void updateFallingItems(float delta) {
        for (int index = fallingItems.size - 1; index >= 0; index--) {
            FallingItem item = fallingItems.get(index);
            Rectangle bounds = item.getBounds();
            bounds.y += item.getVelocity().y * delta;

            if (bounds.overlaps(paddleBounds)) {
                applyItem(item.getType());
                pickupPending = true;
                fallingItems.removeIndex(index);
                continue;
            }
            if (bounds.y + bounds.height < 0f) {
                fallingItems.removeIndex(index);
            }
        }
    }

    /**
     * 套用被吃到的道具效果。
     */
    private void applyItem(ItemType type) {
        switch (type) {
            case EXTRA_RESPAWN -> respawnsRemaining = Math.min(maxRespawns, respawnsRemaining + GameBalanceConfig.EXTRA_RESPAWN_GAIN);
            case BALL_DAMAGE -> currentBallDamage = Math.min(GameBalanceConfig.MAX_BALL_DAMAGE, currentBallDamage + GameBalanceConfig.BALL_DAMAGE_GAIN);
            case PADDLE_SCALE -> {
                currentPaddleScale = Math.min(GameBalanceConfig.MAX_PADDLE_SCALE, currentPaddleScale + GameBalanceConfig.PADDLE_SCALE_GAIN);
                updatePaddleWidth();
            }
        }
    }

    /**
     * 依照倍率重新設定橫桿寬度。
     */
    private void updatePaddleWidth() {
        float centerX = paddleBounds.x + paddleBounds.width * 0.5f;
        paddleBounds.width = basePaddleWidth * currentPaddleScale;
        paddleBounds.x = centerX - paddleBounds.width * 0.5f;
        clampPaddleWithinWalls();
    }

    /**
     * 依照白球前一幀位置決定最合理的矩形反彈方向。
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
     * 判斷圓形白球是否與矩形物件相交。
     */
    private boolean intersectsCircleRectangle(Vector2 center, float radius, Rectangle rectangle) {
        float closestX = MathUtils.clamp(center.x, rectangle.x, rectangle.x + rectangle.width);
        float closestY = MathUtils.clamp(center.y, rectangle.y, rectangle.y + rectangle.height);
        float dx = center.x - closestX;
        float dy = center.y - closestY;
        return dx * dx + dy * dy <= radius * radius;
    }

    /**
     * 處理白球掉出畫面底部後的重生與失敗判定。
     */
    private void handleBallLoss() {
        if (ballCenter.y + ballRadius >= 0f) {
            return;
        }

        missPending = true;
        respawnsRemaining -= 1;
        ballLaunched = false;
        ballVelocity.setZero();
        fallingItems.clear();
        resetActiveModifiers();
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

    /**
     * 將吃到的攻擊與橫桿加成恢復為初始值。
     */
    private void resetActiveModifiers() {
        currentBallDamage = 1;
        currentPaddleScale = 1f;
        updatePaddleWidth();
    }

    /**
     * 記錄本幀需要播放的碰撞音效事件。
     */
    private void queueBounce() {
        bouncePending = true;
    }

    /**
     * 取出並清除碰撞音效事件。
     */
    public boolean consumeBounceEvent() {
        boolean value = bouncePending;
        bouncePending = false;
        return value;
    }

    /**
     * 取出並清除落球音效事件。
     */
    public boolean consumeMissEvent() {
        boolean value = missPending;
        missPending = false;
        return value;
    }

    /**
     * 取出並清除吃道具音效事件。
     */
    public boolean consumePickupEvent() {
        boolean value = pickupPending;
        pickupPending = false;
        return value;
    }

    /**
     * 取出並清除勝利音效事件。
     */
    public boolean consumeVictoryEvent() {
        boolean value = victoryPending;
        victoryPending = false;
        return value;
    }

    /**
     * 取出並清除失敗音效事件。
     */
    public boolean consumeDefeatEvent() {
        boolean value = defeatPending;
        defeatPending = false;
        return value;
    }

    /**
     * 取得目前所有磚塊。
     */
    public Array<BrickBlock> getBricks() {
        return bricks;
    }

    /**
     * 取得目前仍在掉落中的道具。
     */
    public Array<FallingItem> getFallingItems() {
        return fallingItems;
    }

    /**
     * 取得橫桿範圍。
     */
    public Rectangle getPaddleBounds() {
        return paddleBounds;
    }

    /**
     * 取得白球中心點位置。
     */
    public Vector2 getBallCenter() {
        return ballCenter;
    }

    /**
     * 取得白球半徑。
     */
    public float getBallRadius() {
        return ballRadius;
    }

    /**
     * 取得白球目前速度向量。
     */
    public Vector2 getBallVelocity() {
        return ballVelocity;
    }

    /**
     * 取得目前累積分數。
     */
    public int getScore() {
        return score;
    }

    /**
     * 取得目前剩餘可重生的白球數量。
     */
    public int getCurrentBallCount() {
        return result == GameResult.DEFEAT ? 0 : respawnsRemaining;
    }

    /**
     * 取得白球可重生數量上限。
     */
    public int getMaxBallCount() {
        return maxRespawns;
    }

    /**
     * 取得目前白球攻擊力。
     */
    public int getCurrentBallDamage() {
        return currentBallDamage;
    }

    /**
     * 取得目前橫桿長度倍率。
     */
    public float getCurrentPaddleScale() {
        return currentPaddleScale;
    }

    /**
     * 取得本局已經過的時間。
     */
    public float getElapsedTime() {
        return elapsedTime;
    }

    /**
     * 判斷白球是否已經發射。
     */
    public boolean isBallLaunched() {
        return ballLaunched;
    }

    /**
     * 取得目前遊戲結果狀態。
     */
    public GameResult getResult() {
        return result;
    }

    /**
     * 判斷遊戲是否已經結束。
     */
    public boolean isGameOver() {
        return result != GameResult.IN_PROGRESS;
    }
}
