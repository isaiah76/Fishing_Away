package io.github.fishing_away.core;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Pool;
import io.github.fishing_away.GameConstants;
import io.github.fishing_away.fish.Fish;

public class Hook {
    private Texture hookTex;
    private Texture ropeTex;
    private final TextureRegion ropeRegion;
    private float y;
    private float width;
    private float height;
    private float depthLimit;
    private float prevHookY;
    private float lastHookVel;
    private boolean pullingToTop = false;
    private float pullCooldownTimer = 0f;
    private float reelSpeed = 1500f;
    private final Array<Fish> attachedFishes;
    private float catchPauseTimer = 0f;
    private float catchAnimTimer = 0f;
    private Pool<Fish> fishPoolRef;
    private int maxAttachedFish;
    private int storedFishCount = 0;
    private Runnable onBagFullCallback;
    private Sound soundCaught;
    private Sound soundReel;
    private Sound soundReelBubbles;

    public Hook(Texture hookTex, Texture ropeTex, Sound soundCaught, Sound soundReel, Sound soundReelBubbles) {
        this.attachedFishes = new Array<>();
        this.ropeRegion = new TextureRegion();
        this.hookTex = hookTex;
        this.ropeTex = ropeTex;
        this.soundCaught = soundCaught;
        this.soundReel = soundReel;
        this.soundReelBubbles = soundReelBubbles;
        this.maxAttachedFish = GameConstants.MAX_ATTACHED_FISH;

        if (hookTex != null) {
            this.width = hookTex.getWidth() * GameConstants.HOOK_SCALE;
            this.height = hookTex.getHeight() * GameConstants.HOOK_SCALE;
        }

        if (ropeTex != null) {
            ropeTex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            ropeTex.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);
            ropeRegion.setTexture(ropeTex);
        }

        this.depthLimit = GameConstants.WORLD_BOTTOM + GameConstants.NO_SPAWN_BOTTOM + 20f;
        setInitialPosition(GameConstants.VIRTUAL_HEIGHT);
    }

    public void setFishPool(Pool<Fish> fishPool) {
        this.fishPoolRef = fishPool;
    }

    public void setInitialPosition(float virtualHeight) {
        float worldTop = virtualHeight;
        float maxAllowedBottom = worldTop - this.height;
        this.depthLimit = MathUtils.clamp(this.depthLimit, GameConstants.WORLD_BOTTOM, maxAllowedBottom);
        this.y = worldTop - this.height;
        this.prevHookY = this.y;
    }

    public void setMaxAttachedFish(int newMax) {
        this.maxAttachedFish = newMax;
    }

    public void setStoredFishCount(int count) {
        this.storedFishCount = count;
    }

    public void setBagFullCallback(Runnable callback) {
        this.onBagFullCallback = callback;
    }

    public void update(float dt, float virtualHeight) {
        if (catchAnimTimer > 0) {
            catchAnimTimer -= dt;
        }
        if (pullingToTop) {
            float topLimit = virtualHeight - height;
            y += reelSpeed * dt;
            if (y >= topLimit) {
                y = topLimit;
                pullingToTop = false;
            }
            return;
        }

        if (catchPauseTimer > 0) {
            catchPauseTimer -= dt;
            prevHookY = y;
        }
    }

    public void move(float deltaY, float virtualHeight) {
        if (pullingToTop || catchPauseTimer > 0) return;
        this.y += deltaY;
        clampPosition(virtualHeight);
    }

    private void clampPosition(float virtualHeight) {
        float topLimit = virtualHeight - height;
        float bottomLimit = Math.max(GameConstants.WORLD_BOTTOM, depthLimit);
        this.y = MathUtils.clamp(this.y, bottomLimit, topLimit);
    }

    public void startPull() {
        if (pullCooldownTimer > 0f || pullingToTop) return;

        pullingToTop = true;
        pullCooldownTimer = 3f;

        if (soundReel != null) {
            soundReel.play(0.9f);
        }
        if (soundReelBubbles != null) {
            soundReelBubbles.play(0.4f);
        }
    }

    public void updateCooldown(float dt) {
        if (pullCooldownTimer > 0f) {
            pullCooldownTimer -= dt;
        }
    }

    public void triggerCatchFeedback() {
        catchPauseTimer = 0.5f;
        catchAnimTimer = 1.5f;
        if (soundCaught != null) {
            soundCaught.play(0.8f);
        }
    }

    public boolean attachFish(Fish fish) {
        if (this.pullingToTop) return false;
        if (this.storedFishCount + attachedFishes.size < this.maxAttachedFish) {
            fish.onAttach();
            attachedFishes.add(fish);
            return true;
        } else {
            if (this.onBagFullCallback != null) {
                this.onBagFullCallback.run();
            }
            return false;
        }
    }

    public void updateAttachedFishes(float dt, float anchorX) {
        float anchorY = this.y + this.height * 0.5f;
        for (int i = attachedFishes.size - 1; i >= 0; i--) {
            Fish af = attachedFishes.get(i);
            if (catchPauseTimer <= 0 || pullingToTop) {
                af.updateAttached(dt, anchorX, anchorY);
            }
        }
    }

    public void draw(SpriteBatch batch, float cameraX, float cameraTopY) {
        if (hookTex != null) {
            batch.draw(hookTex, cameraX - width / 2f, y, width, height);
        }

        if (ropeTex != null) {
            float ropeBottomY = y + height;
            float length = Math.max(0f, cameraTopY - ropeBottomY);

            if (length > 0.5f) {
                float repeatV = length / (float) ropeTex.getHeight();
                ropeRegion.setRegion(0f, 0f, 1f, repeatV);
                batch.draw(ropeRegion, cameraX - 6f * 0.5f, ropeBottomY, 6f, length);
            }
        }

        for (Fish f : attachedFishes) {
            f.drawAttached(batch);
        }
    }

    public void dispose() {
        hookTex = null;
        ropeTex = null;
        soundCaught = null;
        soundReel = null;
        soundReelBubbles = null;
    }

    public float getY() {
        return y;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public float getDepthLimit() {
        return depthLimit;
    }

    public boolean isPulling() {
        return pullingToTop;
    }

    public boolean isCooldown() {
        return pullCooldownTimer > 0f;
    }

    public Rectangle getBounds(float cameraX) {
        return new Rectangle(cameraX - width / 2f, y, width, height);
    }

    public float getVelocity(float dt) {
        if (dt > 0f && catchPauseTimer <= 0) {
            lastHookVel = (y - prevHookY) / dt;
        } else {
            lastHookVel = 0f;
        }
        prevHookY = y;
        return lastHookVel;
    }

    public float getLastHookVel() {
        return lastHookVel;
    }

    public float getCatchPauseTimer() {
        return catchPauseTimer;
    }

    public float getCatchAnimTimer() {
        return catchAnimTimer;
    }

    public int getAttachedFishCount() {
        return attachedFishes.size;
    }

    public int getMaxAttachedFish() {
        return this.maxAttachedFish;
    }

    public void clearAttachedFishes() {
        fishPoolRef.freeAll(attachedFishes);
        attachedFishes.clear();
    }
}
