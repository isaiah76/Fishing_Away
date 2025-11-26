package io.github.fishing_away.core;
import java.util.ArrayList;
import io.github.fishing_away.GameConstants;

public class Player {
    private int rodLevel;
    private int bagLevel;
    private int[] baitAmounts;
    private int gold;
    private int fishCount;
    private ArrayList<Integer> fishBagValues = new ArrayList<>();

    public Player() {
        this.rodLevel = 1;
        this.bagLevel = 1;
        this.gold = 9999;
        this.fishCount = 0;
        this.baitAmounts = new int[3];
        this.baitAmounts[0] = 5;
        this.baitAmounts[1] = 0;
        this.baitAmounts[2] = 0;
    }

    public void upgradeRod() {
        if (this.rodLevel < 3) {
            this.rodLevel++;
        }
    }

    public void upgradeBag() {
        if (this.bagLevel < 3) {
            this.bagLevel++;
        }
    }

    public void addFishValue(int value) {
        fishBagValues.add(value);
        setFishCount(fishBagValues.size());
    }

    public int popFishValue() {
        if (fishBagValues.isEmpty()) return 0;
        int value = fishBagValues.remove(fishBagValues.size() - 1);
        setFishCount(fishBagValues.size());
        return value;
    }

    public int getRodLevel() {
        return rodLevel;
    }

    public int getBagLevel() {
        return bagLevel;
    }

    public int getBagCapacity() {
        switch (this.bagLevel) {
            case 1:
                return 10;
            case 2:
                return 15;
            case 3:
                return 20;
            default:
                return 10;
        }
    }

    public float getDepthLimit() {
        float totalDepth = GameConstants.WORLD_TOP - GameConstants.WORLD_BOTTOM;
        float bottomOffset = GameConstants.NO_SPAWN_BOTTOM + 20f;

        switch (this.rodLevel) {
            case 1:
                return GameConstants.WORLD_TOP - (totalDepth * 0.33f);
            case 2:
                return GameConstants.WORLD_TOP - (totalDepth * 0.66f);
            case 3:
                return GameConstants.WORLD_BOTTOM + bottomOffset;
            default:
                return GameConstants.WORLD_TOP - (totalDepth * 0.33f);
        }
    }

    public int[] getBaitAmounts() {
        return this.baitAmounts;
    }

    public int getGold() {
        return gold;
    }

    public void addGold(int amount) {
        this.gold += amount;
    }

    public void setGold(int gold) {
        this.gold = gold;
    }

    public int getFishCount() {
        return fishCount;
    }

    public void addFish(int amount) {
        this.fishCount += amount;
    }

    public void setFishCount(int count) {
        this.fishCount = count;
    }
}
