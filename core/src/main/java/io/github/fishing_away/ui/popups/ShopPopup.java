package io.github.fishing_away.ui.popups;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import java.util.ArrayList;
import io.github.fishing_away.AssetPaths;
import io.github.fishing_away.GameAssetManager;
import io.github.fishing_away.core.Player;

public class ShopPopup {
    private final Texture panelTex;
    private final BitmapFont font;
    private final GlyphLayout layout;
    private final Rectangle bounds;
    private boolean layoutValid = false;
    private final Texture cartBtnTex;
    private final Texture upBtnTex;
    private final Texture cartBtnDisabledTex;
    private final Texture upBtnDisabledTex;
    private final Sound cashSound;
    private final Texture starTex;
    private final Texture starBlankTex;
    private final Texture bag1, bag2, bag3;
    private final Texture rod1, rod2, rod3;
    private final Texture bait1, bait2, bait3;
    private final ArrayList<Integer> itemIds;
    private final ArrayList<Rectangle> rowBounds;
    private final ArrayList<Rectangle> btnBounds;

    private int hoverIndex = -1;

    public ShopPopup(GameAssetManager assetManager, BitmapFont font) {
        this.panelTex = assetManager.getTexture(AssetPaths.SHOP_PANEL);
        this.font = font;
        this.layout = new GlyphLayout();
        this.bounds = new Rectangle();
        this.cartBtnTex = assetManager.getTexture(AssetPaths.SHOP_CART_BTN);
        this.upBtnTex = assetManager.getTexture(AssetPaths.SHOP_UP_BTN);
        this.cartBtnDisabledTex = assetManager.getTexture(AssetPaths.SHOP_CART_BTN_DISABLED);
        this.upBtnDisabledTex = assetManager.getTexture(AssetPaths.SHOP_UP_BTN_DISABLED);
        this.cashSound = assetManager.getSound(AssetPaths.SOUND_CASH);
        this.starTex = assetManager.getTexture(AssetPaths.SHOP_STAR);
        this.starBlankTex = assetManager.getTexture(AssetPaths.SHOP_STAR_BLANK);
        this.bag1 = assetManager.getTexture(AssetPaths.SHOP_BAG_1);
        this.bag2 = assetManager.getTexture(AssetPaths.SHOP_BAG_2);
        this.bag3 = assetManager.getTexture(AssetPaths.SHOP_BAG_3);
        this.rod1 = assetManager.getTexture(AssetPaths.SHOP_ROD_1);
        this.rod2 = assetManager.getTexture(AssetPaths.SHOP_ROD_2);
        this.rod3 = assetManager.getTexture(AssetPaths.SHOP_ROD_3);
        this.bait1 = assetManager.getTexture(AssetPaths.BAIT_1);
        this.bait2 = assetManager.getTexture(AssetPaths.BAIT_2);
        this.bait3 = assetManager.getTexture(AssetPaths.BAIT_3);
        this.itemIds = new ArrayList<>();
        this.rowBounds = new ArrayList<>();
        this.btnBounds = new ArrayList<>();
        itemIds.add(0);
        itemIds.add(1);
        itemIds.add(2);
        itemIds.add(3);
        itemIds.add(4);

        for(int i=0; i<itemIds.size(); i++) {
            rowBounds.add(new Rectangle());
            btnBounds.add(new Rectangle());
        }
    }

    public void updateLayout(float virtualWidth, float virtualHeight) {
        if (panelTex == null) return;
        float maxW = virtualWidth * 1.0f;
        float maxH = virtualHeight * 0.92f;
        float texW = panelTex.getWidth();
        float texH = panelTex.getHeight();
        float scale = Math.min(maxW / texW, maxH / texH);
        float drawW = texW * scale;
        float drawH = texH * scale;
        float drawX = (virtualWidth - drawW) / 2f;
        float drawY = (virtualHeight - drawH) / 2f;
        bounds.set(drawX, drawY, drawW, drawH);

        float headerHeight = drawH * 0.12f;
        float gap = 0f;
        float itemHeight = drawH * 0.13f;
        float startY = drawY + drawH - headerHeight - itemHeight;

        for (int i = 0; i < itemIds.size(); i++) {
            Rectangle row = rowBounds.get(i);
            Rectangle btn = btnBounds.get(i);
            float rowWidth = drawW * 0.85f;
            float rowX = drawX + (drawW - rowWidth) / 2f + (drawW * 0.05f);
            row.set(rowX, startY, rowWidth, itemHeight);
            float btnSize = itemHeight * 0.55f;
            btn.set(row.x + row.width - btnSize - (10f * scale), row.y + (itemHeight - btnSize) / 2f, btnSize, btnSize);
            startY -= (itemHeight + gap);
        }

        layoutValid = true;
    }

    public void draw(SpriteBatch batch, Player profile) {
        if (!layoutValid || panelTex == null) return;

        batch.draw(panelTex, bounds.x, bounds.y, bounds.width, bounds.height);
        for (int i = 0; i < itemIds.size(); i++) {
            drawItem(batch, itemIds.get(i), i, profile);
        }
    }

    private void drawItem(SpriteBatch batch, int id, int index, Player profile) {
        Rectangle row = rowBounds.get(index);
        Rectangle btn = btnBounds.get(index);
        String name = "";
        String desc = "";
        int price = 0;
        Texture icon = null;
        boolean isMaxed = false;
        boolean isEquipment = false;
        int level = 1;

        if (id == 0) {
            name = "Normal Bait x1"; desc = "Basic worm."; price = 50; icon = bait1;
        }
        else if (id == 1) {
            name = "Good Bait x1"; desc = "Better fish."; price = 200; icon = bait2;
        }
        else if (id == 2) {
            name = "Super Bait x1"; desc = "Bigger fish."; price = 500; icon = bait3;
        }
        else if (id == 3) {
            isEquipment = true;
            level = profile.getBagLevel();
            icon = (level == 1) ? bag1 : (level == 2 ? bag2 : bag3);

            if (level >= 3) {
                isMaxed = true; name = "Super Bag"; desc = "Max Capacity!";
            } else {
                name = (level == 1) ? "Normal Bag" : "Good Bag";
                desc = "Upgrade Size";
                price = (level == 1) ? 800 : 2500;
            }
        }
        else if (id == 4) {
            isEquipment = true;
            level = profile.getRodLevel();
            icon = (level == 1) ? rod1 : (level == 2 ? rod2 : rod3);

            if (level >= 3) {
                isMaxed = true; name = "Super Rod"; desc = "Max Depth!";
            } else {
                name = (level == 1) ? "Normal Rod" : "Good Rod";
                desc = "Go Deeper";
                price = (level == 1) ? 1200 : 3500;
            }
        }

        if (icon != null) {
            float iconSize = row.height * 0.65f;
            batch.draw(icon, row.x, row.y + (row.height - iconSize)/2f, iconSize, iconSize);
        }

        float textX = row.x + row.height * 0.85f;
        float textY = row.y + row.height * 0.80f;
        float spacingY = row.height * 0.25f;

        font.getData().setScale(0.75f);
        font.draw(batch, name, textX, textY);

        font.getData().setScale(0.50f);
        font.setColor(Color.DARK_GRAY);
        font.draw(batch, desc, textX, textY - spacingY);
        font.getData().setScale(1f);

        if (isMaxed) {
            font.setColor(Color.GREEN);
            font.draw(batch, "MAXED", textX, textY - (spacingY * 2f));
        } else {
            font.setColor(Color.GOLD);
            font.draw(batch, price + " G", textX, textY - (spacingY * 2f));
        }
        font.setColor(Color.WHITE);

        if (isEquipment) {
            float starSize = 20f;
            float starX = textX + 180f;
            float starY = row.y + row.height * 0.35f;
            for (int s = 1; s <= 3; s++) {
                Texture st = (s <= level) ? starTex : starBlankTex;
                if (st != null) batch.draw(st, starX + ((s-1)*(starSize+3)), starY, starSize, starSize);
            }
        }

        if (!isMaxed) {
            boolean canAfford = profile.getGold() >= price;

            Texture btnTex;
            if (isEquipment) {
                btnTex = canAfford ? upBtnTex : upBtnDisabledTex;
            } else {
                btnTex = canAfford ? cartBtnTex : cartBtnDisabledTex;
            }

            if (btnTex != null) {
                batch.draw(btnTex, btn.x, btn.y, btn.width, btn.height);
            }
        }
    }

    public void handleHover(float x, float y) {
        hoverIndex = -1;
        if (!layoutValid) return;

        for (int i = 0; i < itemIds.size(); i++) {
            if (btnBounds.get(i).contains(x, y)) {
                hoverIndex = i;
                return;
            }
        }
    }

    public boolean isHovering() {
        return hoverIndex != -1;
    }

    public boolean handleInput(float x, float y, Player profile) {
        for (int i = 0; i < itemIds.size(); i++) {
            if (btnBounds.get(i).contains(x, y)) {
                processPurchase(itemIds.get(i), profile);
                return true;
            }
        }
        return false;
    }

    private void processPurchase(int id, Player p) {
        boolean success = false;
        if (id == 0) {
            if (p.getGold() >= 50) { p.addGold(-50); p.getBaitAmounts()[0]++; success = true; }
        }
        else if (id == 1) {
            if (p.getGold() >= 200) { p.addGold(-200); p.getBaitAmounts()[1]++; success = true; }
        }
        else if (id == 2) {
            if (p.getGold() >= 500) { p.addGold(-500); p.getBaitAmounts()[2]++; success = true; }
        }
        else if (id == 3) {
            int lvl = p.getBagLevel();
            if (lvl < 3) {
                int cost = (lvl == 1) ? 800 : 2500;
                if (p.getGold() >= cost) { p.addGold(-cost); p.upgradeBag(); success = true; }
            }
        }
        else if (id == 4) {
            int lvl = p.getRodLevel();
            if (lvl < 3) {
                int cost = (lvl == 1) ? 1200 : 3500;
                if (p.getGold() >= cost) { p.addGold(-cost); p.upgradeRod(); success = true; }
            }
        }

        if (success) {
            cashSound.play();
        }
    }

    public boolean contains(float x, float y) {
        return bounds.contains(x, y);
    }
}
