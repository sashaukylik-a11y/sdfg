package net.obsidian.obsidian.brewing;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.screen.BrewingStandScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;

/**
 * Drives repeated brewing-stand loads for one recipe, start to finish,
 * without the player clicking anything else.
 *
 * A vanilla brewing stand consumes the ingredient slot's item at the exact
 * moment a brew finishes (not when it starts) - watching that slot go from
 * "has 1 item" to "empty" is therefore a reliable, mapping-independent
 * signal that a batch just completed, without needing to read the brew-
 * progress property (whose exact accessor name can change between
 * versions).
 *
 * Each time a batch finishes, this:
 *   1. collects the 3 now-finished potions out of the stand and into the
 *      player's inventory (shift-click; if the inventory is full they
 *      just stay put and the next step below naturally stops the cycle),
 *   2. checks whether the target recipe is now fully brewed - if so, stop,
 *   3. otherwise tries to load the next step - if that fails (out of
 *      ingredients, or the previous collect couldn't find room), stop.
 */
public final class ObsidianAutoBrewCycle {

    private ObsidianAutoBrewCycle() {}

    private static PotionRecipe targetRecipe = null;
    private static boolean active = false;
    private static int prevIngredientSlotCount = 0;

    /** Starts (or restarts) the cycle right after the caller has already loaded the first batch. */
    public static void start(PotionRecipe recipe) {
        targetRecipe = recipe;
        active = true;
        prevIngredientSlotCount = 1; // the caller just placed exactly one ingredient
    }

    public static void stop() {
        active = false;
        targetRecipe = null;
        prevIngredientSlotCount = 0;
    }

    public static boolean isActive() {
        return active;
    }

    public static void tick(MinecraftClient client) {
        if (!active || targetRecipe == null) return;
        if (net.obsidian.obsidian.BetterChatState.isPanicActive()) { stop(); return; }
        if (client == null || client.player == null) {
            stop();
            return;
        }
        ClientPlayerEntity player = client.player;
        if (!(player.currentScreenHandler instanceof BrewingStandScreenHandler handler)) {
            // Player closed the stand or walked away - stop watching.
            // Opening it again and hitting Auto Brew restarts the cycle.
            stop();
            return;
        }

        int ingredientSlotCount = handler.getSlot(3).getStack().getCount();
        boolean batchJustFinished = prevIngredientSlotCount > 0 && ingredientSlotCount == 0;
        prevIngredientSlotCount = ingredientSlotCount;

        if (!batchJustFinished) return;

        int syncId = handler.syncId;

        for (int slot = 0; slot < 3; slot++) {
            if (!handler.getSlot(slot).getStack().isEmpty()) {
                client.interactionManager.clickSlot(syncId, slot, 0, SlotActionType.QUICK_MOVE, player);
            }
        }

        // If any of those three didn't actually move (inventory full), stop -
        // there's nowhere to put the next batch either.
        for (int slot = 0; slot < 3; slot++) {
            if (!handler.getSlot(slot).getStack().isEmpty()) {
                stop();
                return;
            }
        }

        if (BrewingAutoFiller.isComplete(player.getInventory(), targetRecipe)) {
            stop();
            return;
        }

        BrewingAutoFiller.Result result = BrewingAutoFiller.tryFillBrewingStand(client, targetRecipe);
        if (result != BrewingAutoFiller.Result.FILLED) {
            // Tell the player what's actually missing instead of just
            // quietly giving up - "MISSING_INGREDIENTS" here almost always
            // means the current step's ingredient (e.g. Glowstone Dust for
            // a tier-II potion) ran out between batches.
            var missing = BrewingAutoFiller.missingItem(client, targetRecipe);
            if (missing != null) {
                player.sendMessage(Text.literal("Auto Brew stopped - missing " + missing.getName().getString()), true);
            }
            stop();
            return;
        }

        int filledIngredientCount = handler.getSlot(3).getStack().getCount();
        if (filledIngredientCount <= 0) {
            // tryFillBrewingStand reported success but the ingredient slot
            // is empty (e.g. fuel/bottles moved but the actual ingredient
            // didn't land, or the click got predicted-then-rejected by the
            // server). Watching for a 1 -> 0 transition from a 0 baseline
            // never fires, which is what made the whole cycle silently
            // freeze after its first successful step instead of erroring
            // out - so treat this as a hard stop instead of hanging.
            player.sendMessage(Text.literal("Auto Brew stopped - couldn't confirm the next ingredient was placed"), true);
            stop();
            return;
        }

        prevIngredientSlotCount = filledIngredientCount;
    }
}
