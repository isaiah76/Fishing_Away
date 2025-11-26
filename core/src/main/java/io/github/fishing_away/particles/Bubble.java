package io.github.fishing_away.particles;

import com.badlogic.gdx.math.MathUtils;

public class Bubble extends Particle {
    public void init(float x, float y, float vx, float vy, float size, float lifetime, float fadeIn, float fadeOut) {
        super.init(x, y, vx, vy, size, lifetime, fadeIn, fadeOut);
    }

    @Override
    public void update(float dt) {
        super.update(dt);
        x += vx * dt;
        y += vy * dt;
        x += MathUtils.sin(age * 3.7f) * (size * 0.0025f);
    }
}
