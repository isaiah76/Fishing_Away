package io.github.fishing_away.core;

import io.github.fishing_away.AssetPaths;

public class Biome {
    private static Biome currentBiome = null;
    public final String name;
    public final String fishFolder;
    public final String waterFile;
    public final String waterTopFile;
    public final String sandFile;
    public final String depthMeterFile;
    public final String surfaceBgFile;
    public final String creatureFile;
    public final float creatureScale;
    public final float bgR, bgG, bgB;
    public final String musicPath;
    public final String surfaceMusicPath;
    public final String creatureSoundPath; // New field for sound

    private Biome(String name, String fishFolder, String waterFile, String waterTopFile, String sandFile, String depthMeterFile,
                  String surfaceBgFile, String creatureFile, float creatureScale,
                  float bgR, float bgG, float bgB, String musicPath, String surfaceMusicPath, String creatureSoundPath) {
        this.name = name;
        this.fishFolder = fishFolder;
        this.waterFile = "water/" + waterFile;
        this.waterTopFile = "water/" + waterTopFile;
        this.sandFile = "sand/" + sandFile;
        this.depthMeterFile = "depth/" + depthMeterFile;
        this.surfaceBgFile = (surfaceBgFile != null) ? "backgrounds/" + surfaceBgFile : null;
        this.creatureFile = creatureFile;
        this.creatureScale = creatureScale;
        this.bgR = bgR;
        this.bgG = bgG;
        this.bgB = bgB;
        this.musicPath = musicPath;
        this.surfaceMusicPath = surfaceMusicPath;
        this.creatureSoundPath = creatureSoundPath;
    }

    public String getName() {
        return name;
    }

    public static void setBiome(Biome biome) {
        currentBiome = biome;
    }

    public static Biome getCurrentBiome() {
        return currentBiome;
    }

    public static Biome getSafeBiome() {
        if (currentBiome == null) {
            currentBiome = BLUELAGOON;
        }
        return currentBiome;
    }

    public static final Biome KELPFOREST = new Biome(
            "KELP", "kelpforest",
            "water_kelp.png", "water_kelp_top.png",
            "sand_kelp.png", "depth-kelpforest.png",
            "kelpforest-bg.png", AssetPaths.SNAKE,
            2.7f,
            0.03f, 0.14f, 0.14f,
            AssetPaths.MUSIC_KELP,
            AssetPaths.MUSIC_SURFACE_KELP,
            AssetPaths.SOUND_CREATURE_SNAKE
    );

    public static final Biome BLUELAGOON = new Biome(
            "BLUELAGOON", "bluelagoon",
            "water_bluelagoon.png", "water_bluelagoon_top.png",
            "sand_bluelagoon.png", "depth-bluelagoon.png",
            "bluelagoon-bg.png", AssetPaths.KRAKEN,
            1.9f,
            0.01f, 0.06f, 0.14f,
            AssetPaths.MUSIC_BLUE_LAGOON,
            AssetPaths.MUSIC_SURFACE_LAGOON,
            AssetPaths.SOUND_CREATURE_KRAKEN
    );

    public static final Biome CORALREEF = new Biome(
            "CORALREEF", "coralreef",
            "water_coralreef.png", "water_coralreef_top.png",
            "sand_coralreef.png", "depth-coralreef.png",
            "coralreef-bg.png", AssetPaths.SHRIMP,
            1.2f,
            0.06f, 0.14f, 0.22f,
            AssetPaths.MUSIC_CORAL_REEF,
            AssetPaths.MUSIC_SURFACE_CORAL,
            AssetPaths.SOUND_CREATURE_SHRIMP
    );
}
