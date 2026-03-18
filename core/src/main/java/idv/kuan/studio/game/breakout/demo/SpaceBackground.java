package idv.kuan.studio.game.breakout.demo;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public final class SpaceBackground {
    private static final Color BACKGROUND_TOP = Color.valueOf("091425");
    private static final Color BACKGROUND_BOTTOM = Color.valueOf("02050b");
    private static final int STAR_COUNT = 96;

    private final float worldWidth;
    private final float worldHeight;
    private final Array<Vector2> stars;
    private final Array<Float> starSizes;
    private final Array<Vector2> nebulas;
    private final Array<Float> nebulaSizes;

    public SpaceBackground(float worldWidth, float worldHeight) {
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        stars = new Array<>();
        starSizes = new Array<>();
        nebulas = new Array<>();
        nebulaSizes = new Array<>();
        initialize();
    }

    private void initialize() {
        for (int index = 0; index < STAR_COUNT; index++) {
            stars.add(new Vector2(MathUtils.random(worldWidth), MathUtils.random(worldHeight)));
            starSizes.add(MathUtils.random(1.5f, 4.5f));
        }

        for (int index = 0; index < 5; index++) {
            nebulas.add(new Vector2(
                    MathUtils.random(80f, worldWidth - 80f),
                    MathUtils.random(180f, worldHeight - 80f)
            ));
            nebulaSizes.add(MathUtils.random(90f, 180f));
        }
    }

    public void render(ShapeRenderer shapeRenderer) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.rect(0f, 0f, worldWidth, worldHeight,
                BACKGROUND_BOTTOM, BACKGROUND_BOTTOM, BACKGROUND_TOP, BACKGROUND_TOP);

        for (int index = 0; index < nebulas.size; index++) {
            Vector2 nebula = nebulas.get(index);
            float radius = nebulaSizes.get(index);
            shapeRenderer.setColor(0.24f, 0.32f + 0.05f * index, 0.55f + 0.05f * index, 0.13f);
            shapeRenderer.circle(nebula.x, nebula.y, radius);
        }

        for (int index = 0; index < stars.size; index++) {
            Vector2 star = stars.get(index);
            float size = starSizes.get(index);
            float alpha = 0.45f + (index % 5) * 0.08f;
            shapeRenderer.setColor(0.84f, 0.92f, 1f, alpha);
            shapeRenderer.circle(star.x, star.y, size);
        }
        shapeRenderer.end();
    }
}
