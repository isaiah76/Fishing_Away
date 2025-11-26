package io.github.fishing_away.particles;

import com.badlogic.gdx.math.MathUtils;
import io.github.fishing_away.GameConstants;

public class PullParticle extends Particle {
    public void init(float x, float y, float vx, float vy, float size, float lifetime) {
        float fadeIn = Math.max(0.01f, GameConstants.PULL_PARTICLE_MIN_SIZE * 0.005f);
        float fadeOut = Math.max(0.01f, lifetime * 0.25f);
        super.init(x, y, vx, vy, size, lifetime, fadeIn, fadeOut);
    }

    @Override
    public void update(float dt) {
        super.update(dt);
        x += vx * dt;
        y += vy * dt;
        x += MathUtils.sin((lifetime - remaining) * 10f) * (size * 0.0025f);
    }
}
