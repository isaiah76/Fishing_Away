package io.github.fishing_away.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import io.github.fishing_away.GameAssetManager;
import io.github.fishing_away.AssetPaths;
import io.github.fishing_away.GameConstants;
import io.github.fishing_away.Main;

public class LoadingScreen implements Screen {
    private final Main game;
    private final GameAssetManager assetManager;
    private final ShapeRenderer shape;
    private BitmapFont loadingFont;

    public LoadingScreen(Main game) {
        this.game = game;
        this.assetManager = game.assetManager;
        this.shape = game.shape;
    }

    @Override
    public void show() {
        assetManager.loadFont(AssetPaths.FONT_BAIT_COUNT, AssetPaths.FONT_ABADDON_TTF, 24, Color.WHITE, 1, Color.BLACK);
        assetManager.finishLoading();
        loadingFont = assetManager.getFont(AssetPaths.FONT_BAIT_COUNT);
        assetManager.loadGameAssets();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.05f, 0.05f, 0.1f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        boolean loadingComplete = assetManager.update();
        float progress = assetManager.getProgress();
        float barWidth = GameConstants.VIRTUAL_WIDTH * 0.6f;
        float barHeight = 30f;
        float barX = (GameConstants.VIRTUAL_WIDTH - barWidth) / 2f;
        float barY = (GameConstants.VIRTUAL_HEIGHT - barHeight) / 2f;
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shape.setProjectionMatrix(game.batch.getProjectionMatrix());
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(Color.DARK_GRAY);
        shape.rect(barX, barY, barWidth, barHeight);
        shape.setColor(Color.CYAN);
        shape.rect(barX, barY, barWidth * progress, barHeight);
        shape.end();
        game.batch.begin();
        String text = "Loading... " + (int) (progress * 100) + "%";
        GlyphLayout layout = new GlyphLayout(loadingFont, text);
        loadingFont.draw(game.batch, layout, (GameConstants.VIRTUAL_WIDTH - layout.width) / 2f, barY + barHeight + 40);
        game.batch.end();

        if (loadingComplete) {
            game.setScreen(new SurfaceScreen(game));
        }
    }

    @Override
    public void resize(int width, int height) {
        game.batch.getProjectionMatrix().setToOrtho2D(0, 0, GameConstants.VIRTUAL_WIDTH, GameConstants.VIRTUAL_HEIGHT);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
        loadingFont = null;
    }

    @Override
    public void dispose() {
    }
}
