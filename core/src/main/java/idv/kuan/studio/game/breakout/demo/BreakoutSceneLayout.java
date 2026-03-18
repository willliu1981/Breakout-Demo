package idv.kuan.studio.game.breakout.demo;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public final class BreakoutSceneLayout {
    private final float worldWidth;
    private final float worldHeight;
    private final float wallThickness;
    private final float paddleWidth;
    private final float paddleHeight;
    private final float paddleBottom;
    private final float ballDiameter;
    private final int lives;

    public BreakoutSceneLayout() {
        worldWidth = AppConfig.WINDOW_WIDTH;
        worldHeight = AppConfig.WINDOW_HEIGHT;
        wallThickness = AppConfig.WALL_THICKNESS;
        paddleWidth = worldWidth * AppConfig.PADDLE_WIDTH_RATIO;
        paddleHeight = AppConfig.PADDLE_HEIGHT;
        paddleBottom = AppConfig.PADDLE_BOTTOM_MARGIN;
        ballDiameter = paddleWidth * AppConfig.BALL_SIZE_RATIO_TO_PADDLE;
        lives = AppConfig.GAME_LIVES;
    }

    public float getWorldWidth() {
        return worldWidth;
    }

    public float getWorldHeight() {
        return worldHeight;
    }

    public float getWallThickness() {
        return wallThickness;
    }

    public float getPaddleWidth() {
        return paddleWidth;
    }

    public float getPaddleHeight() {
        return paddleHeight;
    }

    public float getPaddleBottom() {
        return paddleBottom;
    }

    public float getBallDiameter() {
        return ballDiameter;
    }

    public int getLives() {
        return lives;
    }

    public Array<Rectangle> createBricks() {
        Array<Rectangle> bricks = new Array<>();
        float brickAreaWidth = worldWidth - wallThickness * 2f - AppConfig.BRICK_SIDE_MARGIN * 2f;
        float brickWidth = (brickAreaWidth - (AppConfig.BRICK_COLUMNS - 1) * AppConfig.BRICK_GAP)
                / AppConfig.BRICK_COLUMNS;
        float startX = wallThickness + AppConfig.BRICK_SIDE_MARGIN;
        float startY = worldHeight - AppConfig.BRICK_TOP_MARGIN - AppConfig.BRICK_HEIGHT;

        for (int row = 0; row < AppConfig.BRICK_ROWS; row++) {
            for (int column = 0; column < AppConfig.BRICK_COLUMNS; column++) {
                float x = startX + column * (brickWidth + AppConfig.BRICK_GAP);
                float y = startY - row * (AppConfig.BRICK_HEIGHT + AppConfig.BRICK_GAP);
                bricks.add(new Rectangle(x, y, brickWidth, AppConfig.BRICK_HEIGHT));
            }
        }
        return bricks;
    }

    public Rectangle createInitialPaddle() {
        return new Rectangle(
                (worldWidth - paddleWidth) * 0.5f,
                paddleBottom,
                paddleWidth,
                paddleHeight
        );
    }

    public Vector2 createBallAbovePaddle(Rectangle paddleBounds) {
        return new Vector2(
                paddleBounds.x + paddleBounds.width * 0.5f,
                paddleBounds.y + paddleBounds.height + ballDiameter * 0.5f + 6f
        );
    }
}
