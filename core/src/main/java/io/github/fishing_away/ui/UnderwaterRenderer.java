package io.github.fishing_away.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import io.github.fishing_away.GameConstants;
import io.github.fishing_away.core.Hook;
import io.github.fishing_away.core.World;
import io.github.fishing_away.fish.FishManager;
import io.github.fishing_away.particles.ParticleManager;

public class UnderwaterRenderer {
    private BitmapFont catchFont;
    private final GlyphLayout glyphLayout = new GlyphLayout();
    private static final String CATCH_TEXT = "Fish Caught!";

    public UnderwaterRenderer(BitmapFont catchFont) {
        this.catchFont = catchFont;
    }

    public void renderWorld(SpriteBatch batch, World world, Hook hook, FishManager fishManager, ParticleManager particleManager) {
        OrthographicCamera camera = world.getCamera();
        float camTop = camera.position.y + world.getVirtualHeight() / 2f;

        particleManager.draw(batch);
        fishManager.draw(batch);
        hook.draw(batch, camera.position.x, camTop);
        drawCatchFeedback(batch, hook, camera.position.x);
        world.drawSand(batch);
    }

    private void drawCatchFeedback(SpriteBatch batch, Hook hook, float hookX) {
        if (catchFont == null) return;

        float animTimer = hook.getCatchAnimTimer();
        if (animTimer <= 0) return;

        float duration = 1.5f;
        float progress = (duration - animTimer) / duration;

        float alpha = 1.0f;
        float yOffset = 0;

        if (progress < 0.2f) {
            alpha = progress / 0.2f;
        } else if (progress > 0.8f) {
            float fadeOutProgress = (progress - 0.8f) / 0.2f;
            alpha = 1.0f - fadeOutProgress;
            yOffset = fadeOutProgress * 80f;
        }
        alpha = MathUtils.clamp(alpha, 0f, 1f);

        Color c = catchFont.getColor();
        catchFont.setColor(c.r, c.g, c.b, alpha);

        float originalScaleX = catchFont.getData().scaleX;
        float originalScaleY = catchFont.getData().scaleY;
        catchFont.getData().setScale(0.8f);

        glyphLayout.setText(catchFont, CATCH_TEXT);
        float textX = hookX - glyphLayout.width / 2f;
        float textY = hook.getY() + hook.getHeight() + 80f + yOffset;

        catchFont.draw(batch, glyphLayout, textX, textY);

        catchFont.getData().setScale(originalScaleX, originalScaleY);
        catchFont.setColor(c.r, c.g, c.b, 1f);
    }

    public void renderFog(ShapeRenderer shape, World world) {
        OrthographicCamera camera = world.getCamera();
        float camLeft = camera.position.x - world.getVirtualWidth() / 2f;
        float camRight = camera.position.x + world.getVirtualWidth() / 2f;
        float camBottom = camera.position.y - world.getVirtualHeight() / 2f;
        float camTop = camera.position.y + world.getVirtualHeight() / 2f;

        float viewHeight = camTop - camBottom;
        float viewWidth = camRight - camLeft;

        for (int i = 0; i < GameConstants.FOG_SLICES; i++) {
            float sliceBottom = camBottom + (i * viewHeight / GameConstants.FOG_SLICES);
            float sliceTop = camBottom + ((i + 1) * viewHeight / GameConstants.FOG_SLICES);
            float mid = (sliceBottom + sliceTop) * 0.5f;

            float totalDepth = GameConstants.WORLD_TOP - GameConstants.WORLD_BOTTOM;
            float depth = MathUtils.clamp(GameConstants.WORLD_TOP - mid, 0f, totalDepth);
            float frac = MathUtils.clamp(depth / GameConstants.FOG_DEPTH_CLAMP, 0f, 1f);
            float curved = (float) Math.pow(frac, GameConstants.FOG_CURVE_EXP);
            float sliceAlpha = GameConstants.FOG_MIN_ALPHA + curved * (GameConstants.FOG_MAX_ALPHA - GameConstants.FOG_MIN_ALPHA);

            if (sliceAlpha > 0f) {
                shape.setColor(0f, 0.06f, 0.12f, sliceAlpha);
                shape.rect(camLeft, sliceBottom, viewWidth, sliceTop - sliceBottom);
            }
        }
    }

    public void renderWaterOverlay(SpriteBatch batch, World world) {
        world.drawWaterOverlay(batch);
    }

    public void renderUI(SpriteBatch batch, UnderwaterUI underwaterUI, float hookY, float hookDepthLimit) {
         underwaterUI.draw(batch, hookY, hookDepthLimit);
    }

    public void dispose() {
        catchFont = null;
    }
}
