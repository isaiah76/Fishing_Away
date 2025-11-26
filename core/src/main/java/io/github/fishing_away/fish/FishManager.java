package io.github.fishing_away.fish;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Pool;
import io.github.fishing_away.GameAssetManager;
import io.github.fishing_away.GameConstants;
import io.github.fishing_away.core.Hook;
import io.github.fishing_away.ui.UnderwaterUI;

public class FishManager {
    private final Array<FishType> fishTypes = new Array<>();
    private final Array<Fish> liveFishes = new Array<>();
    private final Pool<Fish> fishPool = new Pool<Fish>() {
        @Override
        protected Fish newObject() {
            return new Fish();
        }
    };
    private final Array<Integer> caughtFishPrices = new Array<>();
    private float spawnTimer = 0f;
    private boolean isLoaded = false;

    // --- HARDCODED FILE LISTS TO BYPASS DIRECTORY LISTING ISSUES ---
    private static final String[] ALL_BIOMES_FILES = {
        "flyingfish.png", "mackerel.png", "sardine.png", "shark.png", "tuna.png"
    };
    private static final String[] BLUE_LAGOON_FILES = {
        "blue_tailored.png", "crab.png", "crevalle_jack.png", "mahi_mahi.png",
        "needle_fish.png", "red_snapper.png", "sea_bream.png", "sea_turtle.png", "triggerfish.png"
    };
    private static final String[] CORAL_REEF_FILES = {
        "angelfish.png", "bluetang.png", "boxfish.png", "butterflyfish.png",
        "clownfish.png", "damselfish.png", "gupppy.png", "lionfish.png",
        "parrotfish.png", "redfish.png"
    };
    private static final String[] KELP_FOREST_FILES = {
        "barracuda.png", "garibaldi.png", "giantkelpfish.png", "halfmoon.png",
        "kelpbass.png", "opaleye.png", "rockwrasse.png", "sculpin.png",
        "senorita.png", "sheepshead.png", "sockeyesalmon.png"
    };
    private static final String[] TRASH_FILES = {
        "alcohol-1.png", "alcohol-2.png", "box.png", "garbage.png",
        "monitor.png", "satellite.png", "water_bottle_clean.png", "water_bottle_dirty.png"
    };
    // ---------------------------------------------------------------

    public Pool<Fish> getFishPool() {
        return fishPool;
    }

    public Array<Integer> getCaughtFishPrices() {
        return caughtFishPrices;
    }

    public void loadFishTypes(String... folderPaths) {
        disposeFishTypes();
        isLoaded = false;

        for (String path : folderPaths) {
            String cleanedPath = path.replace("\\", "/");
            boolean isTrash = cleanedPath.contains("trash");

            String[] filesToLoad = null;

            if (cleanedPath.contains("allbiomes")) {
                filesToLoad = ALL_BIOMES_FILES;
            } else if (cleanedPath.contains("bluelagoon")) {
                filesToLoad = BLUE_LAGOON_FILES;
            } else if (cleanedPath.contains("coralreef")) {
                filesToLoad = CORAL_REEF_FILES;
            } else if (cleanedPath.contains("kelpforest")) {
                filesToLoad = KELP_FOREST_FILES;
            } else if (cleanedPath.contains("trash")) {
                filesToLoad = TRASH_FILES;
            }

            if (filesToLoad != null) {
                loadFishFromList(cleanedPath, filesToLoad, isTrash);
            } else {
                Gdx.app.log("FishManager", "Unknown fish folder key: " + path);
            }
        }
        isLoaded = true;
    }

    private void loadFishFromList(String basePath, String[] fileNames, boolean isTrash) {
        // Ensure base path doesn't end with slash
        if (basePath.endsWith("/")) basePath = basePath.substring(0, basePath.length() - 1);

        for (String fileName : fileNames) {
            String fullPath = basePath + "/" + fileName;

            // Try to get from AssetManager (it handles fallback logic for 'assets/' prefix inside getTexture)
            Texture t = GameAssetManager.getInstance().getTexture(fullPath);

            if (t != null) {
                try {
                    FishType ft = createFishTypeFromName(fileName, t, isTrash);
                    fishTypes.add(ft);
                    Gdx.app.log("FishManager", "Loaded fish: " + fileName);
                } catch (Exception e) {
                    Gdx.app.error("FishManager", "Error creating fish type for: " + fileName, e);
                }
            } else {
                Gdx.app.error("FishManager", "Texture not loaded in AssetManager: " + fullPath);
            }
        }
    }

    public void draw(SpriteBatch batch) {
        for (Fish f : liveFishes) {
            float ox = f.bounds.width * 0.5f;
            float oy = f.bounds.height * 0.5f;
            boolean flipX = !f.fromLeft;
            batch.draw(f.tex,
                f.bounds.x, f.bounds.y,
                ox, oy,
                f.bounds.width, f.bounds.height,
                1f, 1f,
                f.angle,
                0, 0, f.tex.getWidth(), f.tex.getHeight(),
                flipX, false);
        }
    }

    public void update(float dt, Hook hook, OrthographicCamera camera, float hookVel, UnderwaterUI underwaterUI) {
        spawnTimer += dt;
        if (spawnTimer >= GameConstants.SPAWN_INTERVAL) {
            spawnTimer -= GameConstants.SPAWN_INTERVAL;
            float speedFactor = MathUtils.clamp(Math.abs(hookVel) / GameConstants.MOVE_SPEED, 0f, 1f);
            int spawnCount = 1 + (int) (speedFactor * 0.7f);

            for (int s = 0; s < spawnCount && liveFishes.size < GameConstants.MAX_FISH; s++)
                spawnFish(camera, hookVel);

            if (liveFishes.size < GameConstants.MIN_FISH) {
                int toSpawn = Math.min(GameConstants.MIN_FISH - liveFishes.size, 3);
                for (int i = 0; i < toSpawn && liveFishes.size < GameConstants.MAX_FISH; i++)
                    spawnFish(camera, hookVel);
            }
        }

        float camLeft = camera.position.x - GameConstants.VIRTUAL_WIDTH / 2f;
        float camRight = camera.position.x + GameConstants.VIRTUAL_WIDTH / 2f;
        float despawnMargin = GameConstants.VIRTUAL_WIDTH * GameConstants.DESPAWN_MARGIN_FACTOR;
        Rectangle hookRect = hook.getBounds(camera.position.x);

        int[] activeBaitCounts = (underwaterUI != null) ? underwaterUI.getBaitAmounts() : null;

        for (int i = liveFishes.size - 1; i >= 0; i--) {
            Fish f = liveFishes.get(i);
            f.update(dt);

            if (f.bounds.x + f.bounds.width < camLeft - despawnMargin || f.bounds.x > camRight + despawnMargin) {
                liveFishes.removeIndex(i);
                fishPool.free(f);
                continue;
            }

            if (f.typeIndex < 0 || f.typeIndex >= fishTypes.size) continue;
            FishType type = fishTypes.get(f.typeIndex);

            float headW = f.bounds.width * 0.35f;
            Rectangle headRect = f.fromLeft
                ? new Rectangle(f.bounds.x + f.bounds.width - headW, f.bounds.y, headW, f.bounds.height)
                : new Rectangle(f.bounds.x, f.bounds.y, headW, f.bounds.height);

            if (!hook.isPulling() && headRect.overlaps(hookRect)) {
                int baitIndex = getBaitIndex(type.requiredBait);
                boolean hasBait = baitIndex != -1 && activeBaitCounts != null && baitIndex < activeBaitCounts.length && activeBaitCounts[baitIndex] > 0;

                if (hasBait) {
                    if (hook.attachFish(f)) {
                        caughtFishPrices.add(f.price);

                        liveFishes.removeIndex(i);
                        hook.triggerCatchFeedback();
                        if (underwaterUI != null) underwaterUI.decrementBait(baitIndex);
                    }
                } else {
                    if (underwaterUI != null) {
                        underwaterUI.triggerOutOfBait(type.requiredBait);
                    }
                }
            }
        }
    }

    private int getBaitIndex(BaitType baitType) {
        if (baitType == BaitType.NORMAL_BAIT) return 0;
        if (baitType == BaitType.GOOD_BAIT) return 1;
        if (baitType == BaitType.SUPER_BAIT) return 2;
        return -1;
    }

    private void spawnFish(OrthographicCamera camera, float hookVel) {
        if (fishTypes.size == 0) return;

        float totalWeight = 0f;
        for (FishType ft : fishTypes) totalWeight += ft.weight;
        if (totalWeight <= 0f) return;

        float r = MathUtils.random() * totalWeight;
        FishType chosen = null;
        int chosenIndex = -1;
        for (int i = 0; i < fishTypes.size; i++) {
            FishType ft = fishTypes.get(i);
            r -= ft.weight;
            if (r <= 0f) {
                chosen = ft;
                chosenIndex = i;
                break;
            }
        }
        if (chosen == null) {
            chosenIndex = MathUtils.random(0, fishTypes.size - 1);
            chosen = fishTypes.get(chosenIndex);
        }
        if (chosen.tex == null) return;

        boolean fromLeft = MathUtils.randomBoolean();
        float fishW = chosen.gameWidth * 4f;
        float aspect = (float) chosen.tex.getHeight() / Math.max(1, chosen.tex.getWidth());
        float fishH = fishW * aspect;

        float camBottom = camera.position.y - GameConstants.VIRTUAL_HEIGHT / 2f;
        float camTop = camera.position.y + GameConstants.VIRTUAL_HEIGHT / 2f;

        float deadzone = GameConstants.MOVE_SPEED * 0.08f;
        float spawnBottom, spawnTop;
        if (hookVel > deadzone) {
            spawnBottom = camTop + 20f;
            spawnTop = camTop + GameConstants.SPAWN_AHEAD - 20f - fishH;
        } else if (hookVel < -deadzone) {
            spawnTop = camBottom - 20f - fishH;
            spawnBottom = camBottom - GameConstants.SPAWN_AHEAD + 20f;
        } else {
            spawnBottom = camBottom - GameConstants.SPAWN_AHEAD * 0.5f + 20f;
            spawnTop = camTop + GameConstants.SPAWN_AHEAD * 0.5f - 20f - fishH;
        }

        if (spawnTop <= spawnBottom) {
            spawnBottom = camBottom + 20f;
            spawnTop = camTop - 20f - fishH;
        }

        float totalDepth = GameConstants.WORLD_TOP - GameConstants.WORLD_BOTTOM;
        float typeMinY = GameConstants.WORLD_TOP - chosen.depthMaxFrac * totalDepth;
        float typeMaxY = GameConstants.WORLD_TOP - chosen.depthMinFrac * totalDepth;

        float intersectBottom = Math.max(spawnBottom, typeMinY);
        float intersectTop = Math.min(spawnTop, typeMaxY - fishH);

        intersectBottom = Math.max(intersectBottom, GameConstants.WORLD_BOTTOM + GameConstants.NO_SPAWN_BOTTOM);
        intersectTop = Math.min(intersectTop, GameConstants.WORLD_TOP - GameConstants.NO_SPAWN_TOP - fishH);

        if (intersectTop <= intersectBottom) {
            if (typeMaxY < camBottom - 2f) {
                float offTop = Math.min(typeMaxY - fishH, camBottom - 20f - fishH);
                float offBottom = Math.max(typeMinY, camBottom - GameConstants.SPAWN_AHEAD - fishH);
                offBottom = Math.max(offBottom, GameConstants.WORLD_BOTTOM + GameConstants.NO_SPAWN_BOTTOM);
                offTop = Math.min(offTop, GameConstants.WORLD_TOP - GameConstants.NO_SPAWN_TOP - fishH);
                if (offTop <= offBottom) return;
                spawnBottom = offBottom;
                spawnTop = offTop;
            } else if (typeMinY > camTop + 2f) {
                float offBottom = Math.max(typeMinY, camTop + 20f);
                float offTop = Math.min(typeMaxY - fishH, camTop + GameConstants.SPAWN_AHEAD - 20f - fishH);
                offBottom = Math.max(offBottom, GameConstants.WORLD_BOTTOM + GameConstants.NO_SPAWN_BOTTOM);
                offTop = Math.min(offTop, GameConstants.WORLD_TOP - GameConstants.NO_SPAWN_TOP - fishH);
                if (offTop <= offBottom) return;
                spawnBottom = offBottom;
                spawnTop = offTop;
            } else {
                return;
            }
        } else {
            spawnBottom = intersectBottom;
            spawnTop = intersectTop;
        }

        float range = Math.max(0.1f, spawnTop - spawnBottom);
        float exponent = 1f;
        float sideOffset = MathUtils.clamp(120f + (Math.abs(hookVel) / GameConstants.MOVE_SPEED) * 240f, 120f, GameConstants.MAX_SPAWN_X_OFFSET);

        float chosenY = spawnBottom;
        float chosenX = 0f;
        boolean placed = false;

        for (int attempt = 0; attempt < 8; attempt++) {
            float biasedR = (float) Math.pow(MathUtils.random(), exponent);
            float y = spawnBottom + biasedR * range;
            y += MathUtils.random(-Math.min(20f, range * 0.08f), Math.min(20f, range * 0.08f));
            y = MathUtils.clamp(y, spawnBottom, spawnTop);

            float x = fromLeft
                ? camera.position.x - GameConstants.VIRTUAL_WIDTH / 2f - fishW - MathUtils.random(0f, sideOffset)
                : camera.position.x + GameConstants.VIRTUAL_WIDTH / 2f + MathUtils.random(0f, sideOffset);

            x = fromLeft
                ? Math.max(x, camera.position.x - GameConstants.VIRTUAL_WIDTH / 2f - GameConstants.MAX_SPAWN_X_OFFSET - fishW)
                : Math.min(x, camera.position.x + GameConstants.VIRTUAL_WIDTH / 2f + GameConstants.MAX_SPAWN_X_OFFSET);

            boolean ok = true;
            for (Fish other : liveFishes) {
                if (Math.abs(other.bounds.y - y) < 48f + Math.max(other.bounds.height, fishH) * 0.25f) {
                    ok = false;
                    break;
                }
            }

            if (ok) {
                chosenY = y;
                chosenX = x;
                placed = true;
                break;
            }
        }

        if (!placed) {
            float biasedR = (float) Math.pow(MathUtils.random(), exponent);
            chosenY = MathUtils.clamp(spawnBottom + biasedR * range, spawnBottom, spawnTop);
            chosenX = fromLeft
                ? Math.max(camera.position.x - GameConstants.VIRTUAL_WIDTH / 2f - fishW - MathUtils.random(0f, sideOffset), camera.position.x - GameConstants.VIRTUAL_WIDTH / 2f - GameConstants.MAX_SPAWN_X_OFFSET - fishW)
                : Math.min(camera.position.x + GameConstants.VIRTUAL_WIDTH / 2f + MathUtils.random(0f, sideOffset), camera.position.x + GameConstants.VIRTUAL_WIDTH / 2f + GameConstants.MAX_SPAWN_X_OFFSET);
        }

        float speed = MathUtils.random(chosen.baseSpeed * 0.92f, chosen.baseSpeed * 1.08f);
        float vx = fromLeft ? speed : -speed;

        Fish f = fishPool.obtain();
        f.init(chosen.tex, chosenX, chosenY, fishW, fishH, vx, fromLeft, chosen.isTrash, chosenIndex, chosen.price);
        liveFishes.add(f);
    }

    public void clearFishAndPool() {
        fishPool.freeAll(liveFishes);
        liveFishes.clear();
        fishPool.clear();
        caughtFishPrices.clear();
    }

    private void disposeFishTypes() {
        fishTypes.clear();
    }

    public void dispose() {
        disposeFishTypes();
        clearFishAndPool();
    }

    public Array<Fish> getLiveFishes() {
        return liveFishes;
    }

    public boolean isLoaded() {
        return isLoaded;
    }

    private FishType createFishTypeFromName(String filename, Texture tex, boolean isTrash) {
        String nameKey = filename.replace('-', '_').replace(' ', '_').toLowerCase();
        int assetW = Math.max(1, tex.getWidth());
        float sizeMultiplier = 1.10f;
        if (nameKey.contains("mahi")) sizeMultiplier = 1.18f;
        else if (nameKey.contains("needle")) sizeMultiplier = 1.20f;
        else if (nameKey.contains("shark")) sizeMultiplier = 1.50f;
        else if (nameKey.contains("tuna")) sizeMultiplier = 0.80f;
        else if (nameKey.contains("mackerel") || nameKey.contains("flyingfish")) sizeMultiplier = 0.78f;
        if (isTrash) {
            if (nameKey.contains("alcohol") || nameKey.contains("bottle") || nameKey.contains("water_bottle"))
                sizeMultiplier = 0.50f;
            else if (nameKey.contains("box") || nameKey.contains("monitor") || nameKey.contains("satellite"))
                sizeMultiplier = 1.12f;
            else if (nameKey.contains("garbage")) sizeMultiplier = 1.30f;
            else sizeMultiplier = 0.6f;
        }
        float gameWidth = MathUtils.clamp(assetW * sizeMultiplier, 8f, 160f);
        float baseSpeed;
        if (isTrash) baseSpeed = 70f + MathUtils.random(-10f, 10f);
        else if (nameKey.contains("tuna")) baseSpeed = 380f;
        else if (nameKey.contains("mahi")) baseSpeed = 360f;
        else if (nameKey.contains("needle")) baseSpeed = 340f;
        else if (nameKey.contains("sardine") || nameKey.contains("mackerel") || nameKey.contains("flyingfish"))
            baseSpeed = 340f + MathUtils.random(-20f, 20f);
        else if (nameKey.contains("shark")) baseSpeed = 200f + MathUtils.random(-20f, 20f);
        else baseSpeed = MathUtils.clamp(520f - gameWidth * 3.2f + MathUtils.random(-18f, 18f), 120f, 420f);
        float weight = isTrash ? 0.2f : 1.0f;
        if (!isTrash) {
            if (nameKey.contains("sardine")) weight = 2.2f;
            else if (nameKey.contains("gupp") || nameKey.contains("clownfish") || nameKey.contains("damselfish"))
                weight = 1.6f;
            else if (nameKey.contains("shark") || nameKey.contains("crab") || nameKey.contains("mahi") || nameKey.contains("red_snapper") || nameKey.contains("tuna"))
                weight = 0.6f;
            else if (nameKey.contains("mackerel")) weight = 1.1f;
        }

        float topMin = 0.00f, topMax = 0.30f;
        float midMin = 0.30f, midMax = 0.70f;
        float deepMin = 0.70f, deepMax = 0.98f;
        String[] topSpecies = {
            "flyingfish", "sardine", "senorita", "opaleye", "halfmoon", "sheepshead",
            "garibaldi", "boxfish", "angelfish", "redfish", "guppy", "clownfish", "crab", "red_snapper"
        };
        String[] midSpecies = {
            "crevalle_jack", "tuna", "mackerel", "sculpin", "rockwrasse", "giantkelpfish", "kelpbass",
            "sockeyesalmon", "damselfish", "parrotfish", "triggerfish", "bluetang", "butterflyfish", "sea_bream"
        };
        String[] deepSpecies = {
            "shark", "barracuda", "lionfish", "needle_fish", "mahi_mahi", "sea_turtle"
        };
        String[] trashTop = {"alcohol-1", "alcohol-2", "alcohol", "water_bottle_clean", "water_bottle_dirty", "water_bottle", "bottle"};
        String[] trashMid = {"garbage", "box"};
        String[] trashDeep = {"satellite", "monitor"};

        Float minDepth = null, maxDepth = null;
        BaitType requiredBait = BaitType.NORMAL_BAIT;

        if (isTrash) {
            for (String t : trashTop)
                if (nameKey.contains(t)) {
                    minDepth = topMin;
                    maxDepth = topMax;
                    requiredBait = BaitType.NORMAL_BAIT;
                    break;
                }
            for (String t : trashMid)
                if (minDepth == null && nameKey.contains(t)) {
                    minDepth = midMin;
                    maxDepth = midMax;
                    requiredBait = BaitType.GOOD_BAIT;
                    break;
                }
            for (String t : trashDeep)
                if (minDepth == null && nameKey.contains(t)) {
                    minDepth = deepMin;
                    maxDepth = deepMax;
                    requiredBait = BaitType.SUPER_BAIT;
                    break;
                }
        } else {
            for (String t : topSpecies)
                if (nameKey.contains(t)) {
                    minDepth = topMin;
                    maxDepth = topMax;
                    requiredBait = BaitType.NORMAL_BAIT;
                    break;
                }
            for (String t : midSpecies)
                if (minDepth == null && nameKey.contains(t)) {
                    minDepth = midMin;
                    maxDepth = midMax;
                    requiredBait = BaitType.GOOD_BAIT;
                    break;
                }
            for (String t : deepSpecies)
                if (minDepth == null && nameKey.contains(t)) {
                    minDepth = deepMin;
                    maxDepth = deepMax;
                    requiredBait = BaitType.SUPER_BAIT;
                    break;
                }
        }

        if (minDepth == null) {
            float normalizedSize = MathUtils.clamp((gameWidth - 8f) / (140f - 8f), 0f, 1f);
            float calcMin = MathUtils.lerp(0.02f, 0.22f, normalizedSize);
            float calcMax = MathUtils.lerp(0.28f, 0.95f, normalizedSize);

            if (nameKey.contains("clownfish") || nameKey.contains("butterflyfish") || nameKey.contains("gupp")) {
                calcMin = 0.02f;
                calcMax = 0.30f;
            } else if (nameKey.contains("crab") || nameKey.contains("sea_turtle") || nameKey.contains("red_snapper")) {
                calcMin = 0.72f;
                calcMax = 0.98f;
            } else if (nameKey.contains("kelp") || nameKey.contains("lionfish") || nameKey.contains("tuna")) {
                calcMin = Math.min(calcMin, 0.06f);
                calcMax = Math.max(calcMax, 0.72f);
            } else if (isTrash) {
                if (nameKey.contains("alcohol") || nameKey.contains("bottle") || nameKey.contains("water_bottle")) {
                    calcMin = 0.01f;
                    calcMax = 0.28f;
                } else {
                    calcMin = MathUtils.lerp(0.01f, 0.18f, normalizedSize);
                    calcMax = MathUtils.lerp(0.22f, 0.88f, normalizedSize);
                }
            } else if (nameKey.contains("shark") || nameKey.contains("mahi") || nameKey.contains("barracuda") || nameKey.contains("mackerel")) {
                calcMin = Math.max(calcMin, 0.80f);
                calcMax = Math.max(calcMax, 0.98f);
            }

            minDepth = MathUtils.clamp(calcMin, 0f, 0.98f);
            // FIX: was using maxDepth (which is null) in the first arg, now uses calcMax
            maxDepth = MathUtils.clamp(calcMax, minDepth + 0.02f, 1f);

            if (maxDepth <= midMin + 0.05f) requiredBait = BaitType.NORMAL_BAIT;
            else if (minDepth >= midMin - 0.05f && maxDepth <= deepMin + 0.05f)
                requiredBait = BaitType.GOOD_BAIT;
            else if (minDepth >= deepMin - 0.05f) requiredBait = BaitType.SUPER_BAIT;
            else if (minDepth < midMin && maxDepth > deepMin) requiredBait = BaitType.GOOD_BAIT;
            else if (minDepth < midMin) requiredBait = BaitType.NORMAL_BAIT;
            else requiredBait = BaitType.GOOD_BAIT;
        }

        minDepth = MathUtils.clamp(minDepth, 0f, 0.98f);
        maxDepth = MathUtils.clamp(maxDepth, minDepth + 0.02f, 1f);

        return new FishType(filename, tex, weight, gameWidth, minDepth, maxDepth, baseSpeed, isTrash, requiredBait);
    }
}
