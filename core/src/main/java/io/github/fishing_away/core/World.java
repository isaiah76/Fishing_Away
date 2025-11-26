package io.github.fishing_away.core;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.fishing_away.GameConstants;

public class World {
    private final OrthographicCamera camera;
    private final OrthographicCamera uiCamera;
    private Biome currentBiome = null;
    private Texture waterTex = null;
    private Texture sandTex = null;

    public World() {
        this.camera = new OrthographicCamera();
        this.camera.setToOrtho(false, GameConstants.VIRTUAL_WIDTH, GameConstants.VIRTUAL_HEIGHT);

        this.uiCamera = new OrthographicCamera();
        this.uiCamera.setToOrtho(false, GameConstants.VIRTUAL_WIDTH, GameConstants.VIRTUAL_HEIGHT);
    }

    public void setBiome(Biome biome, Texture waterTex, Texture sandTex, Texture bgTex) {
        this.currentBiome = biome;
        this.waterTex = waterTex;
        this.sandTex = sandTex;
        if (this.sandTex != null) {
            this.sandTex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        }
    }

    public void drawSand(SpriteBatch batch) {
        if (sandTex != null) {
            float sandScale = (float) getVirtualWidth() / sandTex.getWidth();
            float drawW = sandTex.getWidth() * sandScale;
            float drawH = sandTex.getHeight() * sandScale;
            float x = camera.position.x - drawW / 2f;
            batch.draw(sandTex, x, GameConstants.WORLD_BOTTOM, drawW, drawH);
        }
    }

    public void drawWaterOverlay(SpriteBatch batch) {
        if (waterTex != null) {
            float tileW = waterTex.getWidth() * GameConstants.WATER_SCALE;
            float tileH = waterTex.getHeight() * GameConstants.WATER_SCALE;
            batch.setColor(1f, 1f, 1f, GameConstants.WATER_ALPHA);

            float camLeft = camera.position.x - getVirtualWidth() / 2f;
            float camRight = camera.position.x + getVirtualWidth() / 2f;
            float camBottom = camera.position.y - getVirtualHeight() / 2f;
            float camTop = camera.position.y + getVirtualHeight() / 2f;

            float startX = (float) Math.floor(camLeft / tileW) * tileW;
            float startY = (float) Math.floor(camBottom / tileH) * tileH;

            for (float x = startX; x < camRight; x += tileW) {
                for (float y = startY; y < camTop; y += tileH) {
                    batch.draw(waterTex, x, y, tileW, tileH);
                }
            }
            batch.setColor(1f, 1f, 1f, 1f);
        }
    }

    public void dispose() {
        waterTex = null;
        sandTex = null;
    }

    public OrthographicCamera getCamera() {
        return camera;
    }

    public OrthographicCamera getUiCamera() {
        return uiCamera;
    }

    public Biome getCurrentBiome() {
        return currentBiome;
    }

    public int getVirtualWidth() {
        return GameConstants.VIRTUAL_WIDTH;
    }

    public int getVirtualHeight() {
        return GameConstants.VIRTUAL_HEIGHT;
    }
}
