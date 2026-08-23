package net.obsidian.obsidian.brewing;

/**
 * Holds the currently selected potion recipe, and lets the rest of the mod
 * check whether the player currently has the vanilla Brewing Stand screen
 * open - both useful for a future feature that highlights the right slots
 * directly inside that screen.
 */
public final class ObsidianBrewingGuideState {

    private static volatile PotionRecipe selected = null;

    private ObsidianBrewingGuideState() {}

    public static PotionRecipe getSelected() {
        return selected;
    }

    public static void setSelected(PotionRecipe recipe) {
        selected = recipe;
    }

    public static void clear() {
        selected = null;
    }

    /**
     * True if the player currently has the vanilla Brewing Stand screen
     * open. Checked directly against the client's current screen each call
     * (no cached/stale state), so it's always accurate.
     */
    public static boolean isBrewingStandScreenOpen() {
        net.minecraft.client.MinecraftClient client = net.minecraft.client.MinecraftClient.getInstance();
        return client.currentScreen instanceof net.minecraft.client.gui.screen.ingame.BrewingStandScreen;
    }
}
