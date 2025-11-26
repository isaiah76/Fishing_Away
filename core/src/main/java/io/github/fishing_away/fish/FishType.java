package io.github.fishing_away.fish;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.MathUtils;

public class FishType {
    String name;
    Texture tex;
    float weight;
    float gameWidth;
    float depthMinFrac;
    float depthMaxFrac;
    float baseSpeed;
    boolean isTrash;
    BaitType requiredBait;
    public int price;

    FishType(String name, Texture tex, float weight, float gameWidth, float depthMinFrac, float depthMaxFrac,
            float baseSpeed, boolean isTrash, BaitType requiredBait) {
        this.name = name;
        this.tex = tex;
        this.weight = weight;
        this.gameWidth = gameWidth;
        this.depthMinFrac = MathUtils.clamp(depthMinFrac, 0f, 1f);
        this.depthMaxFrac = MathUtils.clamp(depthMaxFrac, 0f, 1f);
        this.baseSpeed = baseSpeed;
        this.isTrash = isTrash;
        this.requiredBait = requiredBait;

        if (isTrash) {
            this.price = MathUtils.random(0, 5);
        } else {
            float depthCenter = (this.depthMinFrac + this.depthMaxFrac) / 2f;

            if (depthCenter < 0.35f) {
                this.price = MathUtils.random(60, 100);
            } else if (depthCenter < 0.75f) {
                this.price = MathUtils.random(160, 300);
            } else {
                this.price = MathUtils.random(510, 800);
            }
        }
    }
}
