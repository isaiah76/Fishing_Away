package io.github.fishing_away.screens;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.MathUtils;
import io.github.fishing_away.AssetPaths;
import io.github.fishing_away.GameAssetManager;
import io.github.fishing_away.GameConstants;
import io.github.fishing_away.Main;
import io.github.fishing_away.core.Biome;
import io.github.fishing_away.ui.SurfaceRenderer;
import io.github.fishing_away.ui.SurfaceUI;

public class SurfaceScreen implements Screen {
    private final Main game;
    private final GameAssetManager assetManager;

    private final SurfaceRenderer renderer;
    private final SurfaceUI ui;
    private final OrthographicCamera camera;
    private final OrthographicCamera transitionCamera;

    private Biome currentBiome;
    private float stateTime;
    private boolean isPaused = false;
    private final Rectangle player;
    private float playerSpeed = 300f;
    private boolean isWalking;
    private boolean facingRight;
    private boolean cursorIsHover = false;
    private final Rectangle creatureBounds = new Rectangle();
    private final Rectangle boatMainBounds = new Rectangle();
    private final Rectangle boatFrontBounds = new Rectangle();
    private final Rectangle boatBackBounds = new Rectangle();
    private final Rectangle fishBounds = new Rectangle();
    private final Rectangle feedBounds = new Rectangle();
    private Vector2[] deckPoints;
    private float groundHeight;
    private float footOffset = 0f;
    private float verticalSmoothing = 0.18f;
    private float waterSubmergeFraction = 0.50f;
    private Music ambientMusic;
    private Music currentBiomeMusic;
    private Sound cancelledSound;
    private Sound biteSound;
    private Sound coinsSound;
    private Sound whooshSound;
    private Sound walkSound1;
    private Sound walkSound2;
    private float walkTimer = 0.35f;
    private final float STEP_INTERVAL = 0.35f;
    private boolean isMeatFlying = false;
    private float meatTimer = 0f;
    private final float MEAT_DURATION = 0.8f;
    private final Vector2 meatStart = new Vector2();
    private final Vector2 meatTarget = new Vector2();
    private final Vector2 meatCurrent = new Vector2();
    private float meatRotation = 0f;

    // Coin bag animation variables
    private boolean isCoinBagFlying = false;
    private float coinBagTimer = 0f;
    private final float COIN_BAG_DURATION = 0.8f;
    private final Vector2 coinBagStart = new Vector2();
    private final Vector2 coinBagTarget = new Vector2();
    private final Vector2 coinBagCurrent = new Vector2();
    private float coinBagRotation = 0f;
    private Texture coinBagTex;

    // Gold Popup Text variables
    private int goldPopupValue = 0;
    private float goldPopupTimer = 0f;
    private final Vector2 goldPopupPos = new Vector2();
    private static final float GOLD_POPUP_DURATION = 1.5f;

    // State tracking for audio
    private boolean wasSettingsOpen = false;

    // Camera smoothing variables
    private static final float CAMERA_OFFSET_Y = 80f; // Height offset for boat view
    private static final float CAMERA_LERP_SPEED = 4.0f;
    private float cameraZoom = 0.8f;

    // Transition variables
    private float transitionAlpha = 1f;
    private boolean isFadingOut = false;
    private Screen pendingScreen = null;

    public SurfaceScreen(Main game) {
        this.game = game;
        this.assetManager = game.assetManager;
        this.camera = new OrthographicCamera();
        this.camera.setToOrtho(false, GameConstants.VIRTUAL_WIDTH, GameConstants.VIRTUAL_HEIGHT);
        this.camera.zoom = cameraZoom;

        // Static camera for UI and Transitions
        this.transitionCamera = new OrthographicCamera();
        this.transitionCamera.setToOrtho(false, GameConstants.VIRTUAL_WIDTH, GameConstants.VIRTUAL_HEIGHT);

        this.player = new Rectangle(0, 0, 100f, 250f);
        this.renderer = new SurfaceRenderer(assetManager);
        this.ui = new SurfaceUI(assetManager);
        stateTime = 0f;
        isWalking = false;
        facingRight = true;
    }

    @Override
    public void show() {
        stateTime = 0f;

        // Reset transition state for Fade In
        transitionAlpha = 1f;
        isFadingOut = false;
        pendingScreen = null;

        this.currentBiome = Biome.getSafeBiome();
        if (Biome.getCurrentBiome() == null) {
            Biome.setBiome(this.currentBiome);
        }
        renderer.setBiome(currentBiome);
        setupBoatGeometry();
        playAmbientAudio();
        playBiomeMusic(currentBiome);

        // Play the creature sound for this biome on startup
        playCreatureSound(currentBiome);

        walkSound1 = assetManager.getSound(AssetPaths.SOUND_WALK_1);
        walkSound2 = assetManager.getSound(AssetPaths.SOUND_WALK_2);
        cancelledSound = assetManager.getSound(AssetPaths.SOUND_CANCELLED);
        biteSound = assetManager.getSound(AssetPaths.SOUND_BITE);
        coinsSound = assetManager.getSound(AssetPaths.SOUND_COINS);
        whooshSound = assetManager.getSound(AssetPaths.SOUND_WHOOSH);

        coinBagTex = assetManager.getTexture(AssetPaths.COIN_BAG);

        // Snap camera to player immediately on show
        if (player != null) {
            camera.position.x = player.x + player.width / 2f;
            camera.position.y = player.y + player.height / 2f + CAMERA_OFFSET_Y;
            camera.zoom = cameraZoom;
            camera.update();
        }
    }

    private void startTransition(Screen nextScreen) {
        if (!isFadingOut) {
            this.pendingScreen = nextScreen;
            this.isFadingOut = true;
            this.isWalking = false; // FIX: Prevent stuck walking animation during transition

            // Fade out music
            if (currentBiomeMusic != null) {
                // Music handling can be improved with volume fade, but simple stop on dispose is standard for now
            }
            if (ambientMusic != null) {
                // Same for ambient
            }
        }
    }

    private void playAmbientAudio() {
        if (ambientMusic == null) {
            ambientMusic = assetManager.getMusic(AssetPaths.SOUND_SURFACE_AMBIENT);
            if (ambientMusic != null) {
                ambientMusic.setLooping(true);
                ambientMusic.setVolume(0.4f);
                ambientMusic.play();
            }
        } else if (!ambientMusic.isPlaying()) {
            ambientMusic.play();
        }
    }

    private void playBiomeMusic(Biome biome) {
        if (currentBiomeMusic != null) {
            currentBiomeMusic.stop();
        }

        currentBiomeMusic = assetManager.getMusic(biome.surfaceMusicPath);
        if (currentBiomeMusic != null) {
            currentBiomeMusic.setLooping(true);
            currentBiomeMusic.setVolume(0.5f);
            currentBiomeMusic.play();
        }
    }

    private void playCreatureSound(Biome biome) {
        if (biome.creatureSoundPath != null) {
            Sound creatureSound = assetManager.getSound(biome.creatureSoundPath);
            if (creatureSound != null) {
                // 0.8f volume to not be overwhelming, 1.0f pitch, 0.0f pan (center)
                creatureSound.play(0.8f);
            }
        }
    }

    private void checkForBiomeChange() {
        if (Biome.getCurrentBiome() != this.currentBiome) {
            this.currentBiome = Biome.getCurrentBiome();
            renderer.setBiome(this.currentBiome);
            setupBoatGeometry();
            playBiomeMusic(this.currentBiome);
            // Also play sound when switching biomes
            playCreatureSound(this.currentBiome);
        }
    }

    private void setupBoatGeometry() {
        Texture boatMainTex = assetManager.getTexture(AssetPaths.BOAT_MAIN);
        Texture boatFrontTex = assetManager.getTexture(AssetPaths.BOAT_FRONT);
        Texture boatBackTex = assetManager.getTexture(AssetPaths.BOAT_BACK);
        Texture krakenTex = assetManager.getTexture(currentBiome.creatureFile);

        if (boatMainTex != null) {
            float origMainW = boatMainTex.getWidth();
            float origMainH = boatMainTex.getHeight();
            float desiredBoatHeightPx = 220f;
            float boatScale = desiredBoatHeightPx / origMainH;
            boatScale = MathUtils.clamp(boatScale, 0.25f, 6f);

            float mainW = origMainW * boatScale;
            float mainH = origMainH * boatScale;
            float boatX = (GameConstants.VIRTUAL_WIDTH - mainW) / 2f;
            float boatY = 110f;

            boatMainBounds.set(boatX, boatY, mainW, mainH);

            if (boatBackTex != null) {
                float backW = boatBackTex.getWidth() * boatScale;
                float backH = boatBackTex.getHeight() * boatScale;
                float backX = boatX + (mainW - backW) * 0.5f;
                boatBackBounds.set(backX, boatY, backW, backH);
            }
            if (boatFrontTex != null) {
                float frontW = boatFrontTex.getWidth() * boatScale;
                float frontH = boatFrontTex.getHeight() * boatScale;
                float frontX = boatX + (mainW - frontW) * 0.5f;
                boatFrontBounds.set(frontX, boatY, frontW, frontH);
            }

            calculateDeckGeometry(boatScale, boatMainBounds);
            setupPlayerSize(boatMainBounds);
            setupFishZone(boatScale, boatMainBounds);
            setupFeedZone(boatScale, boatMainBounds);
            setupKraken(boatMainBounds, krakenTex);
        }
    }

    private void calculateDeckGeometry(float scale, Rectangle mainBounds) {
        groundHeight = mainBounds.y + mainBounds.height;
        float leftInsetX = 8f * scale;
        float rightInsetX = 8f * scale;
        float slopeHeightPx = 10f * scale;
        float desiredSlopeWidthPx = 6f * scale;
        float minSlopeWidthPx = 2f * scale;

        float leftX = mainBounds.x + leftInsetX;
        float rightX = mainBounds.x + mainBounds.width - rightInsetX;

        float centerRatio = 0.70f;
        float slopeCenterX = mainBounds.x + mainBounds.width * centerRatio;
        float slopeWidthPx = Math.max(minSlopeWidthPx, desiredSlopeWidthPx);
        float slopeHalfWidth = slopeWidthPx * 0.5f;
        float slopeStartX = slopeCenterX - slopeHalfWidth;
        float slopeEndX = slopeCenterX + slopeHalfWidth;

        float rightFlatYOffset = 0f;
        float leftFlatYOffset = rightFlatYOffset + slopeHeightPx;
        float leftY = groundHeight - leftFlatYOffset;
        float rightY = groundHeight - rightFlatYOffset;

        deckPoints = new Vector2[]{
            new Vector2(leftX, leftY),
            new Vector2(slopeStartX, leftY),
            new Vector2(slopeEndX, rightY),
            new Vector2(rightX, rightY)
        };
    }

    private void setupPlayerSize(Rectangle mainBounds) {
        float playerToBoatHeightRatio = 0.50f;
        float desiredPlayerHeight = mainBounds.height * playerToBoatHeightRatio;
        float playerAspect = 100f / 250f;
        float desiredPlayerWidth = desiredPlayerHeight * playerAspect;

        player.width = desiredPlayerWidth;
        player.height = desiredPlayerHeight;

        if (deckPoints != null && deckPoints.length > 0) {
            float deckLeftX = deckPoints[0].x;
            float deckRightX = deckPoints[deckPoints.length - 1].x;
            float startingFootX = MathUtils.clamp(mainBounds.x + mainBounds.width * 0.5f, deckLeftX, deckRightX);
            player.x = startingFootX - player.width * 0.5f;
            player.y = getDeckYAt(startingFootX) - footOffset;
        }
    }

    private void setupFishZone(float scale, Rectangle mainBounds) {
        float startX = (deckPoints != null && deckPoints.length > 0) ? deckPoints[0].x : mainBounds.x;
        float fishW = 40f * scale;
        float fishH = 80f * scale;
        float fishAnchorX = startX;
        float fishAnchorY = getDeckYAt(fishAnchorX + fishW * 0.5f);
        fishBounds.set(fishAnchorX, fishAnchorY - fishH * 0.5f, fishW, fishH);
    }

    private void setupFeedZone(float scale, Rectangle mainBounds) {
        float endX = (deckPoints != null && deckPoints.length > 0) ? deckPoints[deckPoints.length - 1].x : (mainBounds.x + mainBounds.width);
        float feedW = 40f * scale;
        float feedH = 80f * scale;
        float feedAnchorX = endX - feedW;
        float feedAnchorY = getDeckYAt(feedAnchorX + feedW * 0.5f);
        feedBounds.set(feedAnchorX, feedAnchorY - feedH * 0.5f, feedW, feedH);
    }

    private void setupKraken(Rectangle mainBounds, Texture krakenTex) {
        if (krakenTex != null) {
            float desiredKrakenHeight = mainBounds.height * currentBiome.creatureScale;
            desiredKrakenHeight = MathUtils.clamp(desiredKrakenHeight, 60f, GameConstants.VIRTUAL_HEIGHT * 0.95f);
            float krakenAspect = (float) krakenTex.getWidth() / (float) krakenTex.getHeight();
            float desiredKrakenWidth = desiredKrakenHeight * krakenAspect;
            float krakenX = GameConstants.VIRTUAL_WIDTH - desiredKrakenWidth - 48f;
            float waterSurfaceY = mainBounds.y + mainBounds.height * waterSubmergeFraction;
            float krakenY = waterSurfaceY - desiredKrakenHeight * waterSubmergeFraction;
            creatureBounds.set(krakenX, krakenY, desiredKrakenWidth, desiredKrakenHeight);
        }
    }

    private float getDeckYAt(float worldX) {
        if (deckPoints == null || deckPoints.length == 0) return groundHeight;
        if (worldX <= deckPoints[0].x) return deckPoints[0].y;
        if (worldX >= deckPoints[deckPoints.length - 1].x) return deckPoints[deckPoints.length - 1].y;
        for (int i = 0; i < deckPoints.length - 1; i++) {
            Vector2 a = deckPoints[i];
            Vector2 b = deckPoints[i + 1];
            if (worldX >= a.x && worldX <= b.x) {
                float t = (worldX - a.x) / (b.x - a.x);
                return MathUtils.lerp(a.y, b.y, t);
            }
        }
        return groundHeight;
    }

    private void handleInput(float dt) {
        boolean wasPaused = isPaused;

        ui.update();
        isPaused = ui.isAnyPopupOpen();

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            ui.handleEscape();
            isPaused = ui.isAnyPopupOpen();
        }

        // --- Handle Audio Pause (Only for Settings) ---
        boolean settingsOpen = ui.isSettingsOpen();
        if (settingsOpen != wasSettingsOpen) {
            if (settingsOpen) {
                if (currentBiomeMusic != null) currentBiomeMusic.pause();
                if (ambientMusic != null) ambientMusic.pause();
            } else {
                if (currentBiomeMusic != null) currentBiomeMusic.play();
                if (ambientMusic != null) ambientMusic.play();
            }
            wasSettingsOpen = settingsOpen;
        }

        // --- Handle Animation Fix ---
        // If we just paused (gameplay wise), stop walking to prevent stuck frame
        if (isPaused && !wasPaused) {
            isWalking = false;
        }

        if (isPaused) return;

        // Block input if fading out
        if (isFadingOut) return;

        // --- Feeding / Coin Bag Logic ---

        if (isMeatFlying) {
            isWalking = false; // Force idle animation
            meatTimer += dt;
            float progress = MathUtils.clamp(meatTimer / MEAT_DURATION, 0f, 1f);
            float x = MathUtils.lerp(meatStart.x, meatTarget.x, progress);
            float y = MathUtils.lerp(meatStart.y, meatTarget.y, progress);
            float arcHeight = 150f;
            y += arcHeight * MathUtils.sin(progress * MathUtils.PI);

            meatCurrent.set(x, y);
            meatRotation -= 360f * dt;

            if (progress >= 1f) {
                isMeatFlying = false;
                if (biteSound != null) biteSound.play(0.5f);
                // Instead of completing feeding immediately, trigger the coin bag return
                startCoinBagAnimation();
            }
            return; // Block movement
        }

        if (isCoinBagFlying) {
            isWalking = false; // Force idle animation
            coinBagTimer += dt;
            float progress = MathUtils.clamp(coinBagTimer / COIN_BAG_DURATION, 0f, 1f);

            // Interpolate from Creature back to Player
            float x = MathUtils.lerp(coinBagStart.x, coinBagTarget.x, progress);
            float y = MathUtils.lerp(coinBagStart.y, coinBagTarget.y, progress);
            float arcHeight = 120f;
            y += arcHeight * MathUtils.sin(progress * MathUtils.PI); // Parabolic arc

            coinBagCurrent.set(x, y);
            coinBagRotation += 360f * dt; // Rotate the bag

            if (progress >= 1f) {
                isCoinBagFlying = false;
                // NOW we complete the transaction and play the coin sound
                completeFeeding();
            }
            return; // Block movement
        }

        // --- Movement Logic (Only if not flying meat/bag) ---

        float moveAmount = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) {
            moveAmount -= playerSpeed * dt;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) {
            moveAmount += playerSpeed * dt;
        }

        isWalking = (moveAmount != 0);

        if (isWalking) {
            walkTimer += dt;
            if (walkTimer >= STEP_INTERVAL) {
                walkTimer = 0f;
                if (MathUtils.randomBoolean()) {
                    if (walkSound1 != null) walkSound1.play(0.4f);
                } else {
                    if (walkSound2 != null) walkSound2.play(0.4f);
                }
            }
        } else {
            walkTimer = STEP_INTERVAL;
        }

        if (moveAmount > 0) facingRight = true;
        else if (moveAmount < 0) facingRight = false;

        if (deckPoints != null && deckPoints.length > 1 && isWalking) {
            float footX = player.x + player.width * 0.5f;
            float proposedFootX = footX + moveAmount;
            float minFootX = deckPoints[0].x + player.width * 0.5f;
            float maxFootX = deckPoints[deckPoints.length - 1].x - player.width * 0.5f;

            proposedFootX = MathUtils.clamp(proposedFootX, minFootX, maxFootX);
            float newDeckY = getDeckYAt(proposedFootX);
            float targetY = newDeckY - footOffset;

            player.x = proposedFootX - player.width * 0.5f;
            if (verticalSmoothing <= 0f) {
                player.y = targetY;
            } else {
                player.y = MathUtils.lerp(player.y, targetY, verticalSmoothing);
            }
        }

        boolean isNearFish = player.overlaps(fishBounds);
        boolean isNearFeed = player.overlaps(feedBounds);

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            if (isNearFish) {
                if (currentBiomeMusic != null) currentBiomeMusic.stop();
                if (ambientMusic != null) ambientMusic.stop();

                Biome.setBiome(currentBiome);
                // Trigger transition instead of immediate switch
                startTransition(new UnderwaterScreen(game));
            } else if (isNearFeed) {
                if (game.player.getFishCount() > 0 && !isMeatFlying && !isCoinBagFlying) {
                    // Start feeding animation
                    isMeatFlying = true;
                    meatTimer = 0f;
                    meatRotation = 0f;
                    if (whooshSound != null) whooshSound.play(0.7f);
                    meatStart.set(player.x + player.width / 2, player.y + player.height / 2);
                    meatTarget.set(creatureBounds.x + creatureBounds.width / 2, creatureBounds.y + creatureBounds.height * 0.3f);

                    // FIX: Immediately set current position to start position to avoid flash at 0,0 or previous end position
                    meatCurrent.set(meatStart);

                } else if (game.player.getFishCount() <= 0) {
                    cancelledSound.play(0.4f);
                }
            }
        }
    }

    private void startCoinBagAnimation() {
        isCoinBagFlying = true;
        coinBagTimer = 0f;
        coinBagRotation = 0f;

        // Start from creature
        coinBagStart.set(creatureBounds.x + creatureBounds.width / 2, creatureBounds.y + creatureBounds.height * 0.3f);
        // End at player
        coinBagTarget.set(player.x + player.width / 2, player.y + player.height / 2);

        // FIX: Immediately set current position to start position to avoid flash
        coinBagCurrent.set(coinBagStart);

        // Optional: Play a "throw" sound here if you have one, reusing whoosh for now
        if (whooshSound != null) whooshSound.play(0.6f);
    }

    private void completeFeeding() {
        int currentFish = game.player.getFishCount();
        if (currentFish > 0) {
            int fishValue = game.player.popFishValue();
            game.player.setGold(game.player.getGold() + fishValue);

            if (fishValue > 0) {
                // Play coin sound immediately upon catching the bag
                if (coinsSound != null) coinsSound.play(5.0f);

                // Trigger gold popup text
                goldPopupValue = fishValue;
                goldPopupTimer = 0f;
                // Start slightly above player's head
                goldPopupPos.set(player.x + player.width / 2f, player.y + player.height * 0.8f);
            }
        }
    }

    private void updateCursor() {
        if (Gdx.app.getType() != Application.ApplicationType.Android && !Gdx.input.isTouched()) {
            if (ui.isHoveringAny() && !cursorIsHover) {
                Gdx.graphics.setSystemCursor(Cursor.SystemCursor.Hand);
                cursorIsHover = true;
            } else if (!ui.isHoveringAny() && cursorIsHover) {
                Gdx.graphics.setSystemCursor(Cursor.SystemCursor.Arrow);
                cursorIsHover = false;
            }
        }
    }

    @Override
    public void render(float delta) {
        // --- Transition Update Logic ---
        if (isFadingOut) {
            transitionAlpha += delta * 2.0f; // Fade out speed
            if (transitionAlpha >= 1f) {
                transitionAlpha = 1f;
                game.setScreen(pendingScreen);
                return; // Stop processing this frame
            }
        } else {
            transitionAlpha -= delta * 2.0f; // Fade in speed
            if (transitionAlpha < 0f) {
                transitionAlpha = 0f;
            }
        }

        handleInput(delta);
        checkForBiomeChange();
        updateCursor();

        if (!isPaused) {
            stateTime += delta;

            // Update gold popup
            if (goldPopupValue > 0) {
                goldPopupTimer += delta;
                if (goldPopupTimer > GOLD_POPUP_DURATION) {
                    goldPopupValue = 0;
                }
            }

            // --- Camera Smoothing Logic ---
            float targetX = player.x + player.width / 2f;
            float targetY = player.y + player.height / 2f + CAMERA_OFFSET_Y;

            float lerpVal = MathUtils.clamp(CAMERA_LERP_SPEED * delta, 0f, 1f);
            camera.position.x = MathUtils.lerp(camera.position.x, targetX, lerpVal);
            camera.position.y = MathUtils.lerp(camera.position.y, targetY, lerpVal);
            camera.update();
        }

        Gdx.gl.glClearColor(0.1f, 0.3f, 0.5f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        renderer.render(game.batch, game.shape, camera, stateTime, player, isWalking, facingRight,
            boatMainBounds, boatFrontBounds, boatBackBounds, creatureBounds,
            player.overlaps(fishBounds) && !isPaused,
            player.overlaps(feedBounds) && !isPaused,
            waterSubmergeFraction);

        if (isMeatFlying) {
            renderer.renderMeat(game.batch, meatCurrent, meatRotation);
        }

        // Render the Coin Bag
        if (isCoinBagFlying && coinBagTex != null) {
            game.batch.setProjectionMatrix(camera.combined);
            game.batch.begin();
            // Draw coin bag centered on current position with rotation
            // Increased scale from 48f to 84f
            float w = 84f;
            float h = 84f;
            game.batch.draw(coinBagTex,
                coinBagCurrent.x - w/2, coinBagCurrent.y - h/2,
                w/2, h/2, w, h,
                1f, 1f, coinBagRotation,
                0, 0, coinBagTex.getWidth(), coinBagTex.getHeight(),
                false, false);
            game.batch.end();
        }

        // Render Gold Popup Text
        if (goldPopupValue > 0) {
            game.batch.setProjectionMatrix(camera.combined);
            game.batch.begin();
            renderer.renderGoldPopup(game.batch, goldPopupValue, goldPopupTimer, goldPopupPos);
            game.batch.end();
        }

        ui.draw(game.batch, game.player);
        ui.drawOverlay(game.batch, game.shape);

        // --- Draw Transition Overlay ---
        if (transitionAlpha > 0f) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

            // Use static transition camera
            transitionCamera.update();
            game.shape.setProjectionMatrix(transitionCamera.combined);

            game.shape.begin(ShapeRenderer.ShapeType.Filled);
            game.shape.setColor(0f, 0f, 0f, transitionAlpha);
            game.shape.rect(0, 0, GameConstants.VIRTUAL_WIDTH, GameConstants.VIRTUAL_HEIGHT);
            game.shape.end();

            // Reset color
            game.shape.setColor(Color.WHITE);
        }
    }

    @Override
    public void resize(int width, int height) {
        camera.viewportWidth = GameConstants.VIRTUAL_WIDTH;
        camera.viewportHeight = GameConstants.VIRTUAL_HEIGHT;
        camera.zoom = cameraZoom;
        camera.update();

        transitionCamera.viewportWidth = GameConstants.VIRTUAL_WIDTH;
        transitionCamera.viewportHeight = GameConstants.VIRTUAL_HEIGHT;
        transitionCamera.update();

        ui.resize();
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
        if (cursorIsHover) {
            Gdx.graphics.setSystemCursor(Cursor.SystemCursor.Arrow);
            cursorIsHover = false;
        }
        ambientMusic.stop();
        currentBiomeMusic.stop();
    }

    @Override
    public void dispose() {
        ambientMusic.stop();
        currentBiomeMusic.stop();
    }
}
