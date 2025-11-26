package io.github.fishing_away.ui.popups;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public class SettingsPopup {
    private final Texture panelTexture;
    private final Rectangle bounds;

    public SettingsPopup(Texture panelTexture) {
        this.panelTexture = panelTexture;
        this.bounds = new Rectangle();
    }

    public void updateLayout(float virtualWidth, float virtualHeight) {
        if (panelTexture != null) {
            float pW = panelTexture.getWidth();
            float pH = panelTexture.getHeight();
            bounds.set((virtualWidth - pW) / 2f, (virtualHeight - pH) / 2f, pW, pH);
        } else {
            float w = virtualWidth * 0.5f;
            float h = virtualHeight * 0.5f;
            bounds.set((virtualWidth - w) / 2f, (virtualHeight - h) / 2f, w, h);
        }
    }

    public void draw(SpriteBatch batch) {
        if (panelTexture != null) {
            batch.draw(panelTexture, bounds.x, bounds.y, bounds.width, bounds.height);
        }
    }

    public boolean contains(float x, float y) {
        return bounds.contains(x, y);
    }

    public Rectangle getBounds() {
        return bounds;
    }
}
