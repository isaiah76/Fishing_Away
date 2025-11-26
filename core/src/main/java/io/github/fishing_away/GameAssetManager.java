package io.github.fishing_away;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.TextureLoader;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGeneratorLoader;
import com.badlogic.gdx.graphics.g2d.freetype.FreetypeFontLoader;
import com.badlogic.gdx.graphics.Color;
import io.github.fishing_away.core.Biome;

public class GameAssetManager {
    private static final GameAssetManager instance = new GameAssetManager();
    private final AssetManager manager;

    private GameAssetManager() {
        manager = new AssetManager();
        InternalFileHandleResolver resolver = new InternalFileHandleResolver();
        manager.setLoader(Texture.class, new TextureLoader(resolver));
        manager.setLoader(FreeTypeFontGenerator.class, new FreeTypeFontGeneratorLoader(resolver));
        manager.setLoader(BitmapFont.class, ".ttf", new FreetypeFontLoader(resolver));
    }

    public static GameAssetManager getInstance() {
        return instance;
    }

    public void loadMainMenuAssets() {
        loadFont(AssetPaths.FONT_FIBBERISH_TITLE, AssetPaths.FONT_FIBBERISH_TTF, 64, Color.WHITE, 2, Color.BLACK);
        manager.load(AssetPaths.MUSIC_MENU, Music.class);
        manager.load(AssetPaths.MENU_TITLE, Texture.class);
        manager.load(AssetPaths.MENU_START_UNPRESSED, Texture.class);
        manager.load(AssetPaths.MENU_START_HOVER, Texture.class);
        manager.load(AssetPaths.MENU_EXIT_UNPRESSED, Texture.class);
        manager.load(AssetPaths.MENU_EXIT_HOVER, Texture.class);
        manager.load(AssetPaths.MENU_MUSIC_UNPRESSED, Texture.class);
        manager.load(AssetPaths.MENU_MUSIC_PRESSED, Texture.class);
        manager.load(AssetPaths.MENU_BG_LAYER_1, Texture.class);
        manager.load(AssetPaths.MENU_BG_LAYER_2, Texture.class);
        manager.load(AssetPaths.MENU_BG_LAYER_3, Texture.class);
        manager.load(AssetPaths.MENU_BG_LAYER_4, Texture.class);
    }

    public void loadGameAssets() {
        manager.load(AssetPaths.PLAYER_IDLE_1, Texture.class);
        manager.load(AssetPaths.PLAYER_IDLE_2, Texture.class);
        manager.load(AssetPaths.PLAYER_IDLE_3, Texture.class);
        manager.load(AssetPaths.PLAYER_IDLE_4, Texture.class);
        manager.load(AssetPaths.PLAYER_WALK_1, Texture.class);
        manager.load(AssetPaths.PLAYER_WALK_2, Texture.class);
        manager.load(AssetPaths.PLAYER_WALK_3, Texture.class);
        manager.load(AssetPaths.PLAYER_WALK_4, Texture.class);
        manager.load(AssetPaths.PLAYER_WALK_5, Texture.class);
        manager.load(AssetPaths.PLAYER_WALK_6, Texture.class);
        manager.load(AssetPaths.PLAYER_WALK_7, Texture.class);
        manager.load(AssetPaths.PLAYER_WALK_8, Texture.class);
        manager.load(AssetPaths.HOOK, Texture.class);
        manager.load(AssetPaths.ROPE, Texture.class);
        manager.load(AssetPaths.HOOK_UNPRESSED, Texture.class);
        manager.load(AssetPaths.HOOK_PRESSED, Texture.class);
        manager.load(AssetPaths.SETTINGS_UNPRESSED, Texture.class);
        manager.load(AssetPaths.SETTINGS_PRESSED, Texture.class);
        manager.load(AssetPaths.SETTINGS_PANEL, Texture.class);
        manager.load(AssetPaths.UI_CONTAINER, Texture.class);
        manager.load(AssetPaths.UI_GOLD, Texture.class);
        manager.load(AssetPaths.UI_BIOME_BTN, Texture.class);
        manager.load(AssetPaths.UI_SHOP_BTN, Texture.class);
        manager.load(AssetPaths.SHOP_PANEL, Texture.class);
        manager.load(AssetPaths.SHOP_CART_BTN, Texture.class);
        manager.load(AssetPaths.SHOP_UP_BTN, Texture.class);
        manager.load(AssetPaths.SHOP_CART_BTN_DISABLED, Texture.class);
        manager.load(AssetPaths.SHOP_UP_BTN_DISABLED, Texture.class);
        manager.load(AssetPaths.SHOP_STAR, Texture.class);
        manager.load(AssetPaths.SHOP_STAR_BLANK, Texture.class);
        manager.load(AssetPaths.SHOP_BAG_1, Texture.class);
        manager.load(AssetPaths.SHOP_BAG_2, Texture.class);
        manager.load(AssetPaths.SHOP_BAG_3, Texture.class);
        manager.load(AssetPaths.SHOP_ROD_1, Texture.class);
        manager.load(AssetPaths.SHOP_ROD_2, Texture.class);
        manager.load(AssetPaths.SHOP_ROD_3, Texture.class);
        manager.load(AssetPaths.BIOME_PREVIEW_CORAL, Texture.class);
        manager.load(AssetPaths.BIOME_PREVIEW_LAGOON, Texture.class);
        manager.load(AssetPaths.BIOME_PREVIEW_KELP, Texture.class);
        manager.load(AssetPaths.BIOME_CORAL_HOVER, Texture.class);
        manager.load(AssetPaths.BIOME_LAGOON_HOVER, Texture.class);
        manager.load(AssetPaths.BIOME_KELP_HOVER, Texture.class);
        manager.load(AssetPaths.DEPTH_FRAME, Texture.class);
        manager.load(AssetPaths.DEPTH_INDICATOR, Texture.class);
        manager.load(AssetPaths.BAIT_1, Texture.class);
        manager.load(AssetPaths.BAIT_2, Texture.class);
        manager.load(AssetPaths.BAIT_3, Texture.class);
        manager.load(AssetPaths.MEAT, Texture.class);
        manager.load(AssetPaths.FISH_ICON, Texture.class);
        manager.load(AssetPaths.BOAT_MAIN, Texture.class);
        manager.load(AssetPaths.BOAT_FRONT, Texture.class);
        manager.load(AssetPaths.BOAT_BACK, Texture.class);
        manager.load(AssetPaths.BUBBLES_1, Texture.class);
        manager.load(AssetPaths.BUBBLES_2, Texture.class);
        manager.load(AssetPaths.BUBBLES_3, Texture.class);
        manager.load(AssetPaths.BUBBLES_4_PULL, Texture.class);
        manager.load(AssetPaths.COIN_BAG, Texture.class);

        loadFont(AssetPaths.FONT_BAIT_COUNT, AssetPaths.FONT_FIBBERISH_TTF, 32, Color.WHITE, 1.5f, new Color(0, 0, 0, 0.7f));
        loadFont(AssetPaths.FONT_DEPTH_LEVEL, AssetPaths.FONT_FIBBERISH_TTF, 24, Color.WHITE, 1.0f, new Color(0, 0, 0, 0.7f));
        loadFont(AssetPaths.FONT_CATCH_FEEDBACK, AssetPaths.FONT_FIBBERISH_TTF, 64, Color.WHITE, 2, Color.BLACK);
        loadFont(AssetPaths.FONT_ERROR_MESSAGE, AssetPaths.FONT_M5X7_TTF, 36, Color.RED, 0f, new Color(0.2f, 0, 0, 0.7f));
        loadBiomeAssets(Biome.CORALREEF);
        loadBiomeAssets(Biome.KELPFOREST);
        loadBiomeAssets(Biome.BLUELAGOON);

        // --- LOAD ALL FISH ASSETS EXPLICITLY ---
        loadFishAssets();
        // ---------------------------------------

        manager.load(AssetPaths.SOUND_CAUGHT, Sound.class);
        manager.load(AssetPaths.SOUND_AMBIENT, Sound.class);
        manager.load(AssetPaths.SOUND_SURFACE_AMBIENT, Music.class);
        manager.load(AssetPaths.SOUND_HOOK_MOVE, Sound.class);
        manager.load(AssetPaths.SOUND_REEL, Sound.class);
        manager.load(AssetPaths.SOUND_REEL_BUBBLES, Sound.class);
        manager.load(AssetPaths.SOUND_CANCELLED, Sound.class);
        manager.load(AssetPaths.SOUND_BITE, Sound.class);
        manager.load(AssetPaths.SOUND_COINS, Sound.class);
        manager.load(AssetPaths.SOUND_STORE, Sound.class);
        manager.load(AssetPaths.SOUND_WHOOSH, Sound.class);
        manager.load(AssetPaths.SOUND_CASH, Sound.class);
        manager.load(AssetPaths.SOUND_WALK_1, Sound.class);
        manager.load(AssetPaths.SOUND_WALK_2, Sound.class);
        manager.load(AssetPaths.MUSIC_KELP, Music.class);
        manager.load(AssetPaths.MUSIC_BLUE_LAGOON, Music.class);
        manager.load(AssetPaths.MUSIC_CORAL_REEF, Music.class);
    }

    public void loadFishAssets() {
        // All Biomes
        loadFish("fishes/allbiomes/flyingfish.png");
        loadFish("fishes/allbiomes/mackerel.png");
        loadFish("fishes/allbiomes/sardine.png");
        loadFish("fishes/allbiomes/shark.png");
        loadFish("fishes/allbiomes/tuna.png");

        // Blue Lagoon
        loadFish("fishes/bluelagoon/blue_tailored.png");
        loadFish("fishes/bluelagoon/crab.png");
        loadFish("fishes/bluelagoon/crevalle_jack.png");
        loadFish("fishes/bluelagoon/mahi_mahi.png");
        loadFish("fishes/bluelagoon/needle_fish.png");
        loadFish("fishes/bluelagoon/red_snapper.png");
        loadFish("fishes/bluelagoon/sea_bream.png");
        loadFish("fishes/bluelagoon/sea_turtle.png");
        loadFish("fishes/bluelagoon/triggerfish.png");

        // Coral Reef
        loadFish("fishes/coralreef/angelfish.png");
        loadFish("fishes/coralreef/bluetang.png");
        loadFish("fishes/coralreef/boxfish.png");
        loadFish("fishes/coralreef/butterflyfish.png");
        loadFish("fishes/coralreef/clownfish.png");
        loadFish("fishes/coralreef/damselfish.png");
        loadFish("fishes/coralreef/gupppy.png");
        loadFish("fishes/coralreef/lionfish.png");
        loadFish("fishes/coralreef/parrotfish.png");
        loadFish("fishes/coralreef/redfish.png");

        // Kelp Forest
        loadFish("fishes/kelpforest/barracuda.png");
        loadFish("fishes/kelpforest/garibaldi.png");
        loadFish("fishes/kelpforest/giantkelpfish.png");
        loadFish("fishes/kelpforest/halfmoon.png");
        loadFish("fishes/kelpforest/kelpbass.png");
        loadFish("fishes/kelpforest/opaleye.png");
        loadFish("fishes/kelpforest/rockwrasse.png");
        loadFish("fishes/kelpforest/sculpin.png");
        loadFish("fishes/kelpforest/senorita.png");
        loadFish("fishes/kelpforest/sheepshead.png");
        loadFish("fishes/kelpforest/sockeyesalmon.png");

        // Trash
        loadFish("fishes/trash/alcohol-1.png");
        loadFish("fishes/trash/alcohol-2.png");
        loadFish("fishes/trash/box.png");
        loadFish("fishes/trash/garbage.png");
        loadFish("fishes/trash/monitor.png");
        loadFish("fishes/trash/satellite.png");
        loadFish("fishes/trash/water_bottle_clean.png");
        loadFish("fishes/trash/water_bottle_dirty.png");
    }

    private void loadFish(String path) {
        if (com.badlogic.gdx.Gdx.files.internal(path).exists()) {
            manager.load(path, Texture.class);
        } else {
            // Try with assets/ prefix if running in IDE without working dir set
            String altPath = "assets/" + path;
            if (com.badlogic.gdx.Gdx.files.internal(altPath).exists()) {
                manager.load(altPath, Texture.class);
            } else {
                com.badlogic.gdx.Gdx.app.error("AssetManager", "Fish texture not found: " + path);
            }
        }
    }

    public void loadBiomeAssets(Biome biome) {
        manager.load(biome.waterFile, Texture.class);
        manager.load(biome.waterTopFile, Texture.class);
        manager.load(biome.sandFile, Texture.class);
        manager.load(biome.depthMeterFile, Texture.class);

        if (biome.surfaceBgFile != null) {
            manager.load(biome.surfaceBgFile, Texture.class);
        }

        if (biome.creatureFile != null) {
            manager.load(biome.creatureFile, Texture.class);
        }

        manager.load(biome.musicPath, Music.class);
        manager.load(biome.surfaceMusicPath, Music.class);

        // Load the creature sound
        if (biome.creatureSoundPath != null) {
            manager.load(biome.creatureSoundPath, Sound.class);
        }
    }

    public void loadFont(String assetPath, String ttfFile, int size, Color color, float borderWidth, Color borderColor) {
        FreetypeFontLoader.FreeTypeFontLoaderParameter params = new FreetypeFontLoader.FreeTypeFontLoaderParameter();
        params.fontFileName = ttfFile;
        params.fontParameters.size = size;
        params.fontParameters.color = color;
        params.fontParameters.borderWidth = borderWidth;
        params.fontParameters.borderColor = borderColor != null ? borderColor : Color.BLACK;
        params.fontParameters.shadowOffsetX = 1;
        params.fontParameters.shadowOffsetY = 1;
        params.fontParameters.shadowColor = new Color(0, 0, 0, 0.5f);
        manager.load(assetPath, BitmapFont.class, params);
    }

    public Texture getTexture(String path) {
        if (path == null) return null;
        if (manager.isLoaded(path, Texture.class)) {
            return manager.get(path, Texture.class);
        }
        // Fallback for potential assets/ path difference
        String altPath = "assets/" + path;
        if (manager.isLoaded(altPath, Texture.class)) {
            return manager.get(altPath, Texture.class);
        }
        // Try removing assets/ prefix
        if (path.startsWith("assets/")) {
             String shortPath = path.replace("assets/", "");
             if (manager.isLoaded(shortPath, Texture.class)) {
                 return manager.get(shortPath, Texture.class);
             }
        }

        return null;
    }

    public BitmapFont getFont(String path) {
        return manager.get(path, BitmapFont.class);
    }

    public Music getMusic(String path) {
        return manager.get(path, Music.class);
    }

    public Sound getSound(String path) {
        boolean isLoaded = manager.isLoaded(path, Sound.class);
        boolean fileExists = com.badlogic.gdx.Gdx.files.internal(path).exists();
        com.badlogic.gdx.Gdx.app.log("ASSET-DIAG", "getSound requested: '" + path + "'; isLoaded=" + isLoaded + "; fileExists=" + fileExists);

        if (isLoaded) {
            return manager.get(path, Sound.class);
        } else {
            com.badlogic.gdx.Gdx.app.error("GameAssetManager", "Requested sound not loaded: " + path);
            return null;
        }
    }

    public AssetManager getManager() {
        return manager;
    }

    public void finishLoading() {
        manager.finishLoading();
    }

    public boolean update() {
        return manager.update();
    }

    public float getProgress() {
        return manager.getProgress();
    }

    public void dispose() {
        manager.dispose();
    }
}
