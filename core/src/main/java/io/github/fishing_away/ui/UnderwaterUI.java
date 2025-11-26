package io.github.fishing_away.ui;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import io.github.fishing_away.GameConstants;
import io.github.fishing_away.core.Biome;
import io.github.fishing_away.fish.BaitType;
import io.github.fishing_away.ui.popups.SettingsPopup;

public class UnderwaterUI {
    public static final class ClickTarget {
        private final String name;

        private ClickTarget(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }

        public static final ClickTarget NONE = new ClickTarget("NONE");
        public static final ClickTarget REEL = new ClickTarget("REEL");
        public static final ClickTarget SETTINGS = new ClickTarget("SETTINGS");
    }

    public static class GameUIAssets {
        public final Texture hookPressedTex;
        public final Texture hookUnpressedTex;
        public final Texture settingsPressedTex;
        public final Texture settingsUnpressedTex;
        public final Texture settingsPanelTex;
        public final Texture depthFrameTex;
        public final Texture depthIndicatorTex;
        public final Array<Texture> baitTextures;
        public final Texture fishIconTex;
        public final BitmapFont baitFont;
        public final BitmapFont depthLevelFont;
        public final BitmapFont errorFont;
        public final Sound cancelledSound;

        public GameUIAssets(Texture hookPressedTex, Texture hookUnpressedTex,
                            Texture settingsPressedTex, Texture settingsUnpressedTex, Texture settingsPanelTex,
                            Texture depthFrameTex, Texture depthIndicatorTex,
                            Texture[] baitTextures,
                            Texture fishIconTex,
                            BitmapFont baitFont, BitmapFont depthLevelFont,
                            BitmapFont errorFont, Sound cancelledSound) {
            this.hookPressedTex = hookPressedTex;
            this.hookUnpressedTex = hookUnpressedTex;
            this.settingsPressedTex = settingsPressedTex;
            this.settingsUnpressedTex = settingsUnpressedTex;
            this.settingsPanelTex = settingsPanelTex;
            this.depthFrameTex = depthFrameTex;
            this.depthIndicatorTex = depthIndicatorTex;
            this.baitTextures = new Array<>(baitTextures);
            this.fishIconTex = fishIconTex;
            this.baitFont = baitFont;
            this.depthLevelFont = depthLevelFont;
            this.errorFont = errorFont;
            this.cancelledSound = cancelledSound;
        }
    }

    private final OrthographicCamera uiCamera;
    private final GlyphLayout glyphLayout;

    private Texture hookPressedTex;
    private Texture hookUnpressedTex;
    private Texture settingsPressedTex;
    private Texture settingsUnpressedTex;
    private Texture depthFrameTex;
    private Texture depthBlueTex;
    private Texture depthIndicatorTex;
    private Array<Texture> baitTextures;
    private Texture fishIconTex;
    private BitmapFont baitFont;
    private BitmapFont depthLevelFont;
    private BitmapFont errorFont;
    private Sound cancelledSound;
    private SettingsPopup settingsPopup;
    private final Rectangle reelBtnBounds = new Rectangle();
    private boolean reelHover = false;
    private boolean visualReelDown = false;
    private final Rectangle settingsBtnBounds = new Rectangle();
    private boolean settingsHover = false;
    private boolean visualSettingsDown = false;
    private boolean isSettingsOpen = false;
    private float depthMeterDrawX, depthMeterDrawY, depthMeterDrawWidth, depthMeterDrawHeight;
    private float depthScale = 1f;
    private boolean depthMeterInitialized = false;
    private float depthBlueDrawX, depthBlueDrawY, depthBlueDrawWidth, depthBlueDrawHeight;
    private float depthIndicatorDrawX, depthIndicatorDrawWidth, depthIndicatorDrawHeight;
    private int currentFishCount = 0;
    private int maxFishCount;
    private float fishCountIconX, fishCountIconY, fishCountIconSize;
    private float fishCountTextX, fishCountTextY;
    private String centerMessage = null;
    private float messageTimer = 0f;
    private static final float MESSAGE_DURATION = 2.5f;
    private int[] baitAmounts;
    private float baitStackStartX, baitStackStartY, baitStackSpacing;
    private float baitStackAmountX, baitStackAmountYOffset;
    private boolean cursorIsHover = false;

    public UnderwaterUI(OrthographicCamera uiCamera, GameUIAssets assets, int[] initialBaitAmounts) {
        this.uiCamera = uiCamera;
        this.glyphLayout = new GlyphLayout();

        this.hookPressedTex = assets.hookPressedTex;
        this.hookUnpressedTex = assets.hookUnpressedTex;
        this.settingsPressedTex = assets.settingsPressedTex;
        this.settingsUnpressedTex = assets.settingsUnpressedTex;
        this.depthFrameTex = assets.depthFrameTex;
        this.depthIndicatorTex = assets.depthIndicatorTex;
        this.baitTextures = assets.baitTextures;
        this.fishIconTex = assets.fishIconTex;
        this.baitFont = assets.baitFont;
        this.depthLevelFont = assets.depthLevelFont;
        this.errorFont = assets.errorFont;
        this.cancelledSound = assets.cancelledSound;

        this.settingsPopup = new SettingsPopup(assets.settingsPanelTex);

        this.baitAmounts = initialBaitAmounts;
        this.maxFishCount = GameConstants.MAX_ATTACHED_FISH;
    }

    public void loadBiomeAssets(Biome biome, Texture depthBlueTex) {
        this.depthBlueTex = depthBlueTex;
        if (this.depthBlueTex != null && depthMeterInitialized) {
            float blueW = this.depthBlueTex.getWidth();
            float blueH = this.depthBlueTex.getHeight();
            depthBlueDrawWidth = blueW * depthScale;
            depthBlueDrawHeight = blueH * depthScale;
            depthBlueDrawX = depthMeterDrawX + (depthMeterDrawWidth - depthBlueDrawWidth) * 0.5f;
            depthBlueDrawY = depthMeterDrawY + (depthMeterDrawHeight - depthBlueDrawHeight) * 0.5f;
        } else {
            depthBlueDrawWidth = 0f;
            depthBlueDrawHeight = 0f;
        }
    }

    public void initLayout(float virtualWidth, float virtualHeight) {
        reelBtnBounds.set(GameConstants.REEL_BTN_PADDING, GameConstants.REEL_BTN_PADDING, GameConstants.REEL_BTN_SIZE, GameConstants.REEL_BTN_SIZE);

        float settingsSize = GameConstants.REEL_BTN_SIZE * 0.8f;
        settingsBtnBounds.set(virtualWidth - GameConstants.REEL_BTN_PADDING - settingsSize,
            virtualHeight - GameConstants.REEL_BTN_PADDING - settingsSize,
            settingsSize, settingsSize);

        settingsPopup.updateLayout(virtualWidth, virtualHeight);

        if (depthFrameTex != null) {
            float frameW = depthFrameTex.getWidth();
            float frameH = depthFrameTex.getHeight();
            float scaleByWidth = GameConstants.DEPTH_METER_TARGET_WIDTH / frameW;
            float scaleByHeight = GameConstants.DEPTH_METER_MAX_HEIGHT / frameH;
            depthScale = Math.min(scaleByWidth, scaleByHeight);

            depthMeterDrawWidth = frameW * depthScale;
            depthMeterDrawHeight = frameH * depthScale;
            depthMeterDrawX = virtualWidth - 28f - depthMeterDrawWidth;
            depthMeterDrawY = (virtualHeight - depthMeterDrawHeight) * 0.5f;

            if (depthIndicatorTex != null) {
                float indW = depthIndicatorTex.getWidth();
                float indH = depthIndicatorTex.getHeight();
                depthIndicatorDrawWidth = indW * depthScale;
                depthIndicatorDrawHeight = indH * depthScale;
                depthIndicatorDrawX = depthMeterDrawX + (depthMeterDrawWidth - depthIndicatorDrawWidth) * 0.5f;
            }
            depthMeterInitialized = true;
        } else {
            depthMeterInitialized = false;
        }

        fishCountIconSize = GameConstants.BAIT_ICON_SIZE;
        fishCountIconX = GameConstants.BAIT_UI_PADDING;
        fishCountIconY = virtualHeight - GameConstants.BAIT_UI_PADDING - fishCountIconSize;
        fishCountTextX = fishCountIconX + fishCountIconSize + GameConstants.AMOUNT_SPACING;
        fishCountTextY = fishCountIconY + fishCountIconSize * 0.5f;

        baitStackStartX = GameConstants.BAIT_UI_PADDING;
        baitStackSpacing = 10f;
        baitStackStartY = fishCountIconY - baitStackSpacing - GameConstants.BAIT_ICON_SIZE;
        baitStackAmountX = baitStackStartX + GameConstants.BAIT_ICON_SIZE + GameConstants.AMOUNT_SPACING;
        baitStackAmountYOffset = GameConstants.BAIT_ICON_SIZE * 0.5f;
    }

    public void update(float dt, float hookY, float hookDepthLimit, boolean isPulling, boolean isReelTouchActive, boolean isReelKeyPressed, boolean isSettingsTouchActive, boolean isPaused, int currentFish, int maxFish) {
        this.visualReelDown = isPulling || isReelTouchActive || isReelKeyPressed;
        this.visualSettingsDown = isSettingsTouchActive;
        this.currentFishCount = currentFish;
        this.maxFishCount = maxFish;

        if (messageTimer > 0) {
            messageTimer -= dt;
            if (messageTimer <= 0) {
                centerMessage = null;
            }
        }

        if (!Gdx.input.isTouched()) {
            com.badlogic.gdx.math.Vector3 hoverVec = new com.badlogic.gdx.math.Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            uiCamera.unproject(hoverVec);

            if (isPaused) {
                reelHover = false;
                settingsHover = false;
            } else {
                reelHover = reelBtnBounds.contains(hoverVec.x, hoverVec.y);
                settingsHover = settingsBtnBounds.contains(hoverVec.x, hoverVec.y);
            }

        } else {
            reelHover = false;
            settingsHover = false;
        }

        updateCursor();
    }

    public void draw(SpriteBatch batch, float hookY, float hookDepthLimit) {
        if (depthMeterInitialized) {
            drawDepthMeter(batch, hookY, hookDepthLimit);
            drawDepthLevelText(batch, hookY, hookDepthLimit);
        }

        drawFishCountUI(batch);

        if (baitTextures != null && baitTextures.size > 0) {
            drawBaitUI(batch);
        }
        drawReelButton(batch);
        drawSettingsButton(batch);
        drawCenterMessage(batch);
    }

    public void drawSettingsOverlay(SpriteBatch batch, ShapeRenderer shape, float virtualWidth, float virtualHeight) {
        if (!isSettingsOpen) return;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        shape.setProjectionMatrix(uiCamera.combined);
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0, 0, 0, 0.6f);
        shape.rect(0, 0, virtualWidth, virtualHeight);
        shape.end();

        batch.setProjectionMatrix(uiCamera.combined);
        batch.begin();
        settingsPopup.draw(batch);
        batch.end();
    }

    private void drawDepthMeter(SpriteBatch batch, float hookY, float hookDepthLimit) {
        // FIXED: We now use the total world depth to calculate the percentage,
        // rather than the player's current limit. This ensures the meter represents
        // the full ocean depth.
        float totalWorldDepth = GameConstants.WORLD_TOP - GameConstants.WORLD_BOTTOM;
        float depthFrac = (totalWorldDepth > 0f) ? MathUtils.clamp((GameConstants.WORLD_TOP - hookY) / totalWorldDepth, 0f, 1f) : 0f;

        if (depthBlueTex != null) {
            batch.draw(depthBlueTex, depthBlueDrawX, depthBlueDrawY, depthBlueDrawWidth, depthBlueDrawHeight);
        }

        if (depthIndicatorTex != null) {
            float indDrawY;
            if (depthBlueTex != null) {
                float blueTopY = depthBlueDrawY + depthBlueDrawHeight;
                float indicatorCenterY = blueTopY - (depthFrac * depthBlueDrawHeight);
                indDrawY = indicatorCenterY - (depthIndicatorDrawHeight * 0.5f);
                float minY = depthBlueDrawY - (depthIndicatorDrawHeight * 0.5f);
                float maxY = blueTopY - (depthIndicatorDrawHeight * 0.5f);
                indDrawY = MathUtils.clamp(indDrawY, minY, maxY);
            } else {
                indDrawY = depthMeterDrawY + (depthMeterDrawHeight * 0.5f) - (depthIndicatorDrawHeight * 0.5f);
            }
            batch.draw(depthIndicatorTex, depthIndicatorDrawX, indDrawY, depthIndicatorDrawWidth, depthIndicatorDrawHeight);
        }

        if (depthFrameTex != null) {
            batch.draw(depthFrameTex, depthMeterDrawX, depthMeterDrawY, depthMeterDrawWidth, depthMeterDrawHeight);
        }
    }

    private void drawDepthLevelText(SpriteBatch batch, float hookY, float hookDepthLimit) {
        if (depthLevelFont == null || !depthMeterInitialized) return;

        // Ensure this matches drawDepthMeter logic
        float maxPossibleDepth = GameConstants.WORLD_TOP - GameConstants.WORLD_BOTTOM;
        float currentDepth = GameConstants.WORLD_TOP - hookY;
        float absoluteFrac = MathUtils.clamp(currentDepth / maxPossibleDepth, 0f, 1f);

        int depthLevel = (int) (absoluteFrac * 100);

        String text = "Depth: " + depthLevel;
        glyphLayout.setText(depthLevelFont, text);

        float textX = depthMeterDrawX + (depthMeterDrawWidth / 2f) - (glyphLayout.width / 2f);
        float textY = depthMeterDrawY - 10f;

        depthLevelFont.draw(batch, glyphLayout, textX, textY);
    }

    private void drawFishCountUI(SpriteBatch batch) {
        if (fishIconTex == null || baitFont == null) return;
        batch.draw(fishIconTex, fishCountIconX, fishCountIconY, fishCountIconSize, fishCountIconSize);
        String amountText = currentFishCount + "/" + maxFishCount;
        glyphLayout.setText(baitFont, amountText);
        float textY = fishCountTextY + glyphLayout.height / 2f;
        baitFont.draw(batch, glyphLayout, fishCountTextX, textY);
    }

    private void drawBaitUI(SpriteBatch batch) {
        if (baitFont == null || baitTextures == null || baitAmounts == null) return;

        float currentY = baitStackStartY;
        for (int i = 0; i < baitTextures.size; i++) {
            int amount = (i < baitAmounts.length) ? baitAmounts[i] : 0;
            if (amount == 0) continue;

            Texture baitTex = baitTextures.get(i);
            if (baitTex == null) continue;

            batch.draw(baitTex, baitStackStartX, currentY, GameConstants.BAIT_ICON_SIZE, GameConstants.BAIT_ICON_SIZE);

            String amountText = "x" + amount;
            glyphLayout.setText(baitFont, amountText);
            float textY = currentY + baitStackAmountYOffset + glyphLayout.height / 2f;
            baitFont.draw(batch, glyphLayout, baitStackAmountX, textY);

            currentY -= (GameConstants.BAIT_ICON_SIZE + baitStackSpacing);
        }
    }

    private void drawCenterMessage(SpriteBatch batch) {
        if (centerMessage == null || messageTimer <= 0 || errorFont == null) return;
        glyphLayout.setText(errorFont, centerMessage);
        float textX = (uiCamera.viewportWidth - glyphLayout.width) / 2f;
        float textY = GameConstants.REEL_BTN_PADDING + GameConstants.REEL_BTN_SIZE + 40f;

        float alpha = Math.min(1.0f, messageTimer / (MESSAGE_DURATION * 0.5f));
        errorFont.getColor().a = alpha;
        errorFont.draw(batch, glyphLayout, textX, textY);
        errorFont.getColor().a = 1.0f;
    }

    private void drawReelButton(SpriteBatch batch) {
        Texture btnTex = visualReelDown ? hookPressedTex : hookUnpressedTex;
        if (btnTex == null) btnTex = hookUnpressedTex;
        if (btnTex == null) return;
        batch.draw(btnTex, reelBtnBounds.x, reelBtnBounds.y, reelBtnBounds.width, reelBtnBounds.height);
    }

    private void drawSettingsButton(SpriteBatch batch) {
        Texture btnTex = visualSettingsDown || isSettingsOpen ? settingsPressedTex : settingsUnpressedTex;
        if (btnTex == null) btnTex = settingsUnpressedTex;
        if (btnTex == null) return;
        batch.draw(btnTex, settingsBtnBounds.x, settingsBtnBounds.y, settingsBtnBounds.width, settingsBtnBounds.height);
    }

    public ClickTarget checkClick(float touchX, float touchY) {
        if (reelBtnBounds.contains(touchX, touchY)) {
            return ClickTarget.REEL;
        }
        if (settingsBtnBounds.contains(touchX, touchY)) {
            return ClickTarget.SETTINGS;
        }
        return ClickTarget.NONE;
    }

    public boolean isReelButtonClicked(float touchX, float touchY) {
        return reelBtnBounds.contains(touchX, touchY);
    }

    public boolean isSettingsButtonClicked(float touchX, float touchY) {
        return settingsBtnBounds.contains(touchX, touchY);
    }

    public boolean isInsideSettingsPanel(float touchX, float touchY) {
        return settingsPopup.contains(touchX, touchY);
    }

    public boolean isHovering(float touchX, float touchY) {
        return reelBtnBounds.contains(touchX, touchY) || settingsBtnBounds.contains(touchX, touchY);
    }

    public int[] getBaitAmounts() {
        return baitAmounts;
    }

    public void decrementBait(int index) {
        if (baitAmounts != null && index >= 0 && index < baitAmounts.length) {
            if (baitAmounts[index] > 0) {
                baitAmounts[index]--;
            }
        }
    }

    public void triggerOutOfBait(BaitType baitType) {
        if (messageTimer > 0) return;

        String baitName = "Bait";
        if (baitType == BaitType.NORMAL_BAIT) baitName = "Normal Bait";
        else if (baitType == BaitType.GOOD_BAIT) baitName = "Good Bait";
        else if (baitType == BaitType.SUPER_BAIT) baitName = "Super Bait";

        centerMessage = "Out of " + baitName + "!";
        messageTimer = MESSAGE_DURATION;

        if (cancelledSound != null) {
            cancelledSound.play(0.7f);
        }
    }

    public void triggerBagFull() {
        if (messageTimer > 0) return;
        centerMessage = "Bag is Full!";
        messageTimer = MESSAGE_DURATION;

        if (cancelledSound != null) {
            cancelledSound.play(0.7f);
        }
    }

    public boolean isSettingsOpen() {
        return isSettingsOpen;
    }

    public void toggleSettings() {
        isSettingsOpen = !isSettingsOpen;
    }

    private void updateCursor() {
        if (Gdx.app.getType() != Application.ApplicationType.Android && !Gdx.input.isTouched()) {
            if ((reelHover || settingsHover) && !cursorIsHover) {
                Gdx.graphics.setSystemCursor(Cursor.SystemCursor.Hand);
                cursorIsHover = true;
            } else if (!reelHover && !settingsHover && cursorIsHover) {
                Gdx.graphics.setSystemCursor(Cursor.SystemCursor.Arrow);
                cursorIsHover = false;
            }
        } else if (cursorIsHover) {
            Gdx.graphics.setSystemCursor(Cursor.SystemCursor.Arrow);
            cursorIsHover = false;
        }
    }

    public void dispose() {
        hookPressedTex = null;
        hookUnpressedTex = null;
        settingsPressedTex = null;
        settingsUnpressedTex = null;
        depthFrameTex = null;
        depthBlueTex = null;
        depthIndicatorTex = null;
        baitTextures = null;
        fishIconTex = null;
        baitFont = null;
        depthLevelFont = null;
        errorFont = null;
        cancelledSound = null;
    }
}
