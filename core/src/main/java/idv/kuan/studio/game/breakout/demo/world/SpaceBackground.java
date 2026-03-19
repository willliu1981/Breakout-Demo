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
    private static final int STAR_COUNT = 112;
    private static final float STAR_MIN_ALPHA = 0f;
    private static final float STAR_MAX_ALPHA = 1f;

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
            float size = MathUtils.random(1.4f, 4.8f);
            float alpha = MathUtils.random(0.3f, 0.92f);
            boolean twinkles = MathUtils.randomBoolean(0.72f);
            float twinkleStrength = twinkles ? MathUtils.random(0.22f, 0.82f) : 0f;
            float twinkleSpeed = twinkles ? MathUtils.random(0.9f, 3.2f) : 0f;
            float twinklePhase = MathUtils.random(0f, MathUtils.PI2);
            stars.add(new Star(x, y, size, alpha, twinkleStrength, twinkleSpeed, twinklePhase));
        }

        float orbitCenterX = worldWidth * 0.5f;
        float orbitCenterY = worldHeight * 0.48f;
        planets.add(new Planet(orbitCenterX, orbitCenterY, worldWidth * 0.11f * planetScale, Color.valueOf("4d6cb5"), 0.92f,
                worldWidth * 0.38f, worldHeight * 0.34f, 20f * AppConfig.BACKGROUND_PLANET_ORBIT_SPEED_SCALE, 210f, 0.52f));
        planets.add(new Planet(orbitCenterX, orbitCenterY, worldWidth * 0.14f * planetScale, Color.valueOf("6b5ab4"), 0.82f,
                worldWidth * 0.36f, worldHeight * 0.3f, 14f * AppConfig.BACKGROUND_PLANET_ORBIT_SPEED_SCALE, 28f, 0.5f));

        nextMeteorSpawnDelay = randomMeteorSpawnDelay();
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
        shapeRenderer.rect(0f, worldHeight * 0.2f, worldWidth, worldHeight * 0.45f);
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
        Planet first = planets.get(0);
        Planet second = planets.get(1);
        float firstDepth = getPlanetDepth(first);
        float secondDepth = getPlanetDepth(second);
        if (firstDepth <= secondDepth) {
            renderPlanet(shapeRenderer, first);
            renderPlanet(shapeRenderer, second);
            return;
        }
        renderPlanet(shapeRenderer, second);
        renderPlanet(shapeRenderer, first);
    }

    private float getPlanetDepth(Planet planet) {
        return MathUtils.sin(getPlanetAngleRadians(planet));
    }

    private float getPlanetAngleRadians(Planet planet) {
        float angleDegrees = elapsedTime * planet.orbitSpeedDegrees + planet.orbitPhaseDegrees;
        return angleDegrees * MathUtils.degreesToRadians;
    }

    private void renderPlanet(ShapeRenderer shapeRenderer, Planet planet) {
        Vector2 center = getPlanetPosition(planet);
        float depth = getPlanetDepth(planet);
        float nearFactor = 0.5f + 0.5f * depth;
        float bodyRadius = planet.radius * (AppConfig.BACKGROUND_PLANET_FRONT_SCALE_MIN
                + AppConfig.BACKGROUND_PLANET_FRONT_SCALE_RANGE * nearFactor);
        float coreRadius = bodyRadius * planet.coreSize;
        shapeRenderer.setColor(planet.color.r * 0.28f, planet.color.g * 0.34f, planet.color.b * 0.5f, 0.1f + 0.08f * nearFactor);
        shapeRenderer.circle(center.x, center.y, bodyRadius * 1.42f);
        shapeRenderer.setColor(planet.color.r * 0.74f, planet.color.g * 0.82f, planet.color.b * 1.04f, planet.alpha * 0.96f);
        shapeRenderer.circle(center.x, center.y, bodyRadius);
        shapeRenderer.setColor(planet.color.r, planet.color.g, planet.color.b, planet.alpha);
        shapeRenderer.circle(center.x, center.y, bodyRadius * 0.76f);
        shapeRenderer.setColor(1f, 1f, 1f, 0.94f);
        shapeRenderer.circle(center.x - bodyRadius * 0.22f, center.y + bodyRadius * 0.18f, coreRadius);
    }

    private Vector2 getPlanetPosition(Planet planet) {
        float radians = getPlanetAngleRadians(planet);
        float x = planet.orbitCenterX + MathUtils.cos(radians) * planet.orbitRadiusX;
        float y = planet.orbitCenterY + MathUtils.sin(radians) * planet.orbitRadiusY;
        tmpPosition.set(x, y);
        return tmpPosition;
    }

    private void renderMeteors(ShapeRenderer shapeRenderer) {
        if (!showMeteors) {
            return;
        }
        for (Meteor meteor : meteors) {
            float tailStepX = meteor.direction.x * meteor.length;
            float tailStepY = meteor.direction.y * meteor.length;
            int segments = 6;
            for (int index = segments; index >= 1; index--) {
                float progress = index / (float) segments;
                float x = meteor.position.x - tailStepX * progress;
                float y = meteor.position.y - tailStepY * progress;
                float radius = meteor.headRadius * progress;
                float alpha = 0.06f + 0.16f * progress;
                shapeRenderer.setColor(0.82f, 0.92f, 1f, alpha);
                shapeRenderer.circle(x, y, radius);
            }
            shapeRenderer.setColor(0.92f, 0.97f, 1f, 0.95f);
            shapeRenderer.circle(meteor.position.x, meteor.position.y, meteor.headRadius);
        }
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
        return new Meteor(new Vector2(startX, startY), new Vector2(direction).scl(speed), direction, length, headRadius);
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

    private static final class Meteor {
        private final Vector2 position;
        private final Vector2 velocity;
        private final Vector2 direction;
        private final float length;
        private final float headRadius;

        private Meteor(Vector2 position, Vector2 velocity, Vector2 direction, float length, float headRadius) {
            this.position = position;
            this.velocity = velocity;
            this.direction = direction;
            this.length = length;
            this.headRadius = headRadius;
        }
    }
}

