package idv.kuan.studio.game.breakout.demo.world;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

/**
 * 產生並繪製帶有星點動畫與大型天體的太空背景。
 */
public final class SpaceBackground {
    private static final Color BACKGROUND_TOP = Color.valueOf("0a1730");
    private static final Color BACKGROUND_MIDDLE = Color.valueOf("071121");
    private static final Color BACKGROUND_BOTTOM = Color.valueOf("02050b");
    private static final int STAR_COUNT = 112;
    private static final int PLANET_COUNT = 4;

    private final float worldWidth;
    private final float worldHeight;
    private final Vector2 orbitCenter;
    private final Array<Star> stars;
    private final Array<Planet> planets;
    private float elapsedTime;

    /**
     * 建立背景並預先生成星點與大型天體資料。
     */
    public SpaceBackground(float worldWidth, float worldHeight) {
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        orbitCenter = new Vector2(worldWidth * 0.5f, worldHeight * 0.52f);
        stars = new Array<>();
        planets = new Array<>();
        initialize();
    }

    /**
     * 初始化背景元素，避免每一幀重新產生隨機資料。
     */
    private void initialize() {
        for (int index = 0; index < STAR_COUNT; index++) {
            float radius = MathUtils.random(120f, Math.min(worldWidth, worldHeight) * 0.56f);
            float angle = MathUtils.random(0f, 360f);
            float orbitSpeed = MathUtils.random(-5f, 5f);
            float size = MathUtils.random(1.4f, 4.8f);
            float alpha = MathUtils.random(0.28f, 0.86f);
            float twinkleStrength = MathUtils.randomBoolean(0.32f) ? MathUtils.random(0.18f, 0.55f) : 0f;
            float twinkleSpeed = MathUtils.random(1.4f, 4.8f);
            float twinklePhase = MathUtils.random(0f, MathUtils.PI2);
            float driftAmount = MathUtils.random(4f, 22f);
            stars.add(new Star(radius, angle, orbitSpeed, size, alpha, twinkleStrength, twinkleSpeed, twinklePhase, driftAmount));
        }

        planets.add(new Planet(worldWidth * 0.23f, worldHeight * 0.19f, worldWidth * 0.10f, Color.valueOf("4d6cb5"), 0.92f));
        planets.add(new Planet(worldWidth * 0.31f, worldHeight * 0.82f, worldWidth * 0.12f, Color.valueOf("4c88c4"), 0.86f));
        planets.add(new Planet(worldWidth * 0.69f, worldHeight * 0.79f, worldWidth * 0.17f, Color.valueOf("4388c6"), 0.9f));
        planets.add(new Planet(worldWidth * 0.83f, worldHeight * 0.28f, worldWidth * 0.08f, Color.valueOf("6b5ab4"), 0.78f));
    }

    /**
     * 更新星點軌道與閃爍動畫。
     */
    public void update(float delta) {
        elapsedTime += delta;
        for (Star star : stars) {
            star.angleDegrees = (star.angleDegrees + star.orbitSpeedDegrees * delta) % 360f;
        }
    }

    /**
     * 繪製背景漸層、星點與大型天體。
     */
    public void render(ShapeRenderer shapeRenderer) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.rect(0f, 0f, worldWidth, worldHeight,
                BACKGROUND_BOTTOM, BACKGROUND_BOTTOM, BACKGROUND_TOP, BACKGROUND_TOP);
        shapeRenderer.setColor(BACKGROUND_MIDDLE);
        shapeRenderer.rect(0f, worldHeight * 0.2f, worldWidth, worldHeight * 0.45f);

        renderStars(shapeRenderer);
        renderPlanets(shapeRenderer);
        shapeRenderer.end();
    }

    /**
     * 繪製會環繞軸心旋轉並隨機閃爍的星點。
     */
    private void renderStars(ShapeRenderer shapeRenderer) {
        for (Star star : stars) {
            Vector2 position = getStarPosition(star);
            float pulse = star.twinkleStrength <= 0f
                    ? 0f
                    : star.twinkleStrength * (0.5f + 0.5f * MathUtils.sin(elapsedTime * star.twinkleSpeed + star.twinklePhase));
            float alpha = MathUtils.clamp(star.baseAlpha + pulse, 0.18f, 1f);
            float size = star.baseSize * (1f + pulse * 0.32f);
            shapeRenderer.setColor(0.86f, 0.93f, 1f, alpha * 0.2f);
            shapeRenderer.circle(position.x, position.y, size * 2.3f);
            shapeRenderer.setColor(0.92f, 0.97f, 1f, alpha);
            shapeRenderer.circle(position.x, position.y, size);
        }
    }

    /**
     * 計算星點目前的世界位置，並保證仍停留在畫面範圍內。
     */
    private Vector2 getStarPosition(Star star) {
        float radians = star.angleDegrees * MathUtils.degreesToRadians;
        float x = orbitCenter.x + MathUtils.cos(radians) * star.orbitRadius;
        float y = orbitCenter.y + MathUtils.sin(radians) * star.orbitRadius * 0.76f;
        x += MathUtils.sin(elapsedTime * star.twinkleSpeed * 0.55f + star.twinklePhase) * star.driftAmount;
        y += MathUtils.cos(elapsedTime * star.twinkleSpeed * 0.48f + star.twinklePhase * 1.3f) * star.driftAmount * 0.65f;
        float padding = 10f;
        return new Vector2(
                MathUtils.clamp(x, padding, worldWidth - padding),
                MathUtils.clamp(y, padding, worldHeight - padding)
        );
    }

    /**
     * 繪製位於星點前方的大型天體與霧狀光暈。
     */
    private void renderPlanets(ShapeRenderer shapeRenderer) {
        for (Planet planet : planets) {
            shapeRenderer.setColor(planet.color.r * 0.45f, planet.color.g * 0.55f, planet.color.b * 0.72f, 0.12f);
            shapeRenderer.circle(planet.center.x, planet.center.y, planet.radius * 1.28f);
            shapeRenderer.setColor(planet.color.r, planet.color.g, planet.color.b, planet.alpha);
            shapeRenderer.circle(planet.center.x, planet.center.y, planet.radius);
            shapeRenderer.setColor(1f, 1f, 1f, 0.08f);
            shapeRenderer.circle(planet.center.x - planet.radius * 0.22f, planet.center.y + planet.radius * 0.24f, planet.radius * 0.46f);
        }
    }

    /**
     * 保存單顆星點的軌道與閃爍參數。
     */
    private static final class Star {
        private final float orbitRadius;
        private final float orbitSpeedDegrees;
        private final float baseSize;
        private final float baseAlpha;
        private final float twinkleStrength;
        private final float twinkleSpeed;
        private final float twinklePhase;
        private final float driftAmount;
        private float angleDegrees;

        /**
         * 建立單顆星點資料。
         */
        private Star(
                float orbitRadius,
                float angleDegrees,
                float orbitSpeedDegrees,
                float baseSize,
                float baseAlpha,
                float twinkleStrength,
                float twinkleSpeed,
                float twinklePhase,
                float driftAmount
        ) {
            this.orbitRadius = orbitRadius;
            this.angleDegrees = angleDegrees;
            this.orbitSpeedDegrees = orbitSpeedDegrees;
            this.baseSize = baseSize;
            this.baseAlpha = baseAlpha;
            this.twinkleStrength = twinkleStrength;
            this.twinkleSpeed = twinkleSpeed;
            this.twinklePhase = twinklePhase;
            this.driftAmount = driftAmount;
        }
    }

    /**
     * 保存大型天體的位置與顏色資料。
     */
    private static final class Planet {
        private final Vector2 center;
        private final float radius;
        private final Color color;
        private final float alpha;

        /**
         * 建立單顆大型天體資料。
         */
        private Planet(float x, float y, float radius, Color color, float alpha) {
            center = new Vector2(x, y);
            this.radius = radius;
            this.color = color;
            this.alpha = alpha;
        }
    }
}
