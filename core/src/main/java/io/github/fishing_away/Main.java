package io.github.fishing_away;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import io.github.fishing_away.core.Biome;
import io.github.fishing_away.core.Player;
import io.github.fishing_away.screens.MainMenuScreen;

public class Main extends Game {
    public SpriteBatch batch;
    public ShapeRenderer shape;
    public GameAssetManager assetManager;
    public Player player;

    @Override
    public void create() {
        batch = new SpriteBatch();
        shape = new ShapeRenderer();
        assetManager = GameAssetManager.getInstance();
        assetManager.loadMainMenuAssets();
        assetManager.finishLoading();
        player = new Player();
        if (Biome.getCurrentBiome() == null) Biome.setBiome(Biome.BLUELAGOON);
        this.setScreen(new MainMenuScreen(this));
    }

    @Override
    public void dispose() {
        batch.dispose();
        shape.dispose();
        assetManager.dispose();
        super.dispose();
    }

    @Override
    public void render() {
        super.render();
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
    }

    @Override
    public void pause() {
        super.pause();
    }

    @Override
    public void resume() {
        super.resume();
    }
}
