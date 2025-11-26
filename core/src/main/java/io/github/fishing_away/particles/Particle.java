package io.github.fishing_away.particles;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Pool;

public class Particle implements Pool.Poolable {
    public float x, y;
    public float vx, vy;
    public float size;
    public float remaining;
    public float lifetime;
    public float alpha = 1f;
    public float fadeIn = 0.1f;
    public float fadeOut = 0.1f;
    public float age = 0f;
    public int frameIndex = 0;

    public void init(float x, float y, float vx, float vy, float size, float lifetime, float fadeIn, float fadeOut) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.size = size;
        this.lifetime = lifetime;
        this.remaining = lifetime;
        this.age = 0f;
        this.alpha = 0f;
        this.fadeIn = Math.max(0.01f, fadeIn);
        this.fadeOut = Math.max(0.01f, fadeOut);
        this.frameIndex = 0;
    }

    public void update(float dt) {
        age += dt;
        remaining -= dt;

        if (age < fadeIn) {
            alpha = MathUtils.clamp(age / fadeIn, 0f, 1f);
        } else if (remaining < fadeOut) {
            alpha = MathUtils.clamp(remaining / fadeOut, 0f, 1f);
        } else {
            alpha = 1f;
        }
    }

    @Override
    public void reset() {
        x = y = vx = vy = size = remaining = lifetime = age = 0f;
        alpha = 1f;
        fadeIn = fadeOut = 0.1f;
        frameIndex = 0;
    }
}
