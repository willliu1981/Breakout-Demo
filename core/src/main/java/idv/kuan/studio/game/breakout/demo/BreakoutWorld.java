package idv.kuan.studio.game.breakout.demo;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

import java.util.Random;

public final class BreakoutWorld {
    private static final int COLLISION_DAMAGE = 1;

    private final BreakoutSceneLayout layout;
    private final Array<BrickBlock> bricks;
    private final Rectangle paddleBounds;
    private final Vector2 ballCenter;
    private final Vector2 ballVelocity;
    private final float ballRadius;
    private final Random random;
    private boolean ballLaunched;
    private boolean gameOver;
    private boolean bouncePending;
    private boolean missPending;
    private int score;
    private int respawnsRemaining;

    public BreakoutWorld(BreakoutSceneLayout layout) {
        this.layout = layout;
        random = new Random();
        bricks = createBricks(layout.createBrickBounds());
        paddleBounds = layout.createInitialPaddle();
        ballCenter = layout.createBallAbovePaddle(paddleBounds);
        ballVelocity = new Vector2();
        ballRadius = layout.getBallDiameter() * 0.5f;
        respawnsRemaining = AppConfig.BALL_RESPAWNS;
    }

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

        if (gameOver) {
            return;
        }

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
            break;
        }
    }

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

    private boolean intersectsCircleRectangle(Vector2 center, float radius, Rectangle rectangle) {
        float closestX = MathUtils.clamp(center.x, rectangle.x, rectangle.x + rectangle.width);
        float closestY = MathUtils.clamp(center.y, rectangle.y, rectangle.y + rectangle.height);
        float dx = center.x - closestX;
        float dy = center.y - closestY;
        return dx * dx + dy * dy <= radius * radius;
    }

    private void handleBallLoss() {
        if (ballCenter.y + ballRadius >= 0f) {
            return;
        }

        missPending = true;
        respawnsRemaining -= 1;
        ballLaunched = false;
        ballVelocity.setZero();
        if (respawnsRemaining <= 0) {
            gameOver = true;
            return;
        }
        ballCenter.set(layout.createBallAbovePaddle(paddleBounds));
    }

    private void queueBounce() {
        bouncePending = true;
    }

    public boolean consumeBounceEvent() {
        boolean value = bouncePending;
        bouncePending = false;
        return value;
    }

    public boolean consumeMissEvent() {
        boolean value = missPending;
        missPending = false;
        return value;
    }

    public Array<BrickBlock> getBricks() {
        return bricks;
    }

    public Rectangle getPaddleBounds() {
        return paddleBounds;
    }

    public Vector2 getBallCenter() {
        return ballCenter;
    }

    public float getBallRadius() {
        return ballRadius;
    }

    public int getScore() {
        return score;
    }

    public int getRespawnsRemaining() {
        return Math.max(respawnsRemaining, 0);
    }

    public boolean isBallLaunched() {
        return ballLaunched;
    }

    public boolean isGameOver() {
        return gameOver;
    }
}
