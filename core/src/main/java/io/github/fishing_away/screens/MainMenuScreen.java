package io.github.fishing_away.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.MathUtils;
import io.github.fishing_away.GameAssetManager;
import io.github.fishing_away.AssetPaths;
import io.github.fishing_away.Main;
import io.github.fishing_away.GameConstants;

public class MainMenuScreen implements Screen {
    private final Main game;
    private final GameAssetManager assetManager;
    private final OrthographicCamera uiCamera;
    private Texture bgLayer1;
    private Texture bgLayer2;
    private Texture bgLayer3;
    private Texture bgLayer4;
    private Texture titleTex;
    private Texture startUnpressed, startHovered;
    private Texture exitUnpressed, exitHovered;
    private Texture musicUnpressedTex, musicPressedTex;
    private Rectangle musicBounds = new Rectangle();
    private boolean musicMuted = false;
    private Vector2 titlePos = new Vector2();
    private float titleScale = 0.85f;
    private Rectangle startBounds = new Rectangle();
    private Rectangle exitBounds = new Rectangle();
    private float buttonScale = 0.9f;
    private boolean startHover = false;
    private boolean exitHover = false;
    private boolean musicHover = false;
    private Vector3 touchPos = new Vector3();
    private Music menuMusic;
    private float currentVolume = 0f;
    private final float TARGET_VOLUME = 0.6f;
    private final float AUDIO_FADE_SPEED = 0.2f;
    private float time = 0f;
    private boolean cursorIsHand = false;
    private static final float MUSIC_ICON_SCALE = 4.0f;

    public MainMenuScreen(Main game) {
        this.game = game;
        this.assetManager = game.assetManager;
        this.uiCamera = new OrthographicCamera();
        this.uiCamera.setToOrtho(false, GameConstants.VIRTUAL_WIDTH, GameConstants.VIRTUAL_HEIGHT);
    }

    @Override
    public void show() {
        bgLayer1 = getTexture(AssetPaths.MENU_BG_LAYER_1);
        bgLayer2 = getTexture(AssetPaths.MENU_BG_LAYER_2);
        bgLayer3 = getTexture(AssetPaths.MENU_BG_LAYER_3);
        bgLayer4 = getTexture(AssetPaths.MENU_BG_LAYER_4);

        titleTex = getTexture(AssetPaths.MENU_TITLE);
        startUnpressed = getTexture(AssetPaths.MENU_START_UNPRESSED);
        startHovered = getTexture(AssetPaths.MENU_START_HOVER);
        exitUnpressed = getTexture(AssetPaths.MENU_EXIT_UNPRESSED);
        exitHovered = getTexture(AssetPaths.MENU_EXIT_HOVER);

        musicUnpressedTex = getTexture(AssetPaths.MENU_MUSIC_UNPRESSED);
        musicPressedTex = getTexture(AssetPaths.MENU_MUSIC_PRESSED);

        float centerX = GameConstants.VIRTUAL_WIDTH * 0.5f;
        float titleWidth = (titleTex != null) ? titleTex.getWidth() * titleScale : 0f;
        titlePos.x = centerX - titleWidth * 0.5f;
        titlePos.y = GameConstants.VIRTUAL_HEIGHT * 0.72f;

        float btnW = (startUnpressed != null) ? startUnpressed.getWidth() * buttonScale : 200f * buttonScale;
        float btnH = (startUnpressed != null) ? startUnpressed.getHeight() * buttonScale : 64f * buttonScale;

        float startX = centerX - btnW * 0.5f;
        float startY = GameConstants.VIRTUAL_HEIGHT * 0.42f;
        startBounds.set(startX, startY - btnH, btnW, btnH);

        float exitX = centerX - btnW * 0.5f;
        float exitY = GameConstants.VIRTUAL_HEIGHT * 0.28f;
        exitBounds.set(exitX, exitY - btnH, btnW, btnH);

        float margin = 12f;
        float musicW = (musicUnpressedTex != null) ? musicUnpressedTex.getWidth() * MUSIC_ICON_SCALE : 48f * MUSIC_ICON_SCALE;
        float musicH = (musicUnpressedTex != null) ? musicUnpressedTex.getHeight() * MUSIC_ICON_SCALE : 48f * MUSIC_ICON_SCALE;
        float musicX = GameConstants.VIRTUAL_WIDTH - musicW - margin;
        float musicY = margin;
        musicBounds.set(musicX, musicY, musicW, musicH);
        menuMusic = assetManager.getMusic(AssetPaths.MUSIC_MENU);
        if (menuMusic != null) {
            menuMusic.setLooping(true);
            currentVolume = 0f;
            menuMusic.setVolume(0f);
            menuMusic.play();
        }
        time = 0f;
        cursorIsHand = false;
        setCursor(Cursor.SystemCursor.Arrow);
    }

    @Override
    public void render(float delta) {
        time += delta;

        if (menuMusic != null && currentVolume < TARGET_VOLUME) {
            currentVolume += AUDIO_FADE_SPEED * delta;
            if (currentVolume > TARGET_VOLUME) currentVolume = TARGET_VOLUME;
        }
        if (menuMusic != null) {
            if (musicMuted) {
                menuMusic.setVolume(0f);
            } else {
                menuMusic.setVolume(currentVolume);
            }
        }

        handleInput();
        Gdx.gl.glClearColor(0.06f, 0.14f, 0.22f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        uiCamera.update();
        game.batch.setProjectionMatrix(uiCamera.combined);
        game.batch.begin();
        float amp = GameConstants.VIRTUAL_WIDTH * 0.02f;
        float off1 = MathUtils.sin(time * 2f) * amp * 0.6f;
        float off2 = MathUtils.sin(time * 1.5f) * amp * 0.3f;
        drawLayerFixed(bgLayer4);
        drawLayerFixed(bgLayer3);
        drawLayerStretched(bgLayer2, off2);
        drawLayerStretched(bgLayer1, off1);
        if (titleTex != null) {
            game.batch.setColor(1f, 1f, 1f, 1f);
            game.batch.draw(titleTex,
                titlePos.x,
                titlePos.y - titleTex.getHeight() * titleScale,
                titleTex.getWidth() * titleScale,
                titleTex.getHeight() * titleScale);
        }

        Texture startTex = (startHover && startHovered != null) ? startHovered : startUnpressed;
        if (startTex != null) {
            game.batch.draw(startTex,
                startBounds.x,
                startBounds.y,
                startBounds.width,
                startBounds.height);
        }

        Texture exitTex = (exitHover && exitHovered != null) ? exitHovered : exitUnpressed;
        if (exitTex != null) {
            game.batch.draw(exitTex,
                exitBounds.x,
                exitBounds.y,
                exitBounds.width,
                exitBounds.height);
        }

        Texture musicTex = (musicMuted && musicPressedTex != null) ? musicPressedTex : musicUnpressedTex;
        if (musicTex != null) {
            game.batch.draw(musicTex,
                musicBounds.x,
                musicBounds.y,
                musicBounds.width,
                musicBounds.height);
        }
        game.batch.setColor(Color.WHITE);
        game.batch.end();

        boolean shouldBeHand = startHover || exitHover || musicHover;
        if (shouldBeHand != cursorIsHand) {
            cursorIsHand = shouldBeHand;
            setCursor(cursorIsHand ? Cursor.SystemCursor.Hand : Cursor.SystemCursor.Arrow);
        }
    }

    private void drawLayerStretched(Texture tex, float offsetX) {
        if (tex == null) return;
        float drawX = offsetX;
        float drawY = 0f;
        float drawW = GameConstants.VIRTUAL_WIDTH;
        float drawH = GameConstants.VIRTUAL_HEIGHT;
        game.batch.draw(tex, drawX, drawY, drawW, drawH);
    }

    private void drawLayerFixed(Texture tex) {
        if (tex == null) return;
        game.batch.draw(tex, 0f, 0f, GameConstants.VIRTUAL_WIDTH, GameConstants.VIRTUAL_HEIGHT);
    }

    private void handleInput() {
        touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        uiCamera.unproject(touchPos);

        startHover = startBounds.contains(touchPos.x, touchPos.y);
        exitHover = exitBounds.contains(touchPos.x, touchPos.y);
        musicHover = musicBounds.contains(touchPos.x, touchPos.y);

        if (Gdx.input.justTouched()) {
            if (startHover) {
                setCursor(Cursor.SystemCursor.Arrow);
                game.setScreen(new LoadingScreen(game));
                return;
            } else if (exitHover) {
                setCursor(Cursor.SystemCursor.Arrow);
                Gdx.app.exit();
                return;
            } else if (musicHover) {
                musicMuted = !musicMuted;
                if (menuMusic != null) {
                    if (musicMuted) menuMusic.setVolume(0f);
                    else menuMusic.setVolume(currentVolume);
                }
                return;
            }
        }
    }

    private Texture getTexture(String path) {
            return assetManager.getTexture(path);
    }


    private void setCursor(Cursor.SystemCursor sysCursor) {
            Gdx.graphics.setSystemCursor(sysCursor);
    }

    @Override
    public void resize(int width, int height) {
        uiCamera.setToOrtho(false, GameConstants.VIRTUAL_WIDTH, GameConstants.VIRTUAL_HEIGHT);

        if (musicUnpressedTex != null) {
            float margin = 12f;
            float musicW = musicUnpressedTex.getWidth() * MUSIC_ICON_SCALE;
            float musicH = musicUnpressedTex.getHeight() * MUSIC_ICON_SCALE;
            float musicX = GameConstants.VIRTUAL_WIDTH - musicW - margin;
            float musicY = margin;
            musicBounds.set(musicX, musicY, musicW, musicH);
        }
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
        setCursor(Cursor.SystemCursor.Arrow);

        if (menuMusic != null) {
            menuMusic.stop();
        }
    }

    @Override
    public void dispose() {
    }
}
