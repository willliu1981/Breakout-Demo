package idv.kuan.studio.game.breakout.demo.world;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import idv.kuan.studio.game.breakout.demo.config.AppConfig;
import idv.kuan.studio.game.breakout.demo.config.GameBalanceConfig;
import idv.kuan.studio.game.breakout.demo.model.BrickBlock;
import idv.kuan.studio.game.breakout.demo.model.BrickFragment;
import idv.kuan.studio.game.breakout.demo.model.BrickMaterial;
import idv.kuan.studio.game.breakout.demo.model.FallingItem;
import idv.kuan.studio.game.breakout.demo.model.GameLevel;
import idv.kuan.studio.game.breakout.demo.model.GameResult;
import idv.kuan.studio.game.breakout.demo.model.ItemType;

import java.util.Random;

/**
 * 管理 Breakout 的遊戲規則、碰撞判定、道具與狀態流轉。
 */
public final class BreakoutWorld {
    private final BreakoutSceneLayout layout;
    private final GameLevel level;
    private final Array<BrickBlock> bricks;
    private final Array<BrickFragment> brickFragments;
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
    private boolean victoryPending;
    private boolean defeatPending;
    private int pendingBrickHitPoints;
    private int score;
    private int respawnsRemaining;
    private int currentBallDamage;
    private float currentPaddleScale;
    private float currentBallDamageRemaining;
    private float elapsedTime;
    private ItemType pendingPickupType;
    private GameResult result;

    /**
     * 建立遊戲世界，並初始化磚塊、橫桿、白球與計分狀態。
     */
    public BreakoutWorld(BreakoutSceneLayout layout, GameLevel level) {
        this.layout = layout;
        this.level = level;
        random = new Random();
        bricks = createBricks();
        brickFragments = new Array<>();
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
     * 依照關卡型別建立磚塊配置。
     */
    private Array<BrickBlock> createBricks() {
        return switch (level) {
            case LEVEL_ONE -> createLevelOneBricks();
            case LEVEL_TWO -> createLevelTwoBricks();
            case LEVEL_THREE -> createLevelThreeBricks();
            case LEVEL_FOUR -> createLevelFourBricks();
        };
    }

    /**
     * 建立第一關的經典磚牆。
     */
    private Array<BrickBlock> createLevelOneBricks() {
        Array<BrickBlock> created = new Array<>();
        Color[] colorPool = createColorPool();
        for (Rectangle bounds : layout.createBrickBounds()) {
            created.add(createBrick(bounds, colorPool, 0f));
        }
        return created;
    }

    /**
     * 建立第二關的零散斜角磚塊分佈。
     */
    private Array<BrickBlock> createLevelTwoBricks() {
        Array<BrickBlock> created = new Array<>();
        Color[] colorPool = createColorPool();
        Array<Rectangle> baseBounds = layout.createBrickBounds();
        Rectangle sample = baseBounds.first();
        float brickWidth = sample.width;
        float brickHeight = sample.height;
        float minX = layout.getWallThickness() + 120f;
        float maxX = layout.getWorldWidth() - layout.getWallThickness() - brickWidth - 120f;
        float minY = layout.getWorldHeight() * 0.42f;
        float maxY = layout.getWorldHeight() * 0.82f;
        int attempts = 0;

        while (created.size < GameBalanceConfig.LEVEL_TWO_BRICK_COUNT && attempts < 600) {
            attempts++;
            float x = MathUtils.random(minX, maxX);
            float y = MathUtils.random(minY, maxY);
            Rectangle candidate = new Rectangle(x, y, brickWidth, brickHeight);
            if (overlapsExisting(created, candidate)) {
                continue;
            }
            float rotation = MathUtils.random(GameBalanceConfig.LEVEL_TWO_ROTATION_MIN, GameBalanceConfig.LEVEL_TWO_ROTATION_MAX);
            created.add(createBrick(candidate, colorPool, rotation));
        }

        return created;
    }

    /**
     * 建立第三關六排磚牆，越上層硬度越高。
     */
    private Array<BrickBlock> createLevelThreeBricks() {
        Array<BrickBlock> created = new Array<>();
        Color[] colorPool = createColorPool();
        Array<Rectangle> bounds = layout.createBrickBounds(GameBalanceConfig.LEVEL_THREE_ROWS);

        for (int index = 0; index < bounds.size; index++) {
            int row = index / AppConfig.BRICK_COLUMNS;
            int column = index % AppConfig.BRICK_COLUMNS;
            BrickMaterial material = determineLevelThreeMaterial(row, column);
            created.add(createBrick(bounds.get(index), colorPool, 0f, material));
        }
        return created;
    }

    private BrickMaterial determineLevelThreeMaterial(int row, int column) {
        return switch (row) {
            case 0 -> BrickMaterial.FORTIFIED;
            case 1 -> BrickMaterial.REINFORCED;
            case 2 -> column % 2 == 0 ? BrickMaterial.REINFORCED : BrickMaterial.HARD;
            case 3 -> BrickMaterial.HARD;
            case 4 -> column % 2 == 0 ? BrickMaterial.HARD : BrickMaterial.NORMAL;
            default -> BrickMaterial.NORMAL;
        };
    }

    private Array<BrickBlock> createLevelFourBricks() {
        Array<BrickBlock> created = new Array<>();
        Color[] colorPool = createColorPool();
        Array<Rectangle> bounds = layout.createBrickBounds(GameBalanceConfig.LEVEL_FOUR_ROWS);

        for (int index = 0; index < bounds.size; index++) {
            int row = index / AppConfig.BRICK_COLUMNS;
            int column = index % AppConfig.BRICK_COLUMNS;
            if (shouldSkipLevelFourBrick(row, column)) {
                continue;
            }
            float rotation = ((row + column) % 2 == 0 ? -1f : 1f) * (8f + row * 2f);
            BrickMaterial material = determineLevelFourMaterial(row, column);
            created.add(createBrick(bounds.get(index), colorPool, rotation, material));
        }
        return created;
    }

    private boolean shouldSkipLevelFourBrick(int row, int column) {
        if ((row % 2 == 0 && (column == 0 || column == AppConfig.BRICK_COLUMNS - 1))
                || (row % 2 == 1 && (column == 4 || column == 5))) {
            return true;
        }
        return (row == 0 && column == 4)
                || (row == 2 && column == 4)
                || (row == GameBalanceConfig.LEVEL_FOUR_ROWS - 1 && column == 5);
    }

    private BrickMaterial determineLevelFourMaterial(int row, int column) {
        if (row <= 1 && column >= 2 && column <= 7) {
            return BrickMaterial.FORTIFIED;
        }
        if (row <= 3 && (column == 2 || column == 7)) {
            return BrickMaterial.REINFORCED;
        }
        if ((row + column) % 3 == 0) {
            return BrickMaterial.HARD;
        }
        return BrickMaterial.NORMAL;
    }

    /**
     * 判斷新磚塊是否與既有磚塊過於接近。
     */
    private boolean overlapsExisting(Array<BrickBlock> created, Rectangle candidate) {
        Rectangle expanded = new Rectangle(
                candidate.x - 28f,
                candidate.y - 28f,
                candidate.width + 56f,
                candidate.height + 56f
        );
        for (BrickBlock brick : created) {
            if (expanded.overlaps(brick.getBounds())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 建立單一磚塊資料。
     */
    private BrickBlock createBrick(Rectangle bounds, Color[] colorPool, float rotationDegrees) {
        Color primaryColor = colorPool[MathUtils.random(colorPool.length - 1)];
        boolean hardMaterial = random.nextFloat() < GameBalanceConfig.HARD_BRICK_CHANCE;
        BrickMaterial material = hardMaterial ? BrickMaterial.HARD : BrickMaterial.NORMAL;
        Color secondaryColor = new Color(primaryColor).lerp(Color.WHITE, 0.35f);
        return new BrickBlock(bounds, primaryColor, secondaryColor, material, rotationDegrees, material.getHitPoints());
    }

    private BrickBlock createBrick(Rectangle bounds, Color[] colorPool, float rotationDegrees, BrickMaterial material) {
        Color primaryColor = colorPool[MathUtils.random(colorPool.length - 1)];
        Color secondaryColor = new Color(primaryColor).lerp(Color.WHITE, 0.35f);
        return new BrickBlock(bounds, primaryColor, secondaryColor, material, rotationDegrees, material.getHitPoints());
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
        updateTemporaryModifiers(delta);
        updateBrickFragments(delta);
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
        paddleBounds.x = MathUtils.clamp(paddleBounds.x, layout.getWallThickness(), layout.getWorldWidth() - layout.getWallThickness() - paddleBounds.width);
    }

    /**
     * 以向上法線左右各四十五度內的隨機角度發射白球。
     */
    private void launchBall() {
        float directionSign = random.nextBoolean() ? 1f : -1f;
        float angleOffset = random.nextFloat() * GameBalanceConfig.LAUNCH_ANGLE_LIMIT;
        float radians = angleOffset * MathUtils.degreesToRadians;
        ballVelocity.set(directionSign * MathUtils.sin(radians) * GameBalanceConfig.BALL_SPEED, MathUtils.cos(radians) * GameBalanceConfig.BALL_SPEED);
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
        ballVelocity.set(MathUtils.sin(radians) * GameBalanceConfig.BALL_SPEED, MathUtils.cos(radians) * GameBalanceConfig.BALL_SPEED);
        queueBounce();
    }

    /**
     * 處理白球撞擊磚塊、扣血、得分、掉落道具與勝利判定。
     */
    private void handleBrickCollision(Vector2 previousCenter) {
        for (int index = 0; index < bricks.size; index++) {
            BrickBlock brick = bricks.get(index);
            if (!isBallIntersectingBrick(brick)) {
                continue;
            }
            boolean penetrates = currentBallDamage > brick.getHitPoints();
            if (!penetrates && !collideWithBrick(brick, previousCenter)) {
                continue;
            }
            queueBrickHit(brick.getMaxHitPoints());
            boolean destroyed = brick.applyHit(currentBallDamage);
            score += 1;
            if (destroyed) {
                spawnBrickFragments(brick);
                trySpawnItem(brick);
                bricks.removeIndex(index);
                if (bricks.isEmpty()) {
                    result = GameResult.VICTORY;
                    ballLaunched = false;
                    ballVelocity.setZero();
                    victoryPending = true;
                }
            }
            if (!penetrates) {
                break;
            }
        }
    }

    /**
     * 判斷白球是否已經與磚塊相交。
     */
    private boolean isBallIntersectingBrick(BrickBlock brick) {
        Vector2 brickCenter = getBrickCenter(brick);
        float halfWidth = brick.getBounds().width * 0.5f;
        float halfHeight = brick.getBounds().height * 0.5f;
        Vector2 localCurrent = rotateAroundOrigin(new Vector2(ballCenter).sub(brickCenter), -brick.getRotationDegrees());
        return intersectsLocalRectangle(localCurrent, halfWidth, halfHeight);
    }

    /**
     * 以磚塊表面法線計算碰撞後反彈。
     */
    private boolean collideWithBrick(BrickBlock brick, Vector2 previousCenter) {
        Vector2 brickCenter = getBrickCenter(brick);
        float rotation = brick.getRotationDegrees();
        float halfWidth = brick.getBounds().width * 0.5f;
        float halfHeight = brick.getBounds().height * 0.5f;
        Vector2 localCurrent = rotateAroundOrigin(new Vector2(ballCenter).sub(brickCenter), -rotation);
        if (!intersectsLocalRectangle(localCurrent, halfWidth, halfHeight)) {
            return false;
        }
        Vector2 localPrevious = rotateAroundOrigin(new Vector2(previousCenter).sub(brickCenter), -rotation);
        Vector2 localVelocity = rotateAroundOrigin(new Vector2(ballVelocity), -rotation);
        Vector2 localNormal = determineLocalNormal(localCurrent, localPrevious, halfWidth, halfHeight);
        if (Math.abs(localNormal.x) > 0f) {
            localCurrent.x = Math.signum(localNormal.x) * (halfWidth + ballRadius);
            localVelocity.x = -localVelocity.x;
        }
        if (Math.abs(localNormal.y) > 0f) {
            localCurrent.y = Math.signum(localNormal.y) * (halfHeight + ballRadius);
            localVelocity.y = -localVelocity.y;
        }
        ballCenter.set(rotateAroundOrigin(localCurrent, rotation).add(brickCenter));
        ballVelocity.set(rotateAroundOrigin(localVelocity, rotation));
        return true;
    }

    /**
     * 取得磚塊中心點。
     */
    private Vector2 getBrickCenter(BrickBlock brick) {
        Rectangle bounds = brick.getBounds();
        return new Vector2(bounds.x + bounds.width * 0.5f, bounds.y + bounds.height * 0.5f);
    }

    /**
     * 在局部座標下判斷白球是否碰到矩形。
     */
    private boolean intersectsLocalRectangle(Vector2 localCenter, float halfWidth, float halfHeight) {
        float closestX = MathUtils.clamp(localCenter.x, -halfWidth, halfWidth);
        float closestY = MathUtils.clamp(localCenter.y, -halfHeight, halfHeight);
        float dx = localCenter.x - closestX;
        float dy = localCenter.y - closestY;
        return dx * dx + dy * dy <= ballRadius * ballRadius;
    }

    /**
     * 依照上一幀位置判斷碰撞法線。
     */
    private Vector2 determineLocalNormal(Vector2 current, Vector2 previous, float halfWidth, float halfHeight) {
        if (previous.x + ballRadius <= -halfWidth) {
            return new Vector2(-1f, 0f);
        }
        if (previous.x - ballRadius >= halfWidth) {
            return new Vector2(1f, 0f);
        }
        if (previous.y + ballRadius <= -halfHeight) {
            return new Vector2(0f, -1f);
        }
        if (previous.y - ballRadius >= halfHeight) {
            return new Vector2(0f, 1f);
        }
        float overlapLeft = Math.abs((current.x + ballRadius) - (-halfWidth));
        float overlapRight = Math.abs(halfWidth - (current.x - ballRadius));
        float overlapBottom = Math.abs((current.y + ballRadius) - (-halfHeight));
        float overlapTop = Math.abs(halfHeight - (current.y - ballRadius));
        float minOverlap = Math.min(Math.min(overlapLeft, overlapRight), Math.min(overlapBottom, overlapTop));
        if (minOverlap == overlapLeft) {
            return new Vector2(-1f, 0f);
        }
        if (minOverlap == overlapRight) {
            return new Vector2(1f, 0f);
        }
        if (minOverlap == overlapBottom) {
            return new Vector2(0f, -1f);
        }
        return new Vector2(0f, 1f);
    }

    /**
     * 旋轉向量到指定角度。
     */
    private Vector2 rotateAroundOrigin(Vector2 vector, float degrees) {
        float radians = degrees * MathUtils.degreesToRadians;
        float cos = MathUtils.cos(radians);
        float sin = MathUtils.sin(radians);
        return new Vector2(vector.x * cos - vector.y * sin, vector.x * sin + vector.y * cos);
    }

    /**
     * 依據機率建立掉落道具。
     */
    private void trySpawnItem(BrickBlock brick) {
        if (random.nextFloat() > GameBalanceConfig.ITEM_DROP_CHANCE) {
            return;
        }
        ItemType[] itemTypes = getAvailableItemTypes();
        ItemType type = itemTypes[random.nextInt(itemTypes.length)];
        float size = GameBalanceConfig.ITEM_SIZE;
        Rectangle bounds = brick.getBounds();
        float x = bounds.x + (bounds.width - size) * 0.5f;
        float y = bounds.y + (bounds.height - size) * 0.5f;
        fallingItems.add(new FallingItem(type, new Rectangle(x, y, size, size), new Vector2(0f, -GameBalanceConfig.ITEM_FALL_SPEED)));
    }

    private ItemType[] getAvailableItemTypes() {
        if (level == GameLevel.LEVEL_FOUR) {
            return ItemType.values();
        }
        return new ItemType[] { ItemType.EXTRA_RESPAWN, ItemType.BALL_DAMAGE, ItemType.PADDLE_SCALE };
    }

    /**
     * 建立磚塊被打碎後的散落碎片。
     */
    private void spawnBrickFragments(BrickBlock brick) {
        Rectangle bounds = brick.getBounds();
        float fragmentWidth = bounds.width / 3f;
        float fragmentHeight = bounds.height / 2f;
        for (int row = 0; row < 2; row++) {
            for (int column = 0; column < 3; column++) {
                float localX = fragmentWidth * (column + 0.5f);
                float localY = fragmentHeight * (row + 0.5f);
                Vector2 center = localToWorld(bounds, brick.getRotationDegrees(), localX, localY);
                Vector2 outward = new Vector2(localX - bounds.width * 0.5f, localY - bounds.height * 0.5f);
                if (outward.isZero(0.001f)) {
                    outward.set(0f, 1f);
                } else {
                    outward.nor();
                }
                outward.rotateDeg(brick.getRotationDegrees());
                outward.scl(MathUtils.random(240f, 460f));
                outward.add(MathUtils.random(-70f, 70f), MathUtils.random(120f, 320f));
                Color fragmentColor = (row + column) % 2 == 0 ? brick.getPrimaryColor() : brick.getSecondaryColor();
                brickFragments.add(new BrickFragment(
                        center,
                        outward,
                        new Color(fragmentColor),
                        fragmentWidth * MathUtils.random(0.72f, 0.92f),
                        fragmentHeight * MathUtils.random(0.72f, 0.92f),
                        brick.getRotationDegrees() + MathUtils.random(-12f, 12f),
                        MathUtils.random(-260f, 260f),
                        MathUtils.random(0.55f, 0.95f)
                ));
            }
        }
    }

    /**
     * 將局部座標轉成旋轉後的世界座標。
     */
    private Vector2 localToWorld(Rectangle bounds, float rotationDegrees, float localX, float localY) {
        float centeredX = localX - bounds.width * 0.5f;
        float centeredY = localY - bounds.height * 0.5f;
        Vector2 rotated = rotateAroundOrigin(new Vector2(centeredX, centeredY), rotationDegrees);
        return new Vector2(bounds.x + bounds.width * 0.5f + rotated.x, bounds.y + bounds.height * 0.5f + rotated.y);
    }

    /**
     * 更新所有磚塊碎片的物理與生命週期。
     */
    private void updateBrickFragments(float delta) {
        for (int index = brickFragments.size - 1; index >= 0; index--) {
            BrickFragment fragment = brickFragments.get(index);
            fragment.update(delta);
            if (!fragment.isAlive()) {
                brickFragments.removeIndex(index);
            }
        }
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
                pendingPickupType = item.getType();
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
            case BALL_DAMAGE -> {
                currentBallDamage = Math.min(GameBalanceConfig.MAX_BALL_DAMAGE, currentBallDamage + GameBalanceConfig.BALL_DAMAGE_GAIN);
                currentBallDamageRemaining = GameBalanceConfig.BALL_DAMAGE_DURATION;
            }
            case PADDLE_SCALE -> {
                currentPaddleScale = Math.min(GameBalanceConfig.MAX_PADDLE_SCALE, currentPaddleScale + GameBalanceConfig.PADDLE_SCALE_GAIN);
                updatePaddleWidth();
            }
            case PADDLE_SHRINK -> {
                currentPaddleScale = Math.max(1f, currentPaddleScale - GameBalanceConfig.PADDLE_SCALE_GAIN);
                updatePaddleWidth();
            }
        }
    }

    private void updateTemporaryModifiers(float delta) {
        if (currentBallDamageRemaining <= 0f) {
            return;
        }
        currentBallDamageRemaining = Math.max(0f, currentBallDamageRemaining - delta);
        if (currentBallDamageRemaining == 0f) {
            currentBallDamage = 1;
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
        currentBallDamageRemaining = 0f;
        currentPaddleScale = 1f;
        updatePaddleWidth();
    }

    /**
     * 記錄本幀需要播放的碰撞音效事件。
     */
    private void queueBounce() {
        bouncePending = true;
    }

    private void queueBrickHit(int hitPoints) {
        pendingBrickHitPoints = Math.max(pendingBrickHitPoints, hitPoints);
    }

    /**
     * 取出並清除碰撞音效事件。
     */
    public boolean consumeBounceEvent() { boolean value = bouncePending; bouncePending = false; return value; }

    public int consumeBrickHitPoints() {
        int value = pendingBrickHitPoints;
        pendingBrickHitPoints = 0;
        return value;
    }

    /**
     * 取出並清除落球音效事件。
     */
    public boolean consumeMissEvent() { boolean value = missPending; missPending = false; return value; }

    /**
     * 取出並清除吃道具音效事件。
     */
    public ItemType consumePickupType() { ItemType value = pendingPickupType; pendingPickupType = null; return value; }

    /**
     * 取出並清除勝利音效事件。
     */
    public boolean consumeVictoryEvent() { boolean value = victoryPending; victoryPending = false; return value; }

    /**
     * 取出並清除失敗音效事件。
     */
    public boolean consumeDefeatEvent() { boolean value = defeatPending; defeatPending = false; return value; }

    /**
     * 取得目前關卡。
     */
    public GameLevel getLevel() { return level; }

    /**
     * 取得目前所有磚塊。
     */
    public Array<BrickBlock> getBricks() { return bricks; }

    /**
     * 取得目前飛散中的磚塊碎片。
     */
    public Array<BrickFragment> getBrickFragments() { return brickFragments; }

    /**
     * 取得目前仍在掉落中的道具。
     */
    public Array<FallingItem> getFallingItems() { return fallingItems; }

    /**
     * 取得橫桿範圍。
     */
    public Rectangle getPaddleBounds() { return paddleBounds; }

    /**
     * 取得白球中心點位置。
     */
    public Vector2 getBallCenter() { return ballCenter; }

    /**
     * 取得白球半徑。
     */
    public float getBallRadius() { return ballRadius; }

    /**
     * 取得白球目前速度向量。
     */
    public Vector2 getBallVelocity() { return ballVelocity; }

    /**
     * 取得目前累積分數。
     */
    public int getScore() { return score; }

    /**
     * 取得目前剩餘可重生的白球數量。
     */
    public int getCurrentBallCount() { return result == GameResult.DEFEAT ? 0 : respawnsRemaining; }

    /**
     * 取得白球可重生數量上限。
     */
    public int getMaxBallCount() { return maxRespawns; }

    /**
     * 取得目前白球攻擊力。
     */
    public int getCurrentBallDamage() { return currentBallDamage; }

    public float getCurrentBallDamageRemaining() { return currentBallDamageRemaining; }

    /**
     * 取得目前橫桿長度倍率。
     */
    public float getCurrentPaddleScale() { return currentPaddleScale; }

    /**
     * 取得本局已經過的時間。
     */
    public float getElapsedTime() { return elapsedTime; }

    /**
     * 判斷白球是否已經發射。
     */
    public boolean isBallLaunched() { return ballLaunched; }

    /**
     * 取得目前遊戲結果狀態。
     */
    public GameResult getResult() { return result; }

    /**
     * 判斷遊戲是否已經結束。
     */
    public boolean isGameOver() { return result != GameResult.IN_PROGRESS; }
}
