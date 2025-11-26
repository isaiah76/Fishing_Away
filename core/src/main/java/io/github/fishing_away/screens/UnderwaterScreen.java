package io.github.fishing_away.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import io.github.fishing_away.GameAssetManager;
import io.github.fishing_away.AssetPaths;
import io.github.fishing_away.Main;
import io.github.fishing_away.GameConstants;
import io.github.fishing_away.core.Biome;
import io.github.fishing_away.core.Hook;
import io.github.fishing_away.core.World;
import io.github.fishing_away.fish.FishManager;
import io.github.fishing_away.particles.ParticleManager;
import io.github.fishing_away.ui.UnderwaterRenderer;
import io.github.fishing_away.ui.UnderwaterUI;
import static io.github.fishing_away.GameConstants.VIRTUAL_HEIGHT;

public class UnderwaterScreen implements Screen {
    private final Main game;
    private final SpriteBatch batch;
    private final ShapeRenderer shape;
    private final GameAssetManager assetManager;
    private final Vector3 tmpVec = new Vector3();
    private final Vector3 uiTouchVec = new Vector3();
    private boolean lastPrimaryTouch = false;
    private boolean reelTouchActive = false;
    private boolean settingsTouchActive = false;
    private float cameraCurrentLookahead = 0f;
    private boolean isGamePaused = false;
    private boolean wasPulling = false;
    private Music currentBiomeMusic;
    private Sound ambientSound;
    private long ambientSoundId = -1;
    private Sound hookMoveSound;
    private long hookMoveSoundId = -1;
    World world;
    Hook hook;
    FishManager fishManager;
    ParticleManager particleManager;
    UnderwaterUI underwaterUI;
    UnderwaterRenderer gameRenderer;

    // Transition variables
    private float transitionAlpha = 1f;
    private boolean isFadingOut = false;
    private Screen pendingScreen = null;

    public UnderwaterScreen(Main game) {
        this.game = game;
        this.batch = game.batch;
        this.shape = game.shape;
        this.assetManager = game.assetManager;
    }

    @Override
    public void show() {
        // Reset transition state
        transitionAlpha = 1f;
        isFadingOut = false;
        pendingScreen = null;

        world = new World();
        hook = new Hook(
            assetManager.getTexture(AssetPaths.HOOK),
            assetManager.getTexture(AssetPaths.ROPE),
            assetManager.getSound(AssetPaths.SOUND_CAUGHT),
            assetManager.getSound(AssetPaths.SOUND_REEL),
            assetManager.getSound(AssetPaths.SOUND_REEL_BUBBLES)
        );

        hook.setMaxAttachedFish(game.player.getBagCapacity());
        hook.setStoredFishCount(game.player.getFishCount());

        fishManager = new FishManager();

        ParticleManager.ParticleManagerAssets particleAssets = new ParticleManager.ParticleManagerAssets(
            assetManager.getTexture(AssetPaths.BUBBLES_1),
            assetManager.getTexture(AssetPaths.BUBBLES_2),
            assetManager.getTexture(AssetPaths.BUBBLES_3),
            assetManager.getTexture(AssetPaths.BUBBLES_4_PULL)
        );
        particleManager = new ParticleManager(particleAssets);

        UnderwaterUI.GameUIAssets uiAssets = new UnderwaterUI.GameUIAssets(
            assetManager.getTexture(AssetPaths.HOOK_PRESSED),
            assetManager.getTexture(AssetPaths.HOOK_UNPRESSED),
            assetManager.getTexture(AssetPaths.SETTINGS_PRESSED),
            assetManager.getTexture(AssetPaths.SETTINGS_UNPRESSED),
            assetManager.getTexture(AssetPaths.SETTINGS_PANEL),
            assetManager.getTexture(AssetPaths.DEPTH_FRAME),
            assetManager.getTexture(AssetPaths.DEPTH_INDICATOR),
            new Texture[]{
                assetManager.getTexture(AssetPaths.BAIT_1),
                assetManager.getTexture(AssetPaths.BAIT_2),
                assetManager.getTexture(AssetPaths.BAIT_3)
            },
            assetManager.getTexture(AssetPaths.FISH_ICON),
            assetManager.getFont(AssetPaths.FONT_BAIT_COUNT),
            assetManager.getFont(AssetPaths.FONT_DEPTH_LEVEL),
            assetManager.getFont(AssetPaths.FONT_ERROR_MESSAGE),
            assetManager.getSound(AssetPaths.SOUND_CANCELLED)
        );

        int[] playerBait = game.player.getBaitAmounts();
        underwaterUI = new UnderwaterUI(world.getUiCamera(), uiAssets, playerBait);
        hook.setBagFullCallback(() -> underwaterUI.triggerBagFull());

        gameRenderer = new UnderwaterRenderer(
            assetManager.getFont(AssetPaths.FONT_CATCH_FEEDBACK)
        );

        hook.setFishPool(fishManager.getFishPool());
        particleManager.loadPullAssets();

        underwaterUI.initLayout(world.getVirtualWidth(), world.getVirtualHeight());
        hook.setInitialPosition(world.getVirtualHeight());

        Biome targetBiome = Biome.getSafeBiome();
        setBiome(targetBiome);

        ambientSound = assetManager.getSound(AssetPaths.SOUND_AMBIENT);
        ambientSoundId = ambientSound.loop(0.3f);
        hookMoveSound = assetManager.getSound(AssetPaths.SOUND_HOOK_MOVE);
    }

    public void setBiome(Biome biome) {
        Biome.setBiome(biome);

        fishManager.clearFishAndPool();
        particleManager.clearAmbientBubbles();
        hook.clearAttachedFishes();

        world.setBiome(
            biome,
            assetManager.getTexture(biome.waterFile),
            assetManager.getTexture(biome.sandFile),
            null
        );

        underwaterUI.loadBiomeAssets(
            biome,
            assetManager.getTexture(biome.depthMeterFile)
        );

        // Use 'assets/' prefix to match GameAssetManager logic and file structure
        fishManager.loadFishTypes(
            "assets/fishes/allbiomes",
            "assets/fishes/" + biome.fishFolder,
            "assets/fishes/trash"
        );

        particleManager.loadAmbientAssets(biome);
        particleManager.prepopulateBubbles(GameConstants.BUBBLE_PREPOPULATE, world.getCamera());

        if (currentBiomeMusic != null) {
            currentBiomeMusic.stop();
        }
        try {
            currentBiomeMusic = assetManager.getMusic(biome.musicPath);
            currentBiomeMusic.setLooping(true);
            currentBiomeMusic.setVolume(0.7f);
            currentBiomeMusic.play();
        } catch (Exception e) {
            currentBiomeMusic = null;
        }
    }

    @Override
    public void render(float dt) {
        // --- Transition Update Logic ---
        if (isFadingOut) {
            transitionAlpha += dt * 2.0f;
            if (transitionAlpha >= 1f) {
                transitionAlpha = 1f;
                game.setScreen(pendingScreen);
                return;
            }
        } else {
            transitionAlpha -= dt * 2.0f;
            if (transitionAlpha < 0f) {
                transitionAlpha = 0f;
            }
        }

        handleInput(dt);

        float currentDepthLimit = game.player.getDepthLimit();
        int maxFish = game.player.getBagCapacity();
        int totalFishDisplay = game.player.getFishCount() + hook.getAttachedFishCount();

        if (!isGamePaused) {
            update(dt);
        } else {
            underwaterUI.update(dt, hook.getY(), currentDepthLimit, false, false, false, settingsTouchActive, true, totalFishDisplay, maxFish);
        }

        Biome biome = world.getCurrentBiome();
        float bgR = (biome != null) ? biome.bgR : 0.06f;
        float bgG = (biome != null) ? biome.bgG : 0.14f;
        float bgB = (biome != null) ? biome.bgB : 0.22f;
        Gdx.gl.glClearColor(bgR, bgG, bgB, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (!isGamePaused) {
            updateCamera(dt);
            world.getCamera().update();
        }

        batch.setProjectionMatrix(world.getCamera().combined);
        batch.begin();
        gameRenderer.renderWorld(batch, world, hook, fishManager, particleManager);
        batch.end();

        shape.setProjectionMatrix(world.getCamera().combined);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shape.begin(ShapeRenderer.ShapeType.Filled);
        gameRenderer.renderFog(shape, world);
        shape.end();

        batch.setProjectionMatrix(world.getCamera().combined);
        batch.begin();
        gameRenderer.renderWaterOverlay(batch, world);
        batch.end();

        batch.setProjectionMatrix(world.getUiCamera().combined);
        batch.begin();
        gameRenderer.renderUI(batch, underwaterUI, hook.getY(), currentDepthLimit);
        batch.end();

        if (isGamePaused) {
            underwaterUI.drawSettingsOverlay(batch, shape, world.getVirtualWidth(), world.getVirtualHeight());
        }

        // --- Draw Transition Overlay ---
        if (transitionAlpha > 0f) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

            // Use UI camera from World for consistent static overlay
            shape.setProjectionMatrix(world.getUiCamera().combined);

            shape.begin(ShapeRenderer.ShapeType.Filled);
            shape.setColor(0f, 0f, 0f, transitionAlpha);
            shape.rect(0, 0, world.getVirtualWidth(), world.getVirtualHeight());
            shape.end();

            // Reset color
            shape.setColor(Color.WHITE);
        }
    }

    private void handleInput(float dt) {
        // Block input if transitioning out
        if (isFadingOut) return;

        boolean primaryTouched = Gdx.input.isTouched(0);

        if (primaryTouched) {
            uiTouchVec.set(Gdx.input.getX(), Gdx.input.getY(), 0f);
            world.getUiCamera().unproject(uiTouchVec);
        }

        if (primaryTouched && !lastPrimaryTouch) if (underwaterUI.isSettingsButtonClicked(uiTouchVec.x, uiTouchVec.y)) {
            settingsTouchActive = true;
        } else if (!isGamePaused) {
            reelTouchActive = underwaterUI.isReelButtonClicked(uiTouchVec.x, uiTouchVec.y);
        }

        if (!primaryTouched && lastPrimaryTouch) {
            UnderwaterUI.ClickTarget clickTarget = underwaterUI.checkClick(uiTouchVec.x, uiTouchVec.y);

            if (isGamePaused) {
                boolean shouldResume = false;
                if (settingsTouchActive && clickTarget == UnderwaterUI.ClickTarget.SETTINGS) {
                    shouldResume = true;
                } else if (!underwaterUI.isInsideSettingsPanel(uiTouchVec.x, uiTouchVec.y)) {
                    shouldResume = true;
                }

                if (shouldResume) {
                    underwaterUI.toggleSettings();
                    isGamePaused = underwaterUI.isSettingsOpen();
                    resume();
                }
            } else {
                if (settingsTouchActive && clickTarget == UnderwaterUI.ClickTarget.SETTINGS) {
                    underwaterUI.toggleSettings();
                    isGamePaused = underwaterUI.isSettingsOpen();
                    pause();
                }

                if (reelTouchActive && clickTarget == UnderwaterUI.ClickTarget.REEL) {
                    hook.startPull();
                }
            }

            settingsTouchActive = false;
            reelTouchActive = false;
        }
        lastPrimaryTouch = primaryTouched;

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            underwaterUI.toggleSettings();
            isGamePaused = underwaterUI.isSettingsOpen();
            if (isGamePaused) pause();
            else resume();
        }

        if (isGamePaused) return;

        hook.updateCooldown(dt);
        if (hook.getCatchPauseTimer() > 0) {
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            hook.startPull();
        }

        if (hook.isPulling()) {
            return;
        }

        boolean consumedByUI = reelTouchActive || settingsTouchActive || underwaterUI.isHovering(uiTouchVec.x, uiTouchVec.y);
        float maxMove = GameConstants.MOVE_SPEED * dt;
        boolean moved = false;

        float depthLimit = game.player.getDepthLimit();

        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) {
            hook.move(maxMove, world.getVirtualHeight());
            moved = true;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) {
            if (hook.getY() > depthLimit) {
                hook.move(-maxMove, world.getVirtualHeight());
                moved = true;
            }
        }

        if (primaryTouched && !consumedByUI && !moved) {
            tmpVec.set(Gdx.input.getX(), Gdx.input.getY(), 0f);
            world.getCamera().unproject(tmpVec);
            float target = tmpVec.y - hook.getHeight() / 2f;
            float delta = target - hook.getY();
            delta = MathUtils.clamp(delta, -maxMove, maxMove);

            if (delta < 0 && hook.getY() + delta < depthLimit) {
                delta = Math.max(delta, depthLimit - hook.getY());
            }

            hook.move(delta, world.getVirtualHeight());
        }
    }

    private void update(float dt) {
        // Freeze logic if transitioning out
        if (isFadingOut) return;

        wasPulling = hook.isPulling();

        hook.update(dt, world.getVirtualHeight());

        if (wasPulling && !hook.isPulling()) {
            finishFishingSession();
            return;
        }

        float depthLimit = game.player.getDepthLimit();
        int maxFish = game.player.getBagCapacity();
        int totalFishDisplay = game.player.getFishCount() + hook.getAttachedFishCount();

        if (hook.getCatchPauseTimer() > 0) {
            if (hookMoveSoundId != -1 && hookMoveSound != null) {
                hookMoveSound.stop(hookMoveSoundId);
                hookMoveSoundId = -1;
            }
            underwaterUI.update(dt, hook.getY(), depthLimit, hook.isPulling(), reelTouchActive, Gdx.input.isKeyPressed(Input.Keys.E), settingsTouchActive, false, totalFishDisplay, maxFish);
            return;
        }

        float hookVel = hook.getVelocity(dt);
        float lastHookVel = hook.getLastHookVel();

        boolean isMoving = !hook.isPulling() && Math.abs(lastHookVel) > 0.1f;
        if (isMoving && hookMoveSoundId == -1) {
            if (hookMoveSound != null) {
                hookMoveSoundId = hookMoveSound.loop(0.8f);
            }
        } else if (!isMoving && hookMoveSoundId != -1) {
            if (hookMoveSound != null) {
                hookMoveSound.stop(hookMoveSoundId);
            }
            hookMoveSoundId = -1;
        }

        float speedFactor = MathUtils.clamp(Math.abs(hookVel) / GameConstants.MOVE_SPEED, 0f, 1f);
        float biasDown = MathUtils.clamp(-hookVel / GameConstants.MOVE_SPEED, 0f, 1f);

        fishManager.update(dt, hook, world.getCamera(), hookVel, underwaterUI);
        hook.updateAttachedFishes(dt, world.getCamera().position.x);
        particleManager.update(dt, world.getCamera(), biasDown, speedFactor);

        if (hook.isPulling()) {
            particleManager.spawnPullParticles(dt, world.getCamera().position.x, hook.getY(), hook.getHeight());
        }

        boolean isReelPressed = Gdx.input.isKeyPressed(Input.Keys.E);
        underwaterUI.update(dt, hook.getY(), depthLimit, hook.isPulling(), reelTouchActive, isReelPressed, settingsTouchActive, false, totalFishDisplay, maxFish);
    }

    private void finishFishingSession() {
        if (isFadingOut) return; // Prevent double trigger

        for (Integer price : fishManager.getCaughtFishPrices()) {
            game.player.addFishValue(price);
        }

        // Start Transition
        isFadingOut = true;
        pendingScreen = new SurfaceScreen(game);
    }

    private void updateCamera(float dt) {
        if (hook.getCatchPauseTimer() > 0) {
            return;
        }

        OrthographicCamera camera = world.getCamera();
        camera.position.x = world.getVirtualWidth() / 2f;

        float lastHookVel = hook.getLastHookVel();
        float targetLookahead = 0f;
        if (Math.abs(lastHookVel) > 12f) {
            if (lastHookVel < 0f) {
                float t = MathUtils.clamp(lastHookVel / -GameConstants.MOVE_SPEED, 0f, 1f);
                targetLookahead = -t * (VIRTUAL_HEIGHT * 0.20f);
            }
        }

        float lookLerpT = MathUtils.clamp(4f * dt, 0f, 1f);
        cameraCurrentLookahead = MathUtils.lerp(cameraCurrentLookahead, targetLookahead, lookLerpT);

        float desiredCamY = hook.getY() + hook.getHeight() * 0.25f + (VIRTUAL_HEIGHT * 0.18f) + cameraCurrentLookahead;

        float maxCameraCenterY = world.getVirtualHeight() / 2f;
        float minCameraCenterY = GameConstants.WORLD_BOTTOM + world.getVirtualHeight() / 2f;
        float desiredClamped = MathUtils.clamp(desiredCamY, minCameraCenterY, maxCameraCenterY);

        float lerpMultiplier = hook.isPulling() ? 3f : 1f;
        float t = MathUtils.clamp(6f * lerpMultiplier * dt, 0f, 1f);
        float eased = GameConstants.INTERP_CAMERA.apply(t);
        float newCamY = MathUtils.lerp(camera.position.y, desiredClamped, eased);

        camera.position.y = MathUtils.clamp(newCamY, minCameraCenterY, maxCameraCenterY);
    }

    @Override
    public void resize(int width, int height) {
    }

    @Override
    public void pause() {
        if (currentBiomeMusic != null) {
            currentBiomeMusic.pause();
        }
        if (ambientSound != null) {
            ambientSound.pause();
        }
        if (hookMoveSound != null) {
            hookMoveSound.pause();
        }

        Sound caughtSound = assetManager.getSound(AssetPaths.SOUND_CAUGHT);
        if (caughtSound != null) caughtSound.stop();

        Sound reelSound = assetManager.getSound(AssetPaths.SOUND_REEL);
        if (reelSound != null) reelSound.stop();

        Sound bubbleSound = assetManager.getSound(AssetPaths.SOUND_REEL_BUBBLES);
        if (bubbleSound != null) bubbleSound.stop();

        Sound cancelledSound = assetManager.getSound(AssetPaths.SOUND_CANCELLED);
        if (cancelledSound != null) cancelledSound.stop();
    }

    @Override
    public void resume() {
        if (currentBiomeMusic != null) {
            currentBiomeMusic.play();
        }
        if (ambientSound != null && ambientSoundId != -1) {
            ambientSound.resume(ambientSoundId);
        } else if (ambientSound != null) {
            ambientSoundId = ambientSound.loop(0.3f);
        }

        if (hookMoveSound != null && hookMoveSoundId != -1) {
            hookMoveSound.resume(hookMoveSoundId);
        }
    }

    @Override
    public void hide() {
        dispose();
    }

    @Override
    public void dispose() {
        if (currentBiomeMusic != null) {
            currentBiomeMusic.stop();
        }
        if (ambientSound != null) {
            ambientSound.stop();
        }
        if (hookMoveSound != null) {
            hookMoveSound.stop();
        }

        Sound caughtSound = assetManager.getSound(AssetPaths.SOUND_CAUGHT);
        if (caughtSound != null) caughtSound.stop();

        Sound reelSound = assetManager.getSound(AssetPaths.SOUND_REEL);
        if (reelSound != null) reelSound.stop();

        Sound bubbleSound = assetManager.getSound(AssetPaths.SOUND_REEL_BUBBLES);
        if (bubbleSound != null) bubbleSound.stop();

        Sound cancelledSound = assetManager.getSound(AssetPaths.SOUND_CANCELLED);
        if (cancelledSound != null) cancelledSound.stop();

        ambientSoundId = -1;
        hookMoveSoundId = -1;

        if (world != null) world.dispose();
        if (hook != null) hook.dispose();
        if (fishManager != null) fishManager.dispose();
        if (particleManager != null) particleManager.dispose();
        if (underwaterUI != null) underwaterUI.dispose();
        if (gameRenderer != null) gameRenderer.dispose();
        if (fishManager != null) fishManager.clearFishAndPool();
        if (particleManager != null) particleManager.clearAllParticles();
    }
}
