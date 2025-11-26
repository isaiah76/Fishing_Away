package io.github.fishing_away.fish;

public class BaitType {
    private final String name;

    private BaitType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public static final BaitType NORMAL_BAIT = new BaitType("NORMAL_BAIT");
    public static final BaitType GOOD_BAIT = new BaitType("GOOD_BAIT");
    public static final BaitType SUPER_BAIT = new BaitType("SUPER_BAIT");
}
