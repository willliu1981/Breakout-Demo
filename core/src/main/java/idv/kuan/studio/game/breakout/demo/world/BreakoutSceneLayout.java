package idv.kuan.studio.game.breakout.demo.world;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import idv.kuan.studio.game.breakout.demo.config.AppConfig;
import idv.kuan.studio.game.breakout.demo.config.GameBalanceConfig;

/**
 * 負責依照設定值計算遊戲世界中的版面尺寸與初始位置。
 */
public final class BreakoutSceneLayout {
    private final float worldWidth;
    private final float worldHeight;
    private final float wallThickness;
    private final float paddleWidth;
    private final float paddleHeight;
    private final float paddleBottom;
    private final float ballDiameter;

    /**
     * 依照專案設定建立場景版面資料。
     */
    public BreakoutSceneLayout() {
        worldWidth = AppConfig.WINDOW_WIDTH;
        worldHeight = AppConfig.WINDOW_HEIGHT;
        wallThickness = AppConfig.WALL_THICKNESS;
        paddleWidth = worldWidth * AppConfig.PADDLE_WIDTH_RATIO;
        paddleHeight = AppConfig.PADDLE_HEIGHT;
        paddleBottom = AppConfig.PADDLE_BOTTOM_MARGIN;
        ballDiameter = paddleWidth * AppConfig.BALL_SIZE_RATIO_TO_PADDLE;
    }

    /**
     * 取得遊戲世界寬度。
     */
    public float getWorldWidth() {
        return worldWidth;
    }

    /**
     * 取得遊戲世界高度。
     */
    public float getWorldHeight() {
        return worldHeight;
    }

    /**
     * 取得牆壁厚度。
     */
    public float getWallThickness() {
        return wallThickness;
    }

    /**
     * 取得初始橫桿寬度。
     */
    public float getBasePaddleWidth() {
        return paddleWidth;
    }

    /**
     * 取得白球直徑。
     */
    public float getBallDiameter() {
        return ballDiameter;
    }

    /**
     * 依照設定建立所有磚塊的初始範圍。
     */
    public Array<Rectangle> createBrickBounds() {
        return createBrickBounds(GameBalanceConfig.BRICK_ROWS);
    }

    /**
     * 建立指定列數的磚塊排列範圍。
     */
    public Array<Rectangle> createBrickBounds(int rows) {
        Array<Rectangle> bricks = new Array<>();
        float brickAreaWidth = getBrickAreaWidth();
        float brickWidth = (brickAreaWidth - (AppConfig.BRICK_COLUMNS - 1) * AppConfig.BRICK_GAP)
                / AppConfig.BRICK_COLUMNS;
        float startX = getBrickAreaLeft();
        float startY = getBrickAreaTop() - AppConfig.BRICK_HEIGHT;

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < AppConfig.BRICK_COLUMNS; column++) {
                float x = startX + column * (brickWidth + AppConfig.BRICK_GAP);
                float y = startY - row * (AppConfig.BRICK_HEIGHT + AppConfig.BRICK_GAP);
                bricks.add(new Rectangle(x, y, brickWidth, AppConfig.BRICK_HEIGHT));
            }
        }
        return bricks;
    }

    public float getBrickAreaLeft() {
        return wallThickness + AppConfig.BRICK_SIDE_MARGIN;
    }

    public float getBrickAreaWidth() {
        return worldWidth - wallThickness * 2f - AppConfig.BRICK_SIDE_MARGIN * 2f;
    }

    public float getBrickAreaTop() {
        return worldHeight - AppConfig.BRICK_TOP_MARGIN;
    }

    public float getBrickDividerY() {
        return worldHeight * 0.2f;
    }

    public Rectangle createBrickMotionBounds() {
        return new Rectangle(
                getBrickAreaLeft(),
                getBrickDividerY(),
                getBrickAreaWidth(),
                getBrickAreaTop() - getBrickDividerY()
        );
    }

    /**
     * 建立橫桿的初始位置與尺寸。
     */
    public Rectangle createInitialPaddle() {
        return new Rectangle(
                (worldWidth - paddleWidth) * 0.5f,
                paddleBottom,
                paddleWidth,
                paddleHeight
        );
    }

    /**
     * 計算白球停在橫桿上方待發射時的位置。
     */
    public Vector2 createBallAbovePaddle(Rectangle paddleBounds) {
        return new Vector2(
                paddleBounds.x + paddleBounds.width * 0.5f,
                paddleBounds.y + paddleBounds.height + ballDiameter * 0.5f + 12f
        );
    }
}
