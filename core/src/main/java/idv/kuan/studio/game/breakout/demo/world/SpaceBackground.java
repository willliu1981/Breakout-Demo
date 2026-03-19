package idv.kuan.studio.game.breakout.demo.world;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import idv.kuan.studio.game.breakout.demo.config.AppConfig;

public final class SpaceBackground {
    private static final Color BACKGROUND_TOP = Color.valueOf("0a1730");
    private static final Color BACKGROUND_MIDDLE = Color.valueOf("071121");
    private static final Color BACKGROUND_BOTTOM = Color.valueOf("02050b");
    private static final int STAR_COUNT = 56;
    private static final float STAR_MIN_ALPHA = 0f;
    private static final float STAR_MAX_ALPHA = 1f;
    private static final Color[] PLANET_COLORS = {
            Color.valueOf("4d6cb5"),
            Color.valueOf("6b5ab4"),
            Color.valueOf("4c88c4"),
            Color.valueOf("5d79c2"),
            Color.valueOf("5765b5")
    };

    private final float worldWidth;
    private final float worldHeight;
    private final float planetScale;
    private final boolean showMeteors;
    private final Vector2 tmpPosition;
    private final Array<Star> stars;
    private final Array<Planet> planets;
    private final Array<Meteor> meteors;
    private float meteorSpawnTimer;
    private float nextMeteorSpawnDelay;
    private float elapsedTime;

    public SpaceBackground(float worldWidth, float worldHeight) {
        this(worldWidth, worldHeight, 1f, false);
    }

    public SpaceBackground(float worldWidth, float worldHeight, float planetScale) {
        this(worldWidth, worldHeight, planetScale, false);
    }

    public SpaceBackground(float worldWidth, float worldHeight, float planetScale, boolean showMeteors) {
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        this.planetScale = planetScale;
        this.showMeteors = showMeteors;
        tmpPosition = new Vector2();
        stars = new Array<>();
        planets = new Array<>();
        meteors = new Array<>();
        initialize();
    }

    private void initialize() {
        for (int index = 0; index < STAR_COUNT; index++) {
            float x = MathUtils.random(10f, worldWidth - 10f);
            float y = MathUtils.random(10f, worldHeight - 10f);
            float size = MathUtils.random(0.7f, 2.4f);
            float alpha = MathUtils.random(0.3f, 0.92f);
            boolean twinkles = MathUtils.randomBoolean(0.72f);
            float twinkleStrength = twinkles ? MathUtils.random(0.22f, 0.82f) : 0f;
            float twinkleSpeed = twinkles ? MathUtils.random(0.9f, 3.2f) : 0f;
            float twinklePhase = MathUtils.random(0f, MathUtils.PI2);
            stars.add(new Star(x, y, size, alpha, twinkleStrength, twinkleSpeed, twinklePhase));
        }

        initializePlanets();
        nextMeteorSpawnDelay = randomMeteorSpawnDelay();
    }

    private void initializePlanets() {
        int minCount = Math.max(1, AppConfig.BACKGROUND_PLANET_COUNT_MIN);
        int maxCount = Math.max(minCount, AppConfig.BACKGROUND_PLANET_COUNT_MAX);
        int count = MathUtils.random(minCount, maxCount);
        float orbitCenterX = worldWidth * 0.5f;
        float orbitCenterY = worldHeight * 0.5f;

        for (int index = 0; index < count; index++) {
            float radius = worldWidth * MathUtils.random(0.08f, 0.14f) * planetScale;
            float orbitRadiusX = worldWidth * MathUtils.random(0.22f, 0.42f);
            float orbitRadiusY = worldHeight * MathUtils.random(0.18f, 0.38f);
            float speed = MathUtils.random(10f, 24f) * AppConfig.BACKGROUND_PLANET_ORBIT_SPEED_SCALE;
            if (MathUtils.randomBoolean()) {
                speed *= -1f;
            }
            float phase = MathUtils.random(0f, 360f);
            float alpha = MathUtils.random(0.78f, 0.94f);
            float coreSize = MathUtils.random(0.46f, 0.56f);
            Color color = PLANET_COLORS[index % PLANET_COLORS.length];
            planets.add(new Planet(orbitCenterX, orbitCenterY, radius, color, alpha, orbitRadiusX, orbitRadiusY, speed, phase, coreSize));
        }
    }

    public void update(float delta) {
        elapsedTime += delta;
        if (showMeteors) {
            updateMeteors(delta);
        }
    }

    public void render(ShapeRenderer shapeRenderer) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.rect(0f, 0f, worldWidth, worldHeight,
                BACKGROUND_BOTTOM, BACKGROUND_BOTTOM, BACKGROUND_TOP, BACKGROUND_TOP);
        shapeRenderer.setColor(BACKGROUND_MIDDLE);
        if (showMeteors) {
            shapeRenderer.rect(0f, 0f, worldWidth, worldHeight * 0.65f);
        } else {
            shapeRenderer.rect(0f, worldHeight * 0.2f, worldWidth, worldHeight * 0.45f);
        }
        renderStars(shapeRenderer);
        renderPlanets(shapeRenderer);
        renderMeteors(shapeRenderer);
        shapeRenderer.end();
    }

    private void updateMeteors(float delta) {
        meteorSpawnTimer += delta;
        if (meteorSpawnTimer >= nextMeteorSpawnDelay) {
            meteorSpawnTimer = 0f;
            nextMeteorSpawnDelay = randomMeteorSpawnDelay();
            meteors.add(createMeteor());
        }
        for (int index = meteors.size - 1; index >= 0; index--) {
            Meteor meteor = meteors.get(index);
            meteor.position.mulAdd(meteor.velocity, delta);
            if (meteor.position.x < -meteor.length || meteor.position.x > worldWidth + meteor.length
                    || meteor.position.y < -meteor.length || meteor.position.y > worldHeight + meteor.length) {
                meteors.removeIndex(index);
            }
        }
    }

    private void renderStars(ShapeRenderer shapeRenderer) {
        for (Star star : stars) {
            Vector2 position = getStarPosition(star);
            float twinkle = getStarTwinkle(star);
            float alpha = MathUtils.clamp(star.baseAlpha + twinkle, STAR_MIN_ALPHA, STAR_MAX_ALPHA);
            float glowAlpha = MathUtils.clamp(alpha * 0.34f, 0f, 0.42f);
            float size = star.baseSize * (1f + Math.abs(twinkle) * 0.72f);
            shapeRenderer.setColor(0.86f, 0.93f, 1f, glowAlpha);
            shapeRenderer.circle(position.x, position.y, size * 2.1f);
            shapeRenderer.setColor(0.92f, 0.97f, 1f, alpha);
            shapeRenderer.circle(position.x, position.y, size);
        }
    }

    private float getStarTwinkle(Star star) {
        if (star.twinkleStrength <= 0f) {
            return 0f;
        }
        float primary = MathUtils.sin(elapsedTime * star.twinkleSpeed + star.twinklePhase);
        float secondary = MathUtils.sin(elapsedTime * (star.twinkleSpeed * 0.43f) + star.twinklePhase * 1.7f) * 0.32f;
        float combined = (primary + secondary) * star.twinkleStrength;
        if (star.canFullyFade) {
            return combined - star.baseAlpha;
        }
        return combined;
    }

    private Vector2 getStarPosition(Star star) {
        tmpPosition.set(star.x, star.y);
        return tmpPosition;
    }

    private void renderPlanets(ShapeRenderer shapeRenderer) {
        Array<PlanetRenderState> states = new Array<>(planets.size);
        for (Planet planet : planets) {
            Vector2 center = getPlanetPosition(planet);
            float nearFactor = getPlanetNearFactor(center.y);
            float bodyRadius = planet.radius * (AppConfig.BACKGROUND_PLANET_FRONT_SCALE_MIN
                    + AppConfig.BACKGROUND_PLANET_FRONT_SCALE_RANGE * nearFactor);
            states.add(new PlanetRenderState(planet, center.x, center.y, nearFactor, bodyRadius));
        }

        states.sort((left, right) -> Float.compare(right.centerY, left.centerY));
        for (PlanetRenderState state : states) {
            renderPlanet(shapeRenderer, state);
        }
    }

    private float getPlanetNearFactor(float centerY) {
        return MathUtils.clamp(1f - (centerY / worldHeight), 0f, 1f);
    }

    private void renderPlanet(ShapeRenderer shapeRenderer, PlanetRenderState state) {
        float coreRadius = state.bodyRadius * state.planet.coreSize;
        shapeRenderer.setColor(state.planet.color.r * 0.28f, state.planet.color.g * 0.34f, state.planet.color.b * 0.5f,
                0.08f + 0.12f * state.nearFactor);
        shapeRenderer.circle(state.centerX, state.centerY, state.bodyRadius * 1.42f);
        shapeRenderer.setColor(state.planet.color.r * 0.74f, state.planet.color.g * 0.82f, state.planet.color.b * 1.04f,
                state.planet.alpha * (0.86f + 0.12f * state.nearFactor));
        shapeRenderer.circle(state.centerX, state.centerY, state.bodyRadius);
        shapeRenderer.setColor(state.planet.color.r, state.planet.color.g, state.planet.color.b, state.planet.alpha);
        shapeRenderer.circle(state.centerX, state.centerY, state.bodyRadius * 0.76f);
        shapeRenderer.setColor(1f, 1f, 1f, 0.94f);
        shapeRenderer.circle(state.centerX - state.bodyRadius * 0.22f, state.centerY + state.bodyRadius * 0.18f, coreRadius);
    }

    private Vector2 getPlanetPosition(Planet planet) {
        float radians = getPlanetAngleRadians(planet);
        float x = planet.orbitCenterX + MathUtils.cos(radians) * planet.orbitRadiusX;
        float y = planet.orbitCenterY + MathUtils.sin(radians) * planet.orbitRadiusY;
        tmpPosition.set(x, y);
        return tmpPosition;
    }

    private float getPlanetAngleRadians(Planet planet) {
        float angleDegrees = elapsedTime * planet.orbitSpeedDegrees + planet.orbitPhaseDegrees;
        return angleDegrees * MathUtils.degreesToRadians;
    }

    private void renderMeteors(ShapeRenderer shapeRenderer) {
        if (!showMeteors) {
            return;
        }
        for (Meteor meteor : meteors) {
            float tailStepX = meteor.direction.x * meteor.length;
            float tailStepY = meteor.direction.y * meteor.length;
            int segments = 8;
            for (int index = 1; index <= segments; index++) {
                float progress = index / (float) segments;
                float freshness = 1f - progress;
                if (!shouldRenderMeteorTailSegment(meteor, index)) {
                    continue;
                }
                float x = meteor.position.x - tailStepX * progress;
                float y = meteor.position.y - tailStepY * progress;
                float radius = meteor.headRadius * (0.18f + freshness * 0.82f);
                float alpha = 0.015f + freshness * 0.22f;
                shapeRenderer.setColor(0.82f, 0.92f, 1f, alpha);
                shapeRenderer.circle(x, y, radius);
            }
            shapeRenderer.setColor(0.92f, 0.97f, 1f, 0.95f);
            shapeRenderer.circle(meteor.position.x, meteor.position.y, meteor.headRadius);
        }
    }

    private boolean shouldRenderMeteorTailSegment(Meteor meteor, int segmentIndex) {
        int emissionWindow = Math.max(1, (int) (elapsedTime * meteor.emissionRate + segmentIndex * 7f));
        int hash = emissionWindow * 1103515245 + meteor.emissionSeed * 12345 + segmentIndex * 42589;
        int normalized = Math.abs(hash % 100);
        return normalized >= meteor.emissionGapThreshold;
    }

    private float randomMeteorSpawnDelay() {
        return MathUtils.random(AppConfig.BACKGROUND_MENU_METEOR_INTERVAL_MIN, AppConfig.BACKGROUND_MENU_METEOR_INTERVAL_MAX);
    }

    private Meteor createMeteor() {
        boolean fromLeft = MathUtils.randomBoolean();
        float startX = fromLeft ? -MathUtils.random(60f, 180f) : worldWidth + MathUtils.random(60f, 180f);
        float startY = MathUtils.random(worldHeight * 0.45f, worldHeight * 0.98f);
        float directionX = fromLeft ? 1f : -1f;
        float directionY = -MathUtils.random(0.42f, 0.68f);
        Vector2 direction = new Vector2(directionX, directionY).nor();
        float speed = MathUtils.random(AppConfig.BACKGROUND_MENU_METEOR_SPEED_MIN, AppConfig.BACKGROUND_MENU_METEOR_SPEED_MAX);
        float length = MathUtils.random(AppConfig.BACKGROUND_MENU_METEOR_LENGTH_MIN, AppConfig.BACKGROUND_MENU_METEOR_LENGTH_MAX);
        float headRadius = MathUtils.random(3.5f, 6.8f);
        int emissionSeed = MathUtils.random(10_000);
        float emissionRate = MathUtils.random(14f, 22f);
        int emissionGapThreshold = MathUtils.random(38, 62);
        return new Meteor(
                new Vector2(startX, startY),
                new Vector2(direction).scl(speed),
                direction,
                length,
                headRadius,
                emissionSeed,
                emissionRate,
                emissionGapThreshold
        );
    }

    private static final class Star {
        private final float x;
        private final float y;
        private final float baseSize;
        private final float baseAlpha;
        private final float twinkleStrength;
        private final float twinkleSpeed;
        private final float twinklePhase;
        private final boolean canFullyFade;

        private Star(float x, float y, float baseSize, float baseAlpha, float twinkleStrength, float twinkleSpeed, float twinklePhase) {
            this.x = x;
            this.y = y;
            this.baseSize = baseSize;
            this.baseAlpha = baseAlpha;
            this.twinkleStrength = twinkleStrength;
            this.twinkleSpeed = twinkleSpeed;
            this.twinklePhase = twinklePhase;
            this.canFullyFade = twinkleStrength > 0f && MathUtils.randomBoolean(0.38f);
        }
    }

    private static final class Planet {
        private final float orbitCenterX;
        private final float orbitCenterY;
        private final float radius;
        private final Color color;
        private final float alpha;
        private final float orbitRadiusX;
        private final float orbitRadiusY;
        private final float orbitSpeedDegrees;
        private final float orbitPhaseDegrees;
        private final float coreSize;

        private Planet(float orbitCenterX, float orbitCenterY, float radius, Color color, float alpha,
                float orbitRadiusX, float orbitRadiusY, float orbitSpeedDegrees, float orbitPhaseDegrees, float coreSize) {
            this.orbitCenterX = orbitCenterX;
            this.orbitCenterY = orbitCenterY;
            this.radius = radius;
            this.color = color;
            this.alpha = alpha;
            this.orbitRadiusX = orbitRadiusX;
            this.orbitRadiusY = orbitRadiusY;
            this.orbitSpeedDegrees = orbitSpeedDegrees;
            this.orbitPhaseDegrees = orbitPhaseDegrees;
            this.coreSize = coreSize;
        }
    }

    private static final class PlanetRenderState {
        private final Planet planet;
        private final float centerX;
        private final float centerY;
        private final float nearFactor;
        private final float bodyRadius;

        private PlanetRenderState(Planet planet, float centerX, float centerY, float nearFactor, float bodyRadius) {
            this.planet = planet;
            this.centerX = centerX;
            this.centerY = centerY;
            this.nearFactor = nearFactor;
            this.bodyRadius = bodyRadius;
        }
    }

    private static final class Meteor {
        private final Vector2 position;
        private final Vector2 velocity;
        private final Vector2 direction;
        private final float length;
        private final float headRadius;
        private final int emissionSeed;
        private final float emissionRate;
        private final int emissionGapThreshold;

        private Meteor(
                Vector2 position,
                Vector2 velocity,
                Vector2 direction,
                float length,
                float headRadius,
                int emissionSeed,
                float emissionRate,
                int emissionGapThreshold
        ) {
            this.position = position;
            this.velocity = velocity;
            this.direction = direction;
            this.length = length;
            this.headRadius = headRadius;
            this.emissionSeed = emissionSeed;
            this.emissionRate = emissionRate;
            this.emissionGapThreshold = emissionGapThreshold;
        }
    }
}
