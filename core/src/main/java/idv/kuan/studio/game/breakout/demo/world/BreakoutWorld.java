package idv.kuan.studio.game.breakout.demo.world;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import idv.kuan.studio.game.breakout.demo.config.AppConfig;
import idv.kuan.studio.game.breakout.demo.config.GameBalanceConfig;
import idv.kuan.studio.game.breakout.demo.model.BallState;
import idv.kuan.studio.game.breakout.demo.model.BrickBlock;
import idv.kuan.studio.game.breakout.demo.model.BrickFragment;
import idv.kuan.studio.game.breakout.demo.model.BrickMaterial;
import idv.kuan.studio.game.breakout.demo.model.FallingItem;
import idv.kuan.studio.game.breakout.demo.model.GameLevel;
import idv.kuan.studio.game.breakout.demo.model.GameResult;
import idv.kuan.studio.game.breakout.demo.model.ItemType;

import java.util.Random;

/**
 * 管理 Breakout 的核心世界狀態。
 */
public final class BreakoutWorld {
    private static final Color NORMAL_BALL_COLOR = Color.valueOf("fff0b3");
    private static final Color SPEED_BALL_COLOR = Color.valueOf("8ddcff");
    private static final Color BLAST_BALL_COLOR = Color.valueOf("ffbd45");

    private final BreakoutSceneLayout layout;
    private final GameLevel level;
    private final Array<BrickBlock> bricks;
    private final Array<BrickFragment> brickFragments;
    private final Array<FallingItem> fallingItems;
    private final Array<BallState> balls;
    private final Rectangle paddleBounds;
    private final Rectangle brickMotionBounds;
    private final float baseBallRadius;
    private final float basePaddleWidth;
    private final int maxRespawns;
    private final Random random;
    private boolean ballLaunched;
    private boolean bouncePending;
    private boolean missPending;
    private boolean victoryPending;
    private boolean defeatPending;
    private int pendingBrickHitPoints;
    private ItemType pendingImpactSoundType;
    private int score;
    private int respawnsRemaining;
    private float basePaddleX;
    private float currentPaddleScale;
    private float currentFullPaddleRemaining;
    private float currentBallDamageRemaining;
    private float elapsedTime;
    private boolean fullPaddleCollected;
    private ItemType pendingPickupType;
    private GameResult result;

    public BreakoutWorld(BreakoutSceneLayout layout, GameLevel level) {
        this.layout = layout;
        this.level = level;
        random = new Random();
        bricks = createBricks();
        brickFragments = new Array<>();
        fallingItems = new Array<>();
        balls = new Array<>();
        paddleBounds = layout.createInitialPaddle();
        basePaddleX = paddleBounds.x;
        brickMotionBounds = layout.createBrickMotionBounds();
        baseBallRadius = layout.getBallDiameter() * 0.5f;
        basePaddleWidth = layout.getBasePaddleWidth();
        maxRespawns = GameBalanceConfig.BASE_RESPAWNS;
        respawnsRemaining = maxRespawns;
        currentPaddleScale = 1f;
        result = GameResult.IN_PROGRESS;
        resetToSingleAttachedBall();
    }

    private Array<BrickBlock> createBricks() {
        return switch (level) {
            case LEVEL_ONE -> createLevelOneBricks();
            case LEVEL_TWO -> createLevelTwoBricks();
            case LEVEL_THREE -> createLevelThreeBricks();
            case LEVEL_FOUR -> createLevelFourBricks();
            case LEVEL_FIVE -> createLevelFiveBricks();
            case LEVEL_SIX -> createLevelSixBricks();
            case LEVEL_SEVEN -> createLevelSevenBricks();
        };
    }

    private Array<BrickBlock> createLevelOneBricks() {
        Array<BrickBlock> created = new Array<>();
        Color[] colorPool = createColorPool();
        for (Rectangle bounds : layout.createBrickBounds()) {
            created.add(createBrick(bounds, colorPool, 0f));
        }
        return created;
    }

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

    private Array<BrickBlock> createLevelThreeBricks() {
        return createGridBricks(GameBalanceConfig.LEVEL_THREE_ROWS);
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

    private Array<BrickBlock> createLevelFiveBricks() {
        return createGridBricks(GameBalanceConfig.LEVEL_FIVE_ROWS);
    }

    private Array<BrickBlock> createLevelSixBricks() {
        Array<BrickBlock> created = new Array<>();
        Color[] colorPool = createColorPool();
        Array<Rectangle> candidateBounds = layout.createBrickBounds(4);
        Array<Rectangle> selectedBounds = new Array<>();
        for (Rectangle bounds : candidateBounds) {
            selectedBounds.add(new Rectangle(bounds));
        }
        selectedBounds.shuffle();

        int total = Math.min(GameBalanceConfig.LEVEL_SIX_BRICK_COUNT, selectedBounds.size);
        Array<BrickBlock> fortifiedPool = new Array<>();
        int rotatingCount = Math.max(1, Math.round(total * GameBalanceConfig.LEVEL_SIX_AUTO_ROTATE_CHANCE));
        int rotatingAssigned = 0;

        for (int index = 0; index < total; index++) {
            Rectangle bounds = selectedBounds.get(index);
            BrickMaterial material = determineLevelSixMaterial(index);
            float rotation = MathUtils.random(-14f, 14f);
            BrickBlock brick = createBrick(bounds, colorPool, rotation, material);
            if (rotatingAssigned < rotatingCount) {
                brick.setAutoRotating(true);
                float angularSpeed = MathUtils.random(GameBalanceConfig.BRICK_ROTATION_SPEED_MIN, GameBalanceConfig.BRICK_ROTATION_SPEED_MAX);
                brick.setAngularVelocityDegrees((rotatingAssigned % 2 == 0 ? 1f : -1f) * angularSpeed);
                rotatingAssigned++;
            }
            if (brick.getMaxHitPoints() >= 3) {
                fortifiedPool.add(brick);
            }
            created.add(brick);
        }

        fortifiedPool.shuffle();
        int movableCount = Math.round(fortifiedPool.size * GameBalanceConfig.LEVEL_SIX_MOVABLE_HARD_CHANCE);
        for (int index = 0; index < movableCount; index++) {
            fortifiedPool.get(index).setMovable(true);
        }
        return created;
    }

    private Array<BrickBlock> createLevelSevenBricks() {
        Array<BrickBlock> created = new Array<>();
        Color[] colorPool = createColorPool();
        Array<Rectangle> bounds = layout.createBrickBounds(GameBalanceConfig.LEVEL_SEVEN_ROWS);

        for (int index = 0; index < bounds.size; index++) {
            int row = index / AppConfig.BRICK_COLUMNS;
            int column = index % AppConfig.BRICK_COLUMNS;
            Rectangle brickBounds = bounds.get(index);
            if (row <= 2 || row >= 6) {
                BrickMaterial material = determineLevelSevenOuterMaterial(row, column);
                created.add(createBrick(brickBounds, colorPool, 0f, material));
                continue;
            }
            if (!isLevelSevenSteelColumn(column)) {
                continue;
            }
            BrickMaterial material = row == 4 ? BrickMaterial.FORTIFIED : BrickMaterial.REINFORCED;
            float rotation = ((row + column) % 2 == 0 ? 1f : -1f) * MathUtils.random(8f, 18f);
            BrickBlock brick = createBrick(brickBounds, colorPool, rotation, material);
            brick.setAutoRotating(true);
            brick.setMovable(true);
            brick.setAngularVelocityDegrees(((row + column) % 2 == 0 ? 1f : -1f)
                    * MathUtils.random(GameBalanceConfig.BRICK_ROTATION_SPEED_MIN, GameBalanceConfig.BRICK_ROTATION_SPEED_MAX));
            created.add(brick);
        }
        return created;
    }

    private Array<BrickBlock> createGridBricks(int rows) {
        Array<BrickBlock> created = new Array<>();
        Color[] colorPool = createColorPool();
        Array<Rectangle> bounds = layout.createBrickBounds(rows);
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

    private BrickMaterial determineLevelSixMaterial(int index) {
        return switch (index % 8) {
            case 0, 4 -> BrickMaterial.FORTIFIED;
            case 1, 5 -> BrickMaterial.REINFORCED;
            case 2, 6 -> BrickMaterial.HARD;
            default -> BrickMaterial.NORMAL;
        };
    }

    private BrickMaterial determineLevelSevenOuterMaterial(int row, int column) {
        if (row == 0 || row == 8) {
            return column % 2 == 0 ? BrickMaterial.REINFORCED : BrickMaterial.HARD;
        }
        if (row == 1 || row == 7) {
            return (column == 2 || column == 7) ? BrickMaterial.FORTIFIED : BrickMaterial.HARD;
        }
        return column % 3 == 0 ? BrickMaterial.REINFORCED : BrickMaterial.NORMAL;
    }

    private boolean isLevelSevenSteelColumn(int column) {
        return column == 1 || column == 3 || column == 6 || column == 8;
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

    private boolean overlapsExisting(Array<BrickBlock> created, Rectangle candidate) {
        Rectangle expanded = new Rectangle(candidate.x - 28f, candidate.y - 28f, candidate.width + 56f, candidate.height + 56f);
        for (BrickBlock brick : created) {
            if (expanded.overlaps(brick.getBounds())) {
                return true;
            }
        }
        return false;
    }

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

    public void update(float delta, float paddleDirection, Float paddleTargetX, boolean launchRequested) {
        updatePaddle(delta, paddleDirection, paddleTargetX);
        updateTemporaryModifiers(delta);
        updateBricks(delta);
        updateBrickFragments(delta);
        if (result != GameResult.IN_PROGRESS) {
            return;
        }

        elapsedTime += delta;
        if (!ballLaunched) {
            syncAttachedBallToPaddle();
            if (launchRequested) {
                launchBall();
            }
        } else {
            updateBalls(delta);
        }
        updateFallingItems(delta);
    }

    private void updateBricks(float delta) {
        for (BrickBlock brick : bricks) {
            if (brick.isAutoRotating()) {
                brick.setRotationDegrees((brick.getRotationDegrees() + brick.getAngularVelocityDegrees() * delta) % 360f);
            }
            if (!brick.isMovable()) {
                continue;
            }
            Rectangle bounds = brick.getBounds();
            bounds.x += brick.getVelocity().x * delta;
            bounds.y += brick.getVelocity().y * delta;
            float friction = MathUtils.clamp(1f - GameBalanceConfig.BRICK_LINEAR_FRICTION * delta, 0f, 1f);
            brick.getVelocity().scl(friction);
            if (brick.getVelocity().len2() < GameBalanceConfig.BRICK_MIN_SPEED * GameBalanceConfig.BRICK_MIN_SPEED) {
                brick.getVelocity().setZero();
            }
            clampBrickToMotionBounds(brick);
        }
        resolveBrickCollisions();
    }

    private void clampBrickToMotionBounds(BrickBlock brick) {
        Rectangle bounds = brick.getBounds();
        Vector2 velocity = brick.getVelocity();
        float minX = brickMotionBounds.x;
        float maxX = brickMotionBounds.x + brickMotionBounds.width - bounds.width;
        float minY = brickMotionBounds.y;
        float maxY = brickMotionBounds.y + brickMotionBounds.height - bounds.height;

        if (bounds.x < minX) {
            bounds.x = minX;
            velocity.x = Math.abs(velocity.x) * GameBalanceConfig.BRICK_BOUNCE_FACTOR;
        } else if (bounds.x > maxX) {
            bounds.x = maxX;
            velocity.x = -Math.abs(velocity.x) * GameBalanceConfig.BRICK_BOUNCE_FACTOR;
        }
        if (bounds.y < minY) {
            bounds.y = minY;
            velocity.y = Math.abs(velocity.y) * GameBalanceConfig.BRICK_BOUNCE_FACTOR;
        } else if (bounds.y > maxY) {
            bounds.y = maxY;
            velocity.y = -Math.abs(velocity.y) * GameBalanceConfig.BRICK_BOUNCE_FACTOR;
        }
    }

    private void resolveBrickCollisions() {
        for (int firstIndex = 0; firstIndex < bricks.size; firstIndex++) {
            BrickBlock first = bricks.get(firstIndex);
            for (int secondIndex = firstIndex + 1; secondIndex < bricks.size; secondIndex++) {
                BrickBlock second = bricks.get(secondIndex);
                if (!first.getBounds().overlaps(second.getBounds()) || (!first.isMovable() && !second.isMovable())) {
                    continue;
                }
                resolveBrickPairCollision(first, second);
            }
        }
    }

    private void resolveBrickPairCollision(BrickBlock first, BrickBlock second) {
        Rectangle firstBounds = first.getBounds();
        Rectangle secondBounds = second.getBounds();
        float overlapX = Math.min(firstBounds.x + firstBounds.width, secondBounds.x + secondBounds.width) - Math.max(firstBounds.x, secondBounds.x);
        float overlapY = Math.min(firstBounds.y + firstBounds.height, secondBounds.y + secondBounds.height) - Math.max(firstBounds.y, secondBounds.y);
        if (overlapX <= 0f || overlapY <= 0f) {
            return;
        }

        boolean horizontal = overlapX < overlapY;
        float centerDelta = horizontal
                ? (firstBounds.x + firstBounds.width * 0.5f) - (secondBounds.x + secondBounds.width * 0.5f)
                : (firstBounds.y + firstBounds.height * 0.5f) - (secondBounds.y + secondBounds.height * 0.5f);
        float direction = centerDelta >= 0f ? 1f : -1f;
        float separation = (horizontal ? overlapX : overlapY) * 0.5f + 0.01f;

        if (first.isMovable() && second.isMovable()) {
            if (horizontal) {
                firstBounds.x += separation * direction;
                secondBounds.x -= separation * direction;
                float firstVelocity = first.getVelocity().x;
                first.getVelocity().x = second.getVelocity().x * GameBalanceConfig.BRICK_BOUNCE_FACTOR;
                second.getVelocity().x = firstVelocity * GameBalanceConfig.BRICK_BOUNCE_FACTOR;
            } else {
                firstBounds.y += separation * direction;
                secondBounds.y -= separation * direction;
                float firstVelocity = first.getVelocity().y;
                first.getVelocity().y = second.getVelocity().y * GameBalanceConfig.BRICK_BOUNCE_FACTOR;
                second.getVelocity().y = firstVelocity * GameBalanceConfig.BRICK_BOUNCE_FACTOR;
            }
        } else {
            BrickBlock movable = first.isMovable() ? first : second;
            Rectangle movableBounds = movable.getBounds();
            Vector2 movableVelocity = movable.getVelocity();
            float signedSeparation = (horizontal ? overlapX : overlapY) + 0.01f;
            if (horizontal) {
                movableBounds.x += (movable == first ? direction : -direction) * signedSeparation;
                movableVelocity.x = -movableVelocity.x * GameBalanceConfig.BRICK_BOUNCE_FACTOR;
            } else {
                movableBounds.y += (movable == first ? direction : -direction) * signedSeparation;
                movableVelocity.y = -movableVelocity.y * GameBalanceConfig.BRICK_BOUNCE_FACTOR;
            }
        }

        clampBrickToMotionBounds(first);
        clampBrickToMotionBounds(second);
    }

    private void updatePaddle(float delta, float paddleDirection, Float paddleTargetX) {
        basePaddleX += paddleDirection * GameBalanceConfig.PADDLE_SPEED * delta;
        if (paddleTargetX != null) {
            basePaddleX = paddleTargetX - getBasePaddleWidthValue() * 0.5f;
        }
        clampBasePaddleWithinWalls();
        syncPaddleBoundsToCurrentMode();
    }

    private void clampPaddleWithinWalls() {
        paddleBounds.x = MathUtils.clamp(paddleBounds.x, layout.getWallThickness(),
                layout.getWorldWidth() - layout.getWallThickness() - paddleBounds.width);
    }

    private void clampBasePaddleWithinWalls() {
        basePaddleX = MathUtils.clamp(basePaddleX, layout.getWallThickness(),
                layout.getWorldWidth() - layout.getWallThickness() - getBasePaddleWidthValue());
    }

    private void syncAttachedBallToPaddle() {
        if (balls.isEmpty()) {
            resetToSingleAttachedBall();
            return;
        }
        BallState ball = balls.first();
        ball.getCenter().set(layout.createBallAbovePaddle(paddleBounds));
        ball.getVelocity().setZero();
    }

    private void launchBall() {
        if (balls.isEmpty()) {
            return;
        }
        BallState ball = balls.first();
        float directionSign = random.nextBoolean() ? 1f : -1f;
        float angleOffset = random.nextFloat() * GameBalanceConfig.LAUNCH_ANGLE_LIMIT;
        float radians = angleOffset * MathUtils.degreesToRadians;
        float launchSpeed = GameBalanceConfig.BALL_SPEED * ball.getSpeedMultiplier();
        ball.getVelocity().set(directionSign * MathUtils.sin(radians) * launchSpeed, MathUtils.cos(radians) * launchSpeed);
        ballLaunched = true;
    }

    private void updateBalls(float delta) {
        for (int index = balls.size - 1; index >= 0; index--) {
            BallState ball = balls.get(index);
            Vector2 previousCenter = new Vector2(ball.getCenter());
            ball.getCenter().mulAdd(ball.getVelocity(), delta);
            handleWallCollisions(ball);
            handlePaddleCollision(ball);
            handleBrickCollision(ball, previousCenter);
            if (ball.getCenter().y + getBallRadius(ball) < 0f) {
                balls.removeIndex(index);
            }
        }
        if (balls.isEmpty()) {
            handleBallLoss();
        }
    }

    private void handleWallCollisions(BallState ball) {
        float radius = getBallRadius(ball);
        if (ball.getCenter().x - radius <= layout.getWallThickness()) {
            ball.getCenter().x = layout.getWallThickness() + radius;
            ball.getVelocity().x = Math.abs(ball.getVelocity().x);
            queueBounce();
        }
        if (ball.getCenter().x + radius >= layout.getWorldWidth() - layout.getWallThickness()) {
            ball.getCenter().x = layout.getWorldWidth() - layout.getWallThickness() - radius;
            ball.getVelocity().x = -Math.abs(ball.getVelocity().x);
            queueBounce();
        }
        if (ball.getCenter().y + radius >= layout.getWorldHeight() - layout.getWallThickness()) {
            ball.getCenter().y = layout.getWorldHeight() - layout.getWallThickness() - radius;
            ball.getVelocity().y = -Math.abs(ball.getVelocity().y);
            queueBounce();
        }
    }

    private void handlePaddleCollision(BallState ball) {
        float radius = getBallRadius(ball);
        if (ball.getVelocity().y >= 0f || !intersectsCircleRectangle(ball.getCenter(), radius, paddleBounds)) {
            return;
        }
        ball.getCenter().y = paddleBounds.y + paddleBounds.height + radius + 2f;
        float relativeHit = (ball.getCenter().x - paddleBounds.x) / paddleBounds.width;
        float normalized = MathUtils.clamp(relativeHit * 2f - 1f, -1f, 1f);
        float angle = normalized * GameBalanceConfig.LAUNCH_ANGLE_LIMIT;
        float radians = angle * MathUtils.degreesToRadians;
        float speed = GameBalanceConfig.BALL_SPEED * ball.getSpeedMultiplier();
        ball.getVelocity().set(MathUtils.sin(radians) * speed, MathUtils.cos(radians) * speed);
        queueBounce();
    }

    private void handleBrickCollision(BallState ball, Vector2 previousCenter) {
        for (int index = 0; index < bricks.size; index++) {
            BrickBlock brick = bricks.get(index);
            if (!isBallIntersectingBrick(ball, brick)) {
                continue;
            }
            boolean penetrates = ball.getDamage() > brick.getHitPoints();
            if (!penetrates && !collideWithBrick(ball, brick, previousCenter)) {
                continue;
            }
            if (ball.isExplosive()) {
                pendingImpactSoundType = ItemType.BALL_BLAST;
            } else {
                queueBrickHit(brick.getMaxHitPoints());
            }
            boolean destroyed = brick.applyHit(ball.getDamage());
            score += 1;
            applyBrickImpact(ball, brick);
            if (ball.isExplosive()) {
                applyExplosionDamage(ball.getCenter(), brick);
            }
            if (destroyed) {
                spawnBrickFragments(brick);
                trySpawnItem(brick);
                bricks.removeValue(brick, true);
                if (bricks.isEmpty()) {
                    result = GameResult.VICTORY;
                    ballLaunched = false;
                    victoryPending = true;
                }
            }
            if (!penetrates) {
                break;
            }
        }
    }

    private boolean isBallIntersectingBrick(BallState ball, BrickBlock brick) {
        Vector2 brickCenter = getBrickCenter(brick);
        float halfWidth = brick.getBounds().width * 0.5f;
        float halfHeight = brick.getBounds().height * 0.5f;
        Vector2 localCurrent = rotateAroundOrigin(new Vector2(ball.getCenter()).sub(brickCenter), -brick.getRotationDegrees());
        return intersectsLocalRectangle(localCurrent, halfWidth, halfHeight, getBallRadius(ball));
    }

    private boolean collideWithBrick(BallState ball, BrickBlock brick, Vector2 previousCenter) {
        Vector2 brickCenter = getBrickCenter(brick);
        float rotation = brick.getRotationDegrees();
        float halfWidth = brick.getBounds().width * 0.5f;
        float halfHeight = brick.getBounds().height * 0.5f;
        float radius = getBallRadius(ball);
        Vector2 localCurrent = rotateAroundOrigin(new Vector2(ball.getCenter()).sub(brickCenter), -rotation);
        if (!intersectsLocalRectangle(localCurrent, halfWidth, halfHeight, radius)) {
            return false;
        }
        Vector2 localPrevious = rotateAroundOrigin(new Vector2(previousCenter).sub(brickCenter), -rotation);
        Vector2 localVelocity = rotateAroundOrigin(new Vector2(ball.getVelocity()), -rotation);
        Vector2 localNormal = determineLocalNormal(localCurrent, localPrevious, halfWidth, halfHeight, radius);
        if (Math.abs(localNormal.x) > 0f) {
            localCurrent.x = Math.signum(localNormal.x) * (halfWidth + radius);
            localVelocity.x = -localVelocity.x;
        }
        if (Math.abs(localNormal.y) > 0f) {
            localCurrent.y = Math.signum(localNormal.y) * (halfHeight + radius);
            localVelocity.y = -localVelocity.y;
        }
        ball.getCenter().set(rotateAroundOrigin(localCurrent, rotation).add(brickCenter));
        ball.getVelocity().set(rotateAroundOrigin(localVelocity, rotation));
        return true;
    }

    private Vector2 getBrickCenter(BrickBlock brick) {
        Rectangle bounds = brick.getBounds();
        return new Vector2(bounds.x + bounds.width * 0.5f, bounds.y + bounds.height * 0.5f);
    }

    private boolean intersectsLocalRectangle(Vector2 localCenter, float halfWidth, float halfHeight, float radius) {
        float closestX = MathUtils.clamp(localCenter.x, -halfWidth, halfWidth);
        float closestY = MathUtils.clamp(localCenter.y, -halfHeight, halfHeight);
        float dx = localCenter.x - closestX;
        float dy = localCenter.y - closestY;
        return dx * dx + dy * dy <= radius * radius;
    }

    private Vector2 determineLocalNormal(Vector2 current, Vector2 previous, float halfWidth, float halfHeight, float radius) {
        if (previous.x + radius <= -halfWidth) {
            return new Vector2(-1f, 0f);
        }
        if (previous.x - radius >= halfWidth) {
            return new Vector2(1f, 0f);
        }
        if (previous.y + radius <= -halfHeight) {
            return new Vector2(0f, -1f);
        }
        if (previous.y - radius >= halfHeight) {
            return new Vector2(0f, 1f);
        }
        float overlapLeft = Math.abs((current.x + radius) - (-halfWidth));
        float overlapRight = Math.abs(halfWidth - (current.x - radius));
        float overlapBottom = Math.abs((current.y + radius) - (-halfHeight));
        float overlapTop = Math.abs(halfHeight - (current.y - radius));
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

    private Vector2 rotateAroundOrigin(Vector2 vector, float degrees) {
        float radians = degrees * MathUtils.degreesToRadians;
        float cos = MathUtils.cos(radians);
        float sin = MathUtils.sin(radians);
        return new Vector2(vector.x * cos - vector.y * sin, vector.x * sin + vector.y * cos);
    }

    private void trySpawnItem(BrickBlock brick) {
        if (random.nextFloat() > GameBalanceConfig.ITEM_DROP_CHANCE) {
            return;
        }
        ItemType[] itemTypes = getAvailableItemTypes();
        ItemType type = selectDroppedItemType(itemTypes);
        float size = GameBalanceConfig.ITEM_SIZE;
        Rectangle bounds = brick.getBounds();
        float x = bounds.x + (bounds.width - size) * 0.5f;
        float y = bounds.y + (bounds.height - size) * 0.5f;
        fallingItems.add(new FallingItem(type, new Rectangle(x, y, size, size), new Vector2(0f, -GameBalanceConfig.ITEM_FALL_SPEED)));
    }

    private ItemType[] getAvailableItemTypes() {
        if (level.ordinal() >= GameLevel.LEVEL_SEVEN.ordinal()) {
            return ItemType.values();
        }
        if (level == GameLevel.LEVEL_SIX) {
            return new ItemType[] {
                    ItemType.EXTRA_RESPAWN,
                    ItemType.BALL_DAMAGE,
                    ItemType.PADDLE_SCALE,
                    ItemType.PADDLE_SHRINK,
                    ItemType.BALL_SPLIT,
                    ItemType.BALL_BLAST,
                    ItemType.BALL_SPEED
            };
        }
        if (level == GameLevel.LEVEL_FIVE) {
            return new ItemType[] {
                    ItemType.EXTRA_RESPAWN,
                    ItemType.BALL_DAMAGE,
                    ItemType.PADDLE_SCALE,
                    ItemType.PADDLE_SHRINK,
                    ItemType.BALL_BLAST,
                    ItemType.BALL_SPEED
            };
        }
        if (level == GameLevel.LEVEL_FOUR) {
            return new ItemType[] { ItemType.EXTRA_RESPAWN, ItemType.BALL_DAMAGE, ItemType.PADDLE_SCALE, ItemType.PADDLE_SHRINK };
        }
        return new ItemType[] { ItemType.EXTRA_RESPAWN, ItemType.BALL_DAMAGE, ItemType.PADDLE_SCALE };
    }

    private ItemType selectDroppedItemType(ItemType[] itemTypes) {
        if (level.ordinal() < GameLevel.LEVEL_SEVEN.ordinal()) {
            return itemTypes[random.nextInt(itemTypes.length)];
        }
        float totalWeight = 0f;
        for (ItemType itemType : itemTypes) {
            totalWeight += getItemDropWeight(itemType);
        }
        float rolled = random.nextFloat() * totalWeight;
        float accumulated = 0f;
        for (ItemType itemType : itemTypes) {
            accumulated += getItemDropWeight(itemType);
            if (rolled <= accumulated) {
                return itemType;
            }
        }
        return itemTypes[itemTypes.length - 1];
    }

    private float getItemDropWeight(ItemType itemType) {
        if (level.ordinal() >= GameLevel.LEVEL_SEVEN.ordinal() && itemType == ItemType.PADDLE_FULL) {
            return fullPaddleCollected ? 0.1f : 1f;
        }
        if (level == GameLevel.LEVEL_SEVEN && currentFullPaddleRemaining > 0f && itemType == ItemType.BALL_SPLIT) {
            return 0.5f;
        }
        return 1f;
    }

    private void applyBrickImpact(BallState ball, BrickBlock brick) {
        if (!brick.isMovable()) {
            return;
        }
        Vector2 direction = new Vector2(getBrickCenter(brick)).sub(ball.getCenter()).nor();
        if (direction.isZero(0.001f)) {
            direction.set(ball.getVelocity()).nor();
        }
        float impulse = GameBalanceConfig.BRICK_IMPACT_IMPULSE * (1f + (brick.getMaxHitPoints() - 1) * 0.08f);
        brick.getVelocity().mulAdd(direction, impulse);
    }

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

    private Vector2 localToWorld(Rectangle bounds, float rotationDegrees, float localX, float localY) {
        float centeredX = localX - bounds.width * 0.5f;
        float centeredY = localY - bounds.height * 0.5f;
        Vector2 rotated = rotateAroundOrigin(new Vector2(centeredX, centeredY), rotationDegrees);
        return new Vector2(bounds.x + bounds.width * 0.5f + rotated.x, bounds.y + bounds.height * 0.5f + rotated.y);
    }

    private void updateBrickFragments(float delta) {
        for (int index = brickFragments.size - 1; index >= 0; index--) {
            BrickFragment fragment = brickFragments.get(index);
            fragment.update(delta);
            if (!fragment.isAlive()) {
                brickFragments.removeIndex(index);
            }
        }
    }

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

    private void applyItem(ItemType type) {
        switch (type) {
            case EXTRA_RESPAWN -> respawnsRemaining = Math.min(maxRespawns, respawnsRemaining + GameBalanceConfig.EXTRA_RESPAWN_GAIN);
            case BALL_DAMAGE -> {
                currentBallDamageRemaining = GameBalanceConfig.BALL_DAMAGE_DURATION;
                for (BallState ball : balls) {
                    int nextDamage = ball.getVisualStyle() == BallState.VisualStyle.FIRE
                            ? Math.min(GameBalanceConfig.MAX_BALL_DAMAGE, ball.getDamage() + GameBalanceConfig.BALL_DAMAGE_GAIN)
                            : Math.min(GameBalanceConfig.MAX_BALL_DAMAGE, 1 + GameBalanceConfig.BALL_DAMAGE_GAIN);
                    applyFireBall(ball, nextDamage);
                }
            }
            case PADDLE_SCALE -> {
                currentPaddleScale = Math.min(GameBalanceConfig.MAX_PADDLE_SCALE, currentPaddleScale + GameBalanceConfig.PADDLE_SCALE_GAIN);
                updatePaddleWidth();
            }
            case PADDLE_FULL -> {
                fullPaddleCollected = true;
                currentFullPaddleRemaining = GameBalanceConfig.FULL_PADDLE_DURATION;
                updatePaddleWidth();
            }
            case PADDLE_SHRINK -> {
                currentPaddleScale = Math.max(1f, currentPaddleScale - GameBalanceConfig.PADDLE_SCALE_GAIN);
                updatePaddleWidth();
            }
            case BALL_SPLIT -> splitPrimaryBall();
            case BALL_BLAST -> applyBlastBall();
            case BALL_SPEED -> applySpeedBall();
        }
    }

    private void splitPrimaryBall() {
        if (balls.isEmpty()) {
            return;
        }
        Array<BallState> sources = new Array<>();
        for (BallState ball : balls) {
            sources.add(ball.copy());
        }
        int splitCount = Math.max(3, GameBalanceConfig.SPLIT_BALL_COUNT);
        float spreadStep = 44f / (splitCount - 1f);
        balls.clear();
        for (BallState source : sources) {
            Vector2 baseVelocity = source.getVelocity().isZero(0.001f)
                    ? new Vector2(0f, GameBalanceConfig.BALL_SPEED * source.getSpeedMultiplier())
                    : new Vector2(source.getVelocity());
            for (int index = 0; index < splitCount; index++) {
                float angle = -22f + spreadStep * index;
                BallState splitBall = source.copy();
                splitBall.getCenter().set(source.getCenter());
                splitBall.getVelocity().set(baseVelocity).nor().rotateDeg(angle).scl(baseVelocity.len());
                balls.add(splitBall);
            }
        }
        ballLaunched = true;
    }

    private void applyFireBall(BallState ball, int damage) {
        ball.setExplosive(false);
        ball.setRadiusScale(1f);
        ball.setSpeedMultiplier(1f);
        ball.setVisualStyle(BallState.VisualStyle.FIRE);
        ball.setColorTint(NORMAL_BALL_COLOR);
        ball.setDamage(damage);
        normalizeBallVelocity(ball, GameBalanceConfig.BALL_SPEED);
    }

    private void applyBlastBall() {
        currentBallDamageRemaining = 0f;
        for (BallState ball : balls) {
            ball.setDamage(1);
            ball.setRadiusScale(1f);
            ball.setSpeedMultiplier(1f);
            ball.setVisualStyle(BallState.VisualStyle.NORMAL);
            ball.setColorTint(BLAST_BALL_COLOR);
            ball.setExplosive(true);
            normalizeBallVelocity(ball, GameBalanceConfig.BALL_SPEED);
        }
    }

    private void applySpeedBall() {
        currentBallDamageRemaining = 0f;
        for (BallState ball : balls) {
            ball.setDamage(1);
            ball.setExplosive(false);
            ball.setRadiusScale(GameBalanceConfig.SPEED_BALL_SCALE);
            ball.setSpeedMultiplier(GameBalanceConfig.SPEED_BALL_MULTIPLIER);
            ball.setVisualStyle(BallState.VisualStyle.SPEED);
            ball.setColorTint(SPEED_BALL_COLOR);
            normalizeBallVelocity(ball, GameBalanceConfig.BALL_SPEED * GameBalanceConfig.SPEED_BALL_MULTIPLIER);
        }
    }

    private void applyExplosionDamage(Vector2 impactCenter, BrickBlock directBrick) {
        Array<BrickBlock> destroyed = new Array<>();
        for (BrickBlock candidate : bricks) {
            if (candidate == directBrick || !intersectsCircleRectangle(impactCenter, GameBalanceConfig.BLAST_RADIUS, candidate.getBounds())) {
                continue;
            }
            queueBrickHit(candidate.getMaxHitPoints());
            boolean destroyedNow = candidate.applyHit(1);
            score += 1;
            if (destroyedNow) {
                destroyed.add(candidate);
            }
        }
        for (BrickBlock brick : destroyed) {
            spawnBrickFragments(brick);
            trySpawnItem(brick);
            bricks.removeValue(brick, true);
        }
        if (bricks.isEmpty()) {
            result = GameResult.VICTORY;
            ballLaunched = false;
            victoryPending = true;
        }
    }

    private BallState createDerivedBall(
            Vector2 center,
            Vector2 velocity,
            int damage,
            float radiusScale,
            float speedMultiplier,
            BallState.VisualStyle style,
            Color tint
    ) {
        return new BallState(center, velocity, damage, radiusScale, speedMultiplier, style, tint);
    }

    private void normalizeBallVelocity(BallState ball, float targetSpeed) {
        if (ball.getVelocity().isZero(0.001f)) {
            return;
        }
        ball.getVelocity().nor().scl(targetSpeed);
    }

    private void updateTemporaryModifiers(float delta) {
        if (currentFullPaddleRemaining > 0f) {
            currentFullPaddleRemaining = Math.max(0f, currentFullPaddleRemaining - delta);
            if (currentFullPaddleRemaining == 0f) {
                restorePaddleAfterFullWidth();
            }
        }
        if (currentBallDamageRemaining <= 0f) {
            return;
        }
        currentBallDamageRemaining = Math.max(0f, currentBallDamageRemaining - delta);
        if (currentBallDamageRemaining == 0f) {
            for (BallState ball : balls) {
                ball.setDamage(1);
                if (ball.getVisualStyle() == BallState.VisualStyle.FIRE) {
                    ball.setVisualStyle(BallState.VisualStyle.NORMAL);
                    ball.setColorTint(NORMAL_BALL_COLOR);
                }
            }
        }
    }

    private void updatePaddleWidth() {
        float previousBaseWidth = getBasePaddleWidthValue();
        float baseCenterX = basePaddleX + previousBaseWidth * 0.5f;
        basePaddleX = baseCenterX - getBasePaddleWidthValue() * 0.5f;
        clampBasePaddleWithinWalls();
        syncPaddleBoundsToCurrentMode();
    }

    private void restorePaddleAfterFullWidth() {
        syncPaddleBoundsToCurrentMode();
    }

    private void syncPaddleBoundsToCurrentMode() {
        if (currentFullPaddleRemaining > 0f) {
            paddleBounds.width = layout.getWorldWidth() - layout.getWallThickness() * 2f;
            paddleBounds.x = layout.getWallThickness();
            return;
        }
        paddleBounds.width = getBasePaddleWidthValue();
        paddleBounds.x = basePaddleX;
        clampPaddleWithinWalls();
        basePaddleX = paddleBounds.x;
    }

    private float getBasePaddleWidthValue() {
        return basePaddleWidth * currentPaddleScale;
    }

    private boolean intersectsCircleRectangle(Vector2 center, float radius, Rectangle rectangle) {
        float closestX = MathUtils.clamp(center.x, rectangle.x, rectangle.x + rectangle.width);
        float closestY = MathUtils.clamp(center.y, rectangle.y, rectangle.y + rectangle.height);
        float dx = center.x - closestX;
        float dy = center.y - closestY;
        return dx * dx + dy * dy <= radius * radius;
    }

    private void handleBallLoss() {
        missPending = true;
        respawnsRemaining -= 1;
        ballLaunched = false;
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
        resetToSingleAttachedBall();
    }

    private void resetActiveModifiers() {
        currentBallDamageRemaining = 0f;
        currentFullPaddleRemaining = 0f;
        currentPaddleScale = 1f;
        updatePaddleWidth();
    }

    private void resetToSingleAttachedBall() {
        balls.clear();
        BallState ball = new BallState(
                layout.createBallAbovePaddle(paddleBounds),
                new Vector2(),
                1,
                1f,
                1f,
                BallState.VisualStyle.NORMAL,
                NORMAL_BALL_COLOR
        );
        ball.setExplosive(false);
        balls.add(ball);
    }

    private void queueBounce() {
        bouncePending = true;
    }

    private void queueBrickHit(int hitPoints) {
        pendingBrickHitPoints = Math.max(pendingBrickHitPoints, hitPoints);
    }

    private float getBallRadiusValue(BallState ball) {
        return baseBallRadius * ball.getRadiusScale();
    }

    public boolean consumeBounceEvent() {
        boolean value = bouncePending;
        bouncePending = false;
        return value;
    }

    public int consumeBrickHitPoints() {
        int value = pendingBrickHitPoints;
        pendingBrickHitPoints = 0;
        return value;
    }

    public boolean consumeMissEvent() {
        boolean value = missPending;
        missPending = false;
        return value;
    }

    public ItemType consumeImpactSoundType() {
        ItemType value = pendingImpactSoundType;
        pendingImpactSoundType = null;
        return value;
    }

    public ItemType consumePickupType() {
        ItemType value = pendingPickupType;
        pendingPickupType = null;
        return value;
    }

    public boolean consumeVictoryEvent() {
        boolean value = victoryPending;
        victoryPending = false;
        return value;
    }

    public boolean consumeDefeatEvent() {
        boolean value = defeatPending;
        defeatPending = false;
        return value;
    }

    public GameLevel getLevel() {
        return level;
    }

    public Array<BrickBlock> getBricks() {
        return bricks;
    }

    public Array<BrickFragment> getBrickFragments() {
        return brickFragments;
    }

    public Array<FallingItem> getFallingItems() {
        return fallingItems;
    }

    public Rectangle getPaddleBounds() {
        return paddleBounds;
    }

    public Array<BallState> getBalls() {
        return balls;
    }

    public Vector2 getBallCenter() {
        return balls.isEmpty() ? new Vector2() : balls.first().getCenter();
    }

    public float getBallRadius() {
        return balls.isEmpty() ? baseBallRadius : getBallRadiusValue(balls.first());
    }

    public float getBallRadius(BallState ball) {
        return getBallRadiusValue(ball);
    }

    public Vector2 getBallVelocity() {
        return balls.isEmpty() ? new Vector2() : balls.first().getVelocity();
    }

    public int getScore() {
        return score;
    }

    public int getCurrentBallCount() {
        return result == GameResult.DEFEAT ? 0 : respawnsRemaining;
    }

    public int getMaxBallCount() {
        return maxRespawns;
    }

    public int getCurrentBallDamage() {
        int maxDamage = 1;
        for (BallState ball : balls) {
            maxDamage = Math.max(maxDamage, ball.getDamage());
        }
        return maxDamage;
    }

    public float getCurrentBallDamageRemaining() {
        return currentBallDamageRemaining;
    }

    public float getCurrentPaddleScale() {
        if (currentFullPaddleRemaining > 0f) {
            return (layout.getWorldWidth() - layout.getWallThickness() * 2f) / basePaddleWidth;
        }
        return currentPaddleScale;
    }

    public float getCurrentFullPaddleRemaining() {
        return currentFullPaddleRemaining;
    }

    public float getElapsedTime() {
        return elapsedTime;
    }

    public boolean isBallLaunched() {
        return ballLaunched;
    }

    public GameResult getResult() {
        return result;
    }

    public boolean isGameOver() {
        return result != GameResult.IN_PROGRESS;
    }
}
