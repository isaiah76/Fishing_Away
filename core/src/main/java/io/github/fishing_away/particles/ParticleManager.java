package io.github.fishing_away.particles;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Pool;
import io.github.fishing_away.GameConstants;
import io.github.fishing_away.core.Biome;

public class ParticleManager {
    public static class ParticleManagerAssets {
        public final Texture bubbleSheet;
        public final Texture bubbleSheet2;
        public final Texture bubbleSheet3;
        public final Texture pullBubbleSheet;

        public ParticleManagerAssets(Texture bubbleSheet, Texture bubbleSheet2, Texture bubbleSheet3, Texture pullBubbleSheet) {
            this.bubbleSheet = bubbleSheet;
            this.bubbleSheet2 = bubbleSheet2;
            this.bubbleSheet3 = bubbleSheet3;
            this.pullBubbleSheet = pullBubbleSheet;
        }
    }

    private Texture bubbleSheet;
    private TextureRegion[] bubbleFrames;
    private boolean bubblesAvailable = false;
    private final Array<Bubble> bubbles;
    private final Pool<Bubble> bubblePool;
    private float bubbleSpawnAccumulator = 0f;
    private Texture pullBubbleSheet;
    private TextureRegion[] pullFrames;
    private boolean pullBubblesAvailable = false;
    private final Array<PullParticle> pullParticles;
    private final Pool<PullParticle> pullParticlePool;
    private float pullSpawnAccumulator = 0f;
    private final ParticleManagerAssets assets;

    public ParticleManager(ParticleManagerAssets assets) {
        this.assets = assets;
        this.bubbles = new Array<>();
        this.bubblePool = new Pool<>() {
            @Override
            protected Bubble newObject() {
                return new Bubble();
            }
        };
        this.pullParticles = new Array<>();
        this.pullParticlePool = new Pool<>() {
            @Override
            protected PullParticle newObject() {
                return new PullParticle();
            }
        };
    }

    public void loadAmbientAssets(Biome biome) {
        clearAmbientBubbles();
        bubbleFrames = null;
        bubblesAvailable = false;

        if (biome == Biome.BLUELAGOON) {
            this.bubbleSheet = assets.bubbleSheet;
        } else if (biome == Biome.CORALREEF) {
            this.bubbleSheet = assets.bubbleSheet2;
        } else if (biome == Biome.KELPFOREST) {
            this.bubbleSheet = assets.bubbleSheet3;
        } else {
            this.bubbleSheet = assets.bubbleSheet;
        }
        bubbleFrames = splitSheet(bubbleSheet);
        bubblesAvailable = bubbleFrames.length > 0;
    }

    public void loadPullAssets() {
        if (pullBubblesAvailable) return;
        this.pullBubbleSheet = assets.pullBubbleSheet;
        pullFrames = splitSheet(pullBubbleSheet);
        pullBubblesAvailable = pullFrames.length > 0;
    }

    private TextureRegion[] splitSheet(Texture sheet) {
        TextureRegion[][] tmp = TextureRegion.split(sheet, GameConstants.BUBBLE_FRAME_W, GameConstants.BUBBLE_FRAME_H);
        int rows = tmp.length;
        int cols = tmp[0].length;
        TextureRegion[] frames = new TextureRegion[rows * cols];
        int idx = 0;
        for (TextureRegion[] textureRegions : tmp) {
            for (int c = 0; c < cols; c++) {
                frames[idx++] = textureRegions[c];
            }
        }
        return frames;
    }


    public void update(float dt, OrthographicCamera camera, float biasDown, float speedFactor) {
        if (!bubblesAvailable) return;

        float spawnMultiplier = MathUtils.clamp(GameConstants.BUBBLE_AMBIENT_FACTOR + speedFactor * (1f - GameConstants.BUBBLE_AMBIENT_FACTOR), 0f, 1.5f);
        bubbleSpawnAccumulator += dt * GameConstants.BUBBLE_SPAWN_RATE * spawnMultiplier;
        int toSpawn = (int) bubbleSpawnAccumulator;
        if (toSpawn > 0) bubbleSpawnAccumulator -= toSpawn;

        float camBottom = camera.position.y - GameConstants.VIRTUAL_HEIGHT / 2f + 8f;
        float camTop = camera.position.y + GameConstants.VIRTUAL_HEIGHT / 2f - 8f;

        for (int i = 0; i < toSpawn && bubbles.size < GameConstants.MAX_BUBBLES; i++) {
            float x = camera.position.x - GameConstants.VIRTUAL_WIDTH / 2f + 16f + MathUtils.random() * (GameConstants.VIRTUAL_WIDTH - 32f);
            float y = MathUtils.random(camBottom, camTop);

            Bubble p = bubblePool.obtain();
            float s = MathUtils.random(GameConstants.BUBBLE_MIN_SIZE, GameConstants.BUBBLE_MAX_SIZE);
            float vy = MathUtils.random(GameConstants.BUBBLE_MIN_SPEED, GameConstants.BUBBLE_MAX_SPEED);
            float vx = MathUtils.random(-12f, 12f);

            p.init(x, y, vx, vy, s, GameConstants.BUBBLE_LIFETIME, GameConstants.BUBBLE_FADE_IN, GameConstants.BUBBLE_FADE_OUT);
            p.frameIndex = MathUtils.random(0, bubbleFrames.length - 1);
            bubbles.add(p);
        }

        float camTopFar = camera.position.y + GameConstants.VIRTUAL_HEIGHT + 80f;
        float fadeOutBoostFactor = biasDown * 0.2f;
        float safeLeft = camera.position.x - GameConstants.VIRTUAL_WIDTH * 0.6f - 48f;
        float safeRight = camera.position.x + GameConstants.VIRTUAL_WIDTH * 0.6f + 48f;

        for (int i = bubbles.size - 1; i >= 0; i--) {
            Bubble p = bubbles.get(i);

            if (fadeOutBoostFactor > 0f) {
                p.remaining -= dt * fadeOutBoostFactor;
                p.vy *= 1f - (0.08f * fadeOutBoostFactor);
            }
            p.update(dt);

            if (p.remaining <= 0f
                || p.y - p.size > camTopFar
                || p.x + p.size < safeLeft
                || p.x - p.size > safeRight
                || p.y + p.size < GameConstants.WORLD_BOTTOM - 120f) {
                bubbles.removeIndex(i);
                bubblePool.free(p);
            }
        }

        updatePullParticles(dt);
    }

    private void updatePullParticles(float dt) {
        for (int i = pullParticles.size - 1; i >= 0; i--) {
            PullParticle p = pullParticles.get(i);
            p.update(dt);
            if (p.remaining <= 0f) {
                pullParticles.removeIndex(i);
                pullParticlePool.free(p);
            }
        }
    }

    public void spawnPullParticles(float dt, float hookX, float hookY, float hookHeight) {
        pullSpawnAccumulator += dt * 48f;
        int toSpawn = (int) pullSpawnAccumulator;
        if (toSpawn > 0) pullSpawnAccumulator -= toSpawn;

        float spawnXMin = hookX - hookHeight * 0.25f;
        float spawnXMax = hookX + hookHeight * 0.25f;
        float spawnYBase = hookY + hookHeight * 0.5f;

        for (int i = 0; i < toSpawn; i++) {
            PullParticle p = pullParticlePool.obtain();
            float s = MathUtils.random(GameConstants.PULL_PARTICLE_MIN_SIZE, GameConstants.PULL_PARTICLE_MAX_SIZE);
            float life = MathUtils.random(GameConstants.PULL_PARTICLE_MIN_LIFE, GameConstants.PULL_PARTICLE_MAX_LIFE);
            p.init(MathUtils.random(spawnXMin, spawnXMax), spawnYBase + MathUtils.random(-6f, 6f),
                MathUtils.random(-12f, 12f), MathUtils.random(40f, 140f), s, life);

            if (pullBubblesAvailable && pullFrames != null && pullFrames.length > 0) {
                p.frameIndex = MathUtils.random(0, pullFrames.length - 1);
            }
            pullParticles.add(p);
        }
    }

    public void draw(SpriteBatch batch) {
        if (bubblesAvailable && bubbleFrames != null) {
            for (Bubble p : bubbles) {
                batch.setColor(1f, 1f, 1f, p.alpha);
                float half = p.size * 0.5f;
                TextureRegion reg = bubbleFrames[p.frameIndex % bubbleFrames.length];
                batch.draw(reg, p.x - half, p.y - half, p.size, p.size);
            }
            batch.setColor(1f, 1f, 1f, 1f);
        }

        if (pullBubblesAvailable && pullFrames != null && pullFrames.length > 0) {
            for (PullParticle p : pullParticles) {
                TextureRegion reg = pullFrames[MathUtils.clamp(p.frameIndex, 0, pullFrames.length - 1)];
                batch.setColor(1f, 1f, 1f, p.alpha);
                float half = p.size * 0.5f;
                batch.draw(reg, p.x - half, p.y - half, p.size, p.size);
            }
            batch.setColor(1f, 1f, 1f, 1f);
        }
    }

    public void prepopulateBubbles(int count, OrthographicCamera camera) {
        if (!bubblesAvailable) return;

        float camBottom = camera.position.y - GameConstants.VIRTUAL_HEIGHT / 2f + 8f;
        float camTop = camera.position.y + GameConstants.VIRTUAL_HEIGHT / 2f - 8f;

        for (int i = 0; i < count && bubbles.size < GameConstants.MAX_BUBBLES; i++) {
            float x = camera.position.x - GameConstants.VIRTUAL_WIDTH / 2f + 16f + MathUtils.random() * (GameConstants.VIRTUAL_WIDTH - 32f);
            float y = MathUtils.random(camBottom, camTop);

            Bubble p = bubblePool.obtain();
            float s = MathUtils.random(GameConstants.BUBBLE_MIN_SIZE, GameConstants.BUBBLE_MAX_SIZE);
            float vy = MathUtils.random(GameConstants.BUBBLE_MIN_SPEED, GameConstants.BUBBLE_MAX_SPEED);
            float vx = MathUtils.random(-12f, 12f);

            p.init(x, y, vx, vy, s, GameConstants.BUBBLE_LIFETIME, GameConstants.BUBBLE_FADE_IN, GameConstants.BUBBLE_FADE_OUT);

            float age = MathUtils.random(p.fadeIn, p.lifetime - p.fadeOut);
            age = MathUtils.clamp(age, 0f, p.lifetime - 0.01f);
            p.age = age;
            p.remaining = p.lifetime - age;
            p.update(0);
            p.frameIndex = MathUtils.random(0, bubbleFrames.length - 1);
            bubbles.add(p);
        }
    }

    public void clearAmbientBubbles() {
        bubblePool.freeAll(bubbles);
        bubbles.clear();
        bubblePool.clear();
        bubbleSpawnAccumulator = 0f;
    }

    public void clearAllParticles() {
        clearAmbientBubbles();
        pullParticlePool.freeAll(pullParticles);
        pullParticles.clear();
        pullParticlePool.clear();
    }

    public void dispose() {
        clearAllParticles();
        bubbleSheet = null;
        pullBubbleSheet = null;
    }

    public Array<Bubble> getAmbientBubbles() {
        return bubbles;
    }

    public Array<PullParticle> getPullParticles() {
        return pullParticles;
    }
}
