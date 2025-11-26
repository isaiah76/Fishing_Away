package io.github.fishing_away.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import io.github.fishing_away.AssetPaths;
import io.github.fishing_away.GameAssetManager;
import io.github.fishing_away.GameConstants;
import io.github.fishing_away.core.Player;
import io.github.fishing_away.ui.popups.BiomePopup;
import io.github.fishing_away.ui.popups.SettingsPopup;
import io.github.fishing_away.ui.popups.ShopPopup;

public class SurfaceUI {
    private final OrthographicCamera uiCamera;
    private final BitmapFont uiFont;
    private final GlyphLayout glyphLayout = new GlyphLayout();
    private final Texture uiContainerTex;
    private final Texture uiGoldIcon;
    private final Texture uiFishIcon;
    private final Texture settingsUnpressedTex;
    private final Texture settingsPressedTex;
    private final Texture settingsPanelTex;
    private final Texture biomeBtnTex;
    private final Texture shopBtnTex;
    private final Sound storeSound;
    private final Rectangle settingsBtnBounds = new Rectangle();
    private final Rectangle biomeBtnBounds = new Rectangle();
    private final Rectangle shopBtnBounds = new Rectangle();
    private boolean settingsHover = false;
    private boolean biomeBtnHover = false;
    private boolean shopBtnHover = false;
    private boolean visualSettingsDown = false;
    private boolean visualBiomeDown = false;
    private boolean visualShopDown = false;
    private boolean isSettingsOpen = false;
    private boolean isShopOpen = false;
    private boolean isBiomeOpen = false;
    private SettingsPopup settingsPopup;
    private ShopPopup shopPopup;
    private BiomePopup biomePopup;
    private static final float UI_CONTAINER_WIDTH = 160f;
    private static final float UI_CONTAINER_HEIGHT = 48f;
    private static final float UI_ICON_SIZE = 32f;
    private static final float UI_MARGIN_LEFT = 20f;
    private static final float UI_MARGIN_TOP = 20f;
    private static final float BOTTOM_BTN_SIZE = 96f;
    private static final float BOTTOM_BTN_MARGIN = 20f;
    private Player currentProfileReference;

    public SurfaceUI(GameAssetManager assetManager) {
        this.uiCamera = new OrthographicCamera();
        this.uiCamera.setToOrtho(false, GameConstants.VIRTUAL_WIDTH, GameConstants.VIRTUAL_HEIGHT);

        this.uiFont = assetManager.getFont(AssetPaths.FONT_BAIT_COUNT);
        this.uiContainerTex = assetManager.getTexture(AssetPaths.UI_CONTAINER);
        this.uiGoldIcon = assetManager.getTexture(AssetPaths.UI_GOLD);
        this.uiFishIcon = assetManager.getTexture(AssetPaths.FISH_ICON);
        this.settingsUnpressedTex = assetManager.getTexture(AssetPaths.SETTINGS_UNPRESSED);
        this.settingsPressedTex = assetManager.getTexture(AssetPaths.SETTINGS_PRESSED);
        this.settingsPanelTex = assetManager.getTexture(AssetPaths.SETTINGS_PANEL);
        this.biomeBtnTex = assetManager.getTexture(AssetPaths.UI_BIOME_BTN);
        this.shopBtnTex = assetManager.getTexture(AssetPaths.UI_SHOP_BTN);
        this.storeSound = assetManager.getSound(AssetPaths.SOUND_STORE);
        BitmapFont baitFont = assetManager.getFont(AssetPaths.FONT_BAIT_COUNT);
        this.settingsPopup = new SettingsPopup(settingsPanelTex);
        this.settingsPopup.updateLayout(GameConstants.VIRTUAL_WIDTH, GameConstants.VIRTUAL_HEIGHT);
        this.shopPopup = new ShopPopup(assetManager, baitFont);
        this.shopPopup.updateLayout(GameConstants.VIRTUAL_WIDTH, GameConstants.VIRTUAL_HEIGHT);
        Texture coralTex = assetManager.getTexture(AssetPaths.BIOME_PREVIEW_CORAL);
        Texture lagoonTex = assetManager.getTexture(AssetPaths.BIOME_PREVIEW_LAGOON);
        Texture kelpTex = assetManager.getTexture(AssetPaths.BIOME_PREVIEW_KELP);
        Texture coralHover = assetManager.getTexture(AssetPaths.BIOME_CORAL_HOVER);
        Texture lagoonHover = assetManager.getTexture(AssetPaths.BIOME_LAGOON_HOVER);
        Texture kelpHover = assetManager.getTexture(AssetPaths.BIOME_KELP_HOVER);
        this.biomePopup = new BiomePopup(settingsPanelTex,
            coralTex, lagoonTex, kelpTex,
            coralHover, lagoonHover, kelpHover,
            baitFont);
        this.biomePopup.updateLayout(GameConstants.VIRTUAL_WIDTH, GameConstants.VIRTUAL_HEIGHT);
        setupBounds();
    }

    private void setupBounds() {
        float settingsSize = GameConstants.REEL_BTN_SIZE * 0.8f;
        float topMargin = 20f;
        settingsBtnBounds.set(
            GameConstants.VIRTUAL_WIDTH - settingsSize - topMargin,
            GameConstants.VIRTUAL_HEIGHT - settingsSize - topMargin,
            settingsSize, settingsSize
        );
        biomeBtnBounds.set(BOTTOM_BTN_MARGIN, BOTTOM_BTN_MARGIN, BOTTOM_BTN_SIZE, BOTTOM_BTN_SIZE);
        shopBtnBounds.set(BOTTOM_BTN_MARGIN + BOTTOM_BTN_SIZE + 20f, BOTTOM_BTN_MARGIN, BOTTOM_BTN_SIZE, BOTTOM_BTN_SIZE);
    }

    public void update() {
        Vector3 touchPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        uiCamera.unproject(touchPos);
        boolean isTouched = Gdx.input.isTouched();
        boolean justTouched = Gdx.input.justTouched();
        settingsHover = settingsBtnBounds.contains(touchPos.x, touchPos.y);
        biomeBtnHover = biomeBtnBounds.contains(touchPos.x, touchPos.y);
        shopBtnHover = shopBtnBounds.contains(touchPos.x, touchPos.y);

        if (isAnyPopupOpen()) {
            if (isShopOpen) {
                shopPopup.handleHover(touchPos.x, touchPos.y);
            }

            if (isBiomeOpen) {
                biomePopup.updateHover(touchPos.x, touchPos.y);
            }

            if (justTouched) {
                if (isShopOpen && currentProfileReference != null) {
                    boolean handled = shopPopup.handleInput(touchPos.x, touchPos.y, currentProfileReference);
                    if (handled) return;
                }

                if (isBiomeOpen) {
                    io.github.fishing_away.core.Biome selected = biomePopup.checkClick(touchPos.x, touchPos.y);
                    if (selected != null) {
                        io.github.fishing_away.core.Biome.setBiome(selected);
                        isBiomeOpen = false;
                        return;
                    }
                }
                handlePopupCloseClick(touchPos.x, touchPos.y);
                return;
            }
        }

        if (!isAnyPopupOpen()) {
            if (justTouched) {
                if (settingsHover) visualSettingsDown = true;
                if (biomeBtnHover) visualBiomeDown = true;
                if (shopBtnHover) visualShopDown = true;
            }

            if (!isTouched) {
                if (visualSettingsDown) {
                    if (settingsHover) isSettingsOpen = !isSettingsOpen;
                    visualSettingsDown = false;
                }
                if (visualBiomeDown) {
                    if (biomeBtnHover) isBiomeOpen = true;
                    visualBiomeDown = false;
                }
                if (visualShopDown) {
                    if (shopBtnHover) {
                        if (!isShopOpen && storeSound != null) storeSound.play(0.4f);
                        isShopOpen = true;
                    }
                    visualShopDown = false;
                }
            }
        } else {
            visualSettingsDown = false;
            visualBiomeDown = false;
            visualShopDown = false;
        }
    }

    private void handlePopupCloseClick(float x, float y) {
        if (isSettingsOpen) {
            if (!settingsPopup.contains(x, y) && !settingsBtnBounds.contains(x, y)) {
                isSettingsOpen = false;
            }
        } else if (isShopOpen) {
            if (!shopPopup.contains(x, y) && !shopBtnBounds.contains(x, y)) {
                isShopOpen = false;
            }
        } else if (isBiomeOpen) {
            if (!biomePopup.contains(x, y) && !biomeBtnBounds.contains(x, y)) {
                isBiomeOpen = false;
            }
        }
    }

    /**
     * Handles the logic when the ESC key is pressed.
     * If any popup is open, it closes all of them.
     * If no popup is open, it opens the settings menu.
     */
    public void handleEscape() {
        if (isAnyPopupOpen()) {
            isSettingsOpen = false;
            isShopOpen = false;
            isBiomeOpen = false;
        } else {
            isSettingsOpen = true;
        }
    }

    public void toggleSettings() {
        isSettingsOpen = !isSettingsOpen;
    }

    public void draw(SpriteBatch batch, Player profile) {
        this.currentProfileReference = profile;

        uiCamera.update();
        batch.setProjectionMatrix(uiCamera.combined);
        batch.begin();

        drawStats(batch, profile);
        drawButtons(batch);

        batch.end();
    }

    public void drawOverlay(SpriteBatch batch, ShapeRenderer shape) {
        if (!isAnyPopupOpen()) return;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        shape.setProjectionMatrix(uiCamera.combined);
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0, 0, 0, 0.6f);
        shape.rect(0, 0, GameConstants.VIRTUAL_WIDTH, GameConstants.VIRTUAL_HEIGHT);
        shape.end();

        batch.setProjectionMatrix(uiCamera.combined);
        batch.begin();
        if (isSettingsOpen) {
            settingsPopup.draw(batch);
        } else if (isShopOpen) {
            shopPopup.draw(batch, currentProfileReference);
        } else if (isBiomeOpen) {
            biomePopup.draw(batch);
        }
        batch.end();
    }

    private void drawStats(SpriteBatch batch, Player profile) {
        float startY = GameConstants.VIRTUAL_HEIGHT - UI_MARGIN_TOP;
        float currentY = startY;
        drawStatRow(batch, currentY, uiGoldIcon, String.valueOf(profile.getGold()));
        currentY -= (UI_CONTAINER_HEIGHT + 10f);
        String fishText = profile.getFishCount() + "/" + profile.getBagCapacity();
        drawStatRow(batch, currentY, uiFishIcon, fishText);
    }

    private void drawStatRow(SpriteBatch batch, float topY, Texture icon, String text) {
        if (uiContainerTex != null) {
            batch.draw(uiContainerTex, UI_MARGIN_LEFT, topY - UI_CONTAINER_HEIGHT, UI_CONTAINER_WIDTH, UI_CONTAINER_HEIGHT);

            if (icon != null) {
                float iconY = topY - UI_CONTAINER_HEIGHT + (UI_CONTAINER_HEIGHT - UI_ICON_SIZE) / 2f;
                batch.draw(icon, UI_MARGIN_LEFT + 8f, iconY, UI_ICON_SIZE, UI_ICON_SIZE);
            }

            glyphLayout.setText(uiFont, text);
            float textY = topY - UI_CONTAINER_HEIGHT + (UI_CONTAINER_HEIGHT + glyphLayout.height) / 2f - 2f;
            uiFont.setColor(Color.WHITE);
            uiFont.draw(batch, text, UI_MARGIN_LEFT + 8f + UI_ICON_SIZE + 10f, textY);
        }
    }

    private void drawButtons(SpriteBatch batch) {
        Texture setTex = (visualSettingsDown || isSettingsOpen) ? settingsPressedTex : settingsUnpressedTex;
        if (setTex != null) {
            batch.draw(setTex, settingsBtnBounds.x, settingsBtnBounds.y, settingsBtnBounds.width, settingsBtnBounds.height);
        }

        if (biomeBtnTex != null) {
            if (visualBiomeDown || isBiomeOpen) batch.setColor(0.7f, 0.7f, 0.7f, 1f);
            batch.draw(biomeBtnTex, biomeBtnBounds.x, biomeBtnBounds.y, biomeBtnBounds.width, biomeBtnBounds.height);
            batch.setColor(Color.WHITE);
        }

        if (shopBtnTex != null) {
            if (visualShopDown || isShopOpen) batch.setColor(0.7f, 0.7f, 0.7f, 1f);
            batch.draw(shopBtnTex, shopBtnBounds.x, shopBtnBounds.y, shopBtnBounds.width, shopBtnBounds.height);
            batch.setColor(Color.WHITE);
        }
    }

    public boolean isAnyPopupOpen() {
        return isSettingsOpen || isShopOpen || isBiomeOpen;
    }

    public boolean isSettingsOpen() {
        return isSettingsOpen;
    }

    public boolean isHoveringAny() {
        if (isBiomeOpen) return biomePopup.isHovering();
        if (isShopOpen) return shopPopup.isHovering();
        if (isSettingsOpen) return false;

        return settingsHover || biomeBtnHover || shopBtnHover;
    }

    public void resize() {
        uiCamera.viewportWidth = GameConstants.VIRTUAL_WIDTH;
        uiCamera.viewportHeight = GameConstants.VIRTUAL_HEIGHT;
        uiCamera.update();
        if (settingsPopup != null) {
            settingsPopup.updateLayout(GameConstants.VIRTUAL_WIDTH, GameConstants.VIRTUAL_HEIGHT);
        }
        if (shopPopup != null) {
            shopPopup.updateLayout(GameConstants.VIRTUAL_WIDTH, GameConstants.VIRTUAL_HEIGHT);
        }
        if (biomePopup != null) {
            biomePopup.updateLayout(GameConstants.VIRTUAL_WIDTH, GameConstants.VIRTUAL_HEIGHT);
        }
    }
}
