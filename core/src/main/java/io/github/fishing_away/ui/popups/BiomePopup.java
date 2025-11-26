package io.github.fishing_away.ui.popups;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import io.github.fishing_away.core.Biome;

public class BiomePopup {
    private final Texture panelTex;
    private final Texture coralTex;
    private final Texture lagoonTex;
    private final Texture kelpTex;
    private final Texture coralHoverTex;
    private final Texture lagoonHoverTex;
    private final Texture kelpHoverTex;
    private final BitmapFont font;
    private final GlyphLayout layout;
    private final Rectangle mainBounds = new Rectangle();
    private final Rectangle coralBounds = new Rectangle();
    private final Rectangle lagoonBounds = new Rectangle();
    private final Rectangle kelpBounds = new Rectangle();
    private boolean layoutValid = false;
    private Biome hoveredBiome = null;

    public BiomePopup(Texture panelTex,
                      Texture coralTex, Texture lagoonTex, Texture kelpTex,
                      Texture coralHoverTex, Texture lagoonHoverTex, Texture kelpHoverTex,
                      BitmapFont font) {
        this.panelTex = panelTex;
        this.coralTex = coralTex;
        this.lagoonTex = lagoonTex;
        this.kelpTex = kelpTex;
        this.coralHoverTex = coralHoverTex;
        this.lagoonHoverTex = lagoonHoverTex;
        this.kelpHoverTex = kelpHoverTex;
        this.font = font;
        this.layout = new GlyphLayout();
    }

    public void updateLayout(float virtualWidth, float virtualHeight) {
        float cardWidth = virtualWidth * 0.24f;
        float cardHeight = virtualHeight * 0.75f;
        float spacing = virtualWidth * 0.04f;
        float totalContentWidth = (cardWidth * 3) + (spacing * 2);
        float startX = (virtualWidth - totalContentWidth) / 2f;
        float startY = (virtualHeight - cardHeight) / 2f;
        lagoonBounds.set(startX, startY, cardWidth, cardHeight);
        coralBounds.set(startX + cardWidth + spacing, startY, cardWidth, cardHeight);
        kelpBounds.set(startX + (cardWidth + spacing) * 2, startY, cardWidth, cardHeight);
        mainBounds.set(startX, startY, totalContentWidth, cardHeight);
        layoutValid = true;
    }

    public void updateHover(float mouseX, float mouseY) {
        hoveredBiome = checkClick(mouseX, mouseY);
    }

    public boolean isHovering() {
        return hoveredBiome != null;
    }

    public void draw(SpriteBatch batch) {
        if (!layoutValid) return;
        drawBiomeOption(batch, lagoonTex, lagoonHoverTex, lagoonBounds, "Lagoon", Biome.BLUELAGOON);
        drawBiomeOption(batch, coralTex, coralHoverTex, coralBounds, "Coral", Biome.CORALREEF);
        drawBiomeOption(batch, kelpTex, kelpHoverTex, kelpBounds, "Kelp", Biome.KELPFOREST);
        String title = "Select a biome";
        layout.setText(font, title);
        float titleX = mainBounds.x + (mainBounds.width - layout.width) / 2f;
        float titleY = mainBounds.y + mainBounds.height + 60f;
        font.setColor(Color.WHITE);
        font.draw(batch, title, titleX, titleY);
    }

    private void drawBiomeOption(SpriteBatch batch, Texture tex, Texture hoverTex, Rectangle bounds, String name, Biome biome) {
        if (tex != null) {
            batch.draw(tex, bounds.x, bounds.y, bounds.width, bounds.height);
        }

        if (hoveredBiome == biome && hoverTex != null) {
            batch.draw(hoverTex, bounds.x, bounds.y, bounds.width, bounds.height);
        }

        layout.setText(font, name);
        float textX = bounds.x + (bounds.width - layout.width) / 2f;
        float textY = bounds.y - 20f;
        font.setColor(Color.WHITE);
        font.draw(batch, name, textX, textY);
    }

    public Biome checkClick(float x, float y) {
        if (lagoonBounds.contains(x, y)) return Biome.BLUELAGOON;
        if (coralBounds.contains(x, y)) return Biome.CORALREEF;
        if (kelpBounds.contains(x, y)) return Biome.KELPFOREST;
        return null;
    }

    public boolean contains(float x, float y) {
        return mainBounds.contains(x, y);
    }
}
