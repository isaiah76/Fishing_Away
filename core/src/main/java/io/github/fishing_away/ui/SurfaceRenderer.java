package io.github.fishing_away.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import io.github.fishing_away.AssetPaths;
import io.github.fishing_away.GameAssetManager;
import io.github.fishing_away.GameConstants;
import io.github.fishing_away.core.Biome;

public class SurfaceRenderer {
    private Texture boatMainTex;
    private Texture boatFrontTex;
    private Texture boatBackTex;
    private Texture waterTex;
    private Texture waterTopTex;
    private Texture krakenTex;
    private Texture surfaceBgTex;
    private Texture meatTex;
    private Animation<TextureRegion> idleAnimation;
    private Animation<TextureRegion> walkAnimation;
    private final BitmapFont uiFont;
    private final GameAssetManager assetManager;
    private static final float WATER_COVER_PADDING = 2f;
    private final GlyphLayout layout = new GlyphLayout();

    public SurfaceRenderer(GameAssetManager assetManager) {
        this.assetManager = assetManager;
        this.uiFont = assetManager.getFont(AssetPaths.FONT_BAIT_COUNT);
        boatMainTex = assetManager.getTexture(AssetPaths.BOAT_MAIN);
        boatFrontTex = assetManager.getTexture(AssetPaths.BOAT_FRONT);
        boatBackTex = assetManager.getTexture(AssetPaths.BOAT_BACK);
        meatTex = assetManager.getTexture(AssetPaths.MEAT);
        setupAnimations();
        setupFilters();
    }

    private void setupAnimations() {
        Array<TextureRegion> idleFrames = new Array<>();
        idleFrames.add(new TextureRegion(assetManager.getTexture(AssetPaths.PLAYER_IDLE_1)));
        idleFrames.add(new TextureRegion(assetManager.getTexture(AssetPaths.PLAYER_IDLE_2)));
        idleFrames.add(new TextureRegion(assetManager.getTexture(AssetPaths.PLAYER_IDLE_3)));
        idleFrames.add(new TextureRegion(assetManager.getTexture(AssetPaths.PLAYER_IDLE_4)));
        idleAnimation = new Animation<>(0.2f, idleFrames, Animation.PlayMode.LOOP);
        Array<TextureRegion> walkFrames = new Array<>();
        walkFrames.add(new TextureRegion(assetManager.getTexture(AssetPaths.PLAYER_WALK_1)));
        walkFrames.add(new TextureRegion(assetManager.getTexture(AssetPaths.PLAYER_WALK_2)));
        walkFrames.add(new TextureRegion(assetManager.getTexture(AssetPaths.PLAYER_WALK_3)));
        walkFrames.add(new TextureRegion(assetManager.getTexture(AssetPaths.PLAYER_WALK_4)));
        walkFrames.add(new TextureRegion(assetManager.getTexture(AssetPaths.PLAYER_WALK_5)));
        walkFrames.add(new TextureRegion(assetManager.getTexture(AssetPaths.PLAYER_WALK_6)));
        walkFrames.add(new TextureRegion(assetManager.getTexture(AssetPaths.PLAYER_WALK_7)));
        walkFrames.add(new TextureRegion(assetManager.getTexture(AssetPaths.PLAYER_WALK_8)));
        walkAnimation = new Animation<>(0.1f, walkFrames, Animation.PlayMode.LOOP);
    }

    public void setBiome(Biome biome) {
        waterTex = assetManager.getTexture(biome.waterFile);
        waterTopTex = assetManager.getTexture(biome.waterTopFile);
        surfaceBgTex = assetManager.getTexture(biome.surfaceBgFile);
        krakenTex = assetManager.getTexture(biome.creatureFile);
        setupFilters();
    }

    private void setupFilters() {
        safeSetFilter(boatMainTex, TextureFilter.Nearest);
        safeSetFilter(boatFrontTex, TextureFilter.Nearest);
        safeSetFilter(boatBackTex, TextureFilter.Nearest);
        safeSetFilter(krakenTex, TextureFilter.Nearest);
        safeSetFilter(surfaceBgTex, TextureFilter.Linear);
        safeSetFilter(waterTopTex, TextureFilter.Linear);
        safeSetFilter(meatTex, TextureFilter.Nearest);

        if (waterTex != null) {
            waterTex.setFilter(TextureFilter.Linear, TextureFilter.Linear);
            waterTex.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);
        }
    }

    private void safeSetFilter(Texture t, TextureFilter filter) {
        if (t != null) t.setFilter(filter, filter);
    }

    public void render(SpriteBatch batch, ShapeRenderer shape, OrthographicCamera camera,
                       float stateTime, Rectangle playerRect, boolean isWalking, boolean facingRight,
                       Rectangle boatMain, Rectangle boatFront, Rectangle boatBack,
                       Rectangle krakenBounds, boolean canFish, boolean canFeed,
                       float waterSubmergeFraction) {

        camera.update();
        batch.setProjectionMatrix(camera.combined);

        // Calculate view bounds to ensure background and water cover the whole visible area
        float camLeft = camera.position.x - camera.viewportWidth / 2f;
        float camBottom = camera.position.y - camera.viewportHeight / 2f;
        float camW = camera.viewportWidth;
        float camH = camera.viewportHeight;

        // --- Bobbing Animation Logic ---
        // Boat and Player Bobbing: Speed 2.2, Magnitude 4.5px
        float boatBobOffset = MathUtils.sin(stateTime * 2.2f) * 4.5f;

        // Creature Bobbing: Different speed (1.6) and phase (+2.0) for organic feel
        float creatureBobOffset = MathUtils.sin(stateTime * 1.6f + 2.0f) * 6.0f;

        batch.begin();
        // Pass camera to drawStaticLayer so it stays centered/aligned with the view
        drawStaticLayer(batch, surfaceBgTex, 0.00f, camera);
        batch.end();

        float waterSurfaceY = boatMain.y + boatMain.height * waterSubmergeFraction;
        float topTileH = (waterTopTex != null) ? waterTopTex.getHeight() : 0f;
        float topScale = (boatMain.height > 0f) ? (boatMain.height / 134f) : 1f;
        float topDrawH = topTileH * topScale;
        float topDrawY = waterSurfaceY - topDrawH * 0.5f;
        float waterBaseTopY = topDrawY + topDrawH + WATER_COVER_PADDING;

        // Update creature Y for rendering (this ensures it stays attached to water level + bob)
        if (krakenTex != null) {
            krakenBounds.y = waterSurfaceY - krakenBounds.height * waterSubmergeFraction;
        }

        shape.setProjectionMatrix(camera.combined);
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(new Color(0.06f, 0.35f, 0.55f, 1f));
        // Draw water rect filling from bottom of camera view up to the water surface line
        shape.rect(camLeft, camBottom - 1000f, camW, (waterBaseTopY - (camBottom - 1000f)));
        shape.end();

        batch.begin();
        float scrollY = stateTime * -0.12f;
        if (waterTex != null) {
            float u = 0f;
            float v = scrollY;
            float u2 = camW / (float) Math.max(1, waterTex.getWidth());
            float v2 = Math.max(0.001f, waterBaseTopY / (float) Math.max(1, waterTex.getHeight()));
            // Draw water texture covering the camera width
            batch.draw(waterTex, camLeft, camBottom - 1000f, camW, (waterBaseTopY - (camBottom - 1000f)), u, v, u2, v2);
        }

        // Draw boat parts with boatBobOffset
        drawBounds(batch, boatBackTex, boatBack, false, boatBobOffset);
        drawBounds(batch, boatMainTex, boatMain, false, boatBobOffset);

        // Draw creature with creatureBobOffset
        if (krakenTex != null) {
            batch.draw(krakenTex, Math.round(krakenBounds.x), Math.round(krakenBounds.y + creatureBobOffset), Math.round(krakenBounds.width), Math.round(krakenBounds.height));
        }

        // Draw Player with boatBobOffset (player stands on boat)
        Animation<TextureRegion> currentAnimation = isWalking ? walkAnimation : idleAnimation;
        if (currentAnimation != null) {
            TextureRegion currentFrame = currentAnimation.getKeyFrame(stateTime, true);
            drawRegionPreserveAspect(batch, currentFrame, playerRect, facingRight, boatBobOffset);
        }

        // Draw Boat Front with boatBobOffset
        drawBounds(batch, boatFrontTex, boatFront, false, boatBobOffset);
        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shape.setProjectionMatrix(camera.combined);
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0.06f, 0.35f, 0.55f, 0.4f);
        // Draw overlay across entire camera width
        shape.rect(camLeft, camBottom - 1000f, camW, (topDrawY + topDrawH * 0.3f) - (camBottom - 1000f));
        shape.end();

        batch.begin();
        if (waterTopTex != null) {
            float topU2 = camW / (float) Math.max(1, waterTopTex.getWidth());
            // Draw water top texture across camera width
            batch.draw(waterTopTex, camLeft, Math.round(topDrawY), camW, Math.round(topDrawH), 0f, 0f, topU2, 1f);
        }

        uiFont.setColor(Color.WHITE);
        // Draw UI text with bob offset so it sticks to the player
        if (canFish) {
            uiFont.draw(batch, "[E] Fish", playerRect.x - 20f, playerRect.y + playerRect.height + 30f + boatBobOffset);
        } else if (canFeed) {
            uiFont.draw(batch, "[E] Feed", playerRect.x - 20f, playerRect.y + playerRect.height + 30f + boatBobOffset);
        }

        batch.end();
    }

    public void renderMeat(SpriteBatch batch, Vector2 position, float rotation) {
        if (meatTex == null) return;

        batch.begin();
        float scale = 0.1f;
        float w = meatTex.getWidth() * scale;
        float h = meatTex.getHeight() * scale;

        batch.draw(meatTex,
            position.x - w/2, position.y - h/2,
            w/2, h/2,
            w, h,
            1f, 1f,
            rotation,
            0, 0, meatTex.getWidth(), meatTex.getHeight(),
            false, false);

        batch.end();
    }

    public void renderGoldPopup(SpriteBatch batch, int amount, float timer, Vector2 startPos) {
        // Duration of 1.5 seconds assumed
        float duration = 1.5f;
        if (timer >= duration) return;

        float progress = timer / duration;
        float offset = 120f * progress; // Moves up 120px over lifetime

        // Alpha fades out using squared easing
        float alpha = 1f - (progress * progress);
        alpha = MathUtils.clamp(alpha, 0f, 1f);

        // Use a gold-like color
        uiFont.setColor(1f, 0.85f, 0.2f, alpha);

        String text = "+" + amount;
        layout.setText(uiFont, text);

        // Center text on startPos X
        float drawX = startPos.x - layout.width / 2f;
        float drawY = startPos.y + offset;

        uiFont.draw(batch, text, drawX, drawY);

        // Reset color to white for other draw calls
        uiFont.setColor(Color.WHITE);
    }

    private void drawBounds(SpriteBatch batch, Texture tex, Rectangle b, boolean flipX, float offsetY) {
        if (tex != null) {
             batch.draw(tex, Math.round(b.x), Math.round(b.y + offsetY), Math.round(b.width), Math.round(b.height));
        }
    }

    private void drawStaticLayer(SpriteBatch batch, Texture tex, float verticalNudge, OrthographicCamera cam) {
        if (tex == null) return;
        float texW = tex.getWidth();
        float texH = tex.getHeight();
        if (texW <= 0f || texH <= 0f) return;

        float vpW = cam.viewportWidth;
        float vpH = cam.viewportHeight;

        float scale = Math.max(vpW / texW, vpH / texH) * 1.02f;
        float drawW = texW * scale;
        float drawH = texH * scale;

        // Draw centered on camera position to create a background that follows the view
        float drawX = cam.position.x - drawW * 0.5f;
        float drawY = cam.position.y - drawH * 0.5f - (verticalNudge * vpH);

        batch.draw(tex, drawX, drawY, Math.round(drawW), Math.round(drawH));
    }

    private void drawRegionPreserveAspect(SpriteBatch batch, TextureRegion region, Rectangle box, boolean facingRight, float offsetY) {
        if (region == null) return;
        float frameW = region.getRegionWidth();
        float frameH = region.getRegionHeight();
        if (frameW <= 0 || frameH <= 0) return;

        float targetH = box.height;
        float scale = targetH / frameH;
        float drawW = frameW * scale;
        float drawX = box.x + (box.width - drawW) / 2f;
        float drawY = box.y + offsetY;

        float rDrawW = Math.round(drawW);
        float rDrawX = Math.round(drawX);
        float rDrawY = Math.round(drawY);
        float rTargetH = Math.round(targetH);

        if (facingRight) {
            batch.draw(region, rDrawX, rDrawY, rDrawW, rTargetH);
        } else {
            batch.draw(region, rDrawX + rDrawW, rDrawY, -rDrawW, rTargetH);
        }
    }
}
