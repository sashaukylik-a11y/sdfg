package net.obsidian.obsidian.brewing;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

/**
 * Auto-fills a brewing stand (or the hotbar, staged for one) with what's
 * needed for the NEXT single brewing step of a recipe - never the whole
 * recipe at once, since a real brewing stand only ever takes one
 * ingredient at a time.
 *
 * {@link BrewingStageResolver} figures out how far the player already is
 * (do they already have 3 Awkward Potions? 3 Swiftness Potions?) and this
 * class feeds the stand exactly the next ingredient on top of that,
 * falling all the way back to plain Water Bottles + the first ingredient
 * if nothing further along is on hand yet.
 */
public final class BrewingAutoFiller {

    private BrewingAutoFiller() {}

    public enum Result { FILLED, ALREADY_COMPLETE, MISSING_INGREDIENTS, NO_PLAYER, NOT_AT_BREWING_STAND }

    private static final int BOTTLES_NEEDED = 3;

    /** How many real (non-bottle) ingredient steps a recipe has, start to finish. */
    public static int ingredientStepCount(PotionRecipe recipe) {
        return BrewingStageResolver.ingredientSequence(recipe).size();
    }

    /** True if the player already holds 3+ of the exact finished potion - nothing left to brew. */
    public static boolean isComplete(PlayerInventory inv, PotionRecipe recipe) {
        BrewingStageResolver.Stage stage = BrewingStageResolver.furthestOwnedStage(inv, recipe, ObsidianBrewingRecipes.all());
        return stage.index() >= ingredientStepCount(recipe);
    }

    /**
     * Attempts to auto-fill the hotbar for the given recipe's NEXT step.
     * Does not move anything unless every requirement for that one step
     * is satisfied.
     */
    public static Result tryFill(MinecraftClient client, PotionRecipe recipe) {
        if (client == null || client.player == null) {
            return Result.NO_PLAYER;
        }
        ClientPlayerEntity player = client.player;
        PlayerInventory inv = player.getInventory();

        BrewingStageResolver.Stage stage = BrewingStageResolver.furthestOwnedStage(inv, recipe, ObsidianBrewingRecipes.all());
        int totalSteps = ingredientStepCount(recipe);
        if (stage.index() >= totalSteps) {
            return Result.ALREADY_COMPLETE;
        }
        Item nextIngredient = BrewingStageResolver.ingredientSequence(recipe).get(stage.index());

        if (BrewingStageResolver.countMatchingBottles(inv, stage.sourceItem(), stage.sourcePotion()) < BOTTLES_NEEDED) {
            return Result.MISSING_INGREDIENTS;
        }
        int ingredientSlot = findItemSlot(inv, nextIngredient, -1);
        if (ingredientSlot == -1) {
            return Result.MISSING_INGREDIENTS;
        }

        int bottleSlotsNeeded = countSlotsForBottles(inv, stage.sourceItem(), stage.sourcePotion(), BOTTLES_NEEDED);
        int totalSlotsNeeded = bottleSlotsNeeded + 1; // + the single ingredient
        if (totalSlotsNeeded > 9) {
            return Result.MISSING_INGREDIENTS;
        }

        clearHotbarRow(client, player, totalSlotsNeeded);

        int nextHotbarSlot = 0;
        int movedBottles = 0;
        while (movedBottles < BOTTLES_NEEDED) {
            int freshSlot = BrewingStageResolver.findMatchingBottleSlot(inv, stage.sourceItem(), stage.sourcePotion(), -1);
            if (freshSlot == -1) {
                return Result.MISSING_INGREDIENTS; // shouldn't happen, just verified above
            }
            movedBottles += inv.getStack(freshSlot).getCount();
            moveStackToHotbar(client, player, freshSlot, nextHotbarSlot);
            nextHotbarSlot++;
        }

        int freshIngredientSlot = findItemSlot(inv, nextIngredient, -1);
        if (freshIngredientSlot == -1) {
            return Result.MISSING_INGREDIENTS;
        }
        moveStackToHotbar(client, player, freshIngredientSlot, nextHotbarSlot);

        return Result.FILLED;
    }

    /**
     * True if the recipe's NEXT step is fully brewable right now, without
     * moving anything.
     */
    public static boolean canFill(MinecraftClient client, PotionRecipe recipe) {
        if (client == null || client.player == null) return false;
        PlayerInventory inv = client.player.getInventory();

        BrewingStageResolver.Stage stage = BrewingStageResolver.furthestOwnedStage(inv, recipe, ObsidianBrewingRecipes.all());
        int totalSteps = ingredientStepCount(recipe);
        if (stage.index() >= totalSteps) return true;

        if (BrewingStageResolver.countMatchingBottles(inv, stage.sourceItem(), stage.sourcePotion()) < BOTTLES_NEEDED) {
            return false;
        }
        Item nextIngredient = BrewingStageResolver.ingredientSequence(recipe).get(stage.index());
        return findItemSlot(inv, nextIngredient, -1) != -1;
    }

    /**
     * Fills the CURRENTLY OPEN Brewing Stand's own slots directly with the
     * recipe's NEXT step (the 3 bottle slots, the ingredient slot, and the
     * fuel slot) instead of staging things in the hotbar. Vanilla starts
     * brewing on its own the instant valid bottles + ingredient + fuel are
     * all in place, so this is a true one-click "start brewing".
     *
     * Vanilla brewing stand slot layout (stable across versions):
     *   0,1,2 = the three potion bottle slots
     *   3     = ingredient slot
     *   4     = fuel slot (Blaze Powder)
     *   5+    = player inventory (main 5-31, hotbar 32-40)
     */
    public static Result tryFillBrewingStand(MinecraftClient client, PotionRecipe recipe) {
        if (client == null || client.player == null) {
            return Result.NO_PLAYER;
        }
        ClientPlayerEntity player = client.player;
        if (!(player.currentScreenHandler instanceof net.minecraft.screen.BrewingStandScreenHandler)) {
            return Result.NOT_AT_BREWING_STAND;
        }
        PlayerInventory inv = player.getInventory();
        int syncId = player.currentScreenHandler.syncId;

        BrewingStageResolver.Stage stage = BrewingStageResolver.furthestOwnedStage(inv, recipe, ObsidianBrewingRecipes.all());
        int totalSteps = ingredientStepCount(recipe);
        if (stage.index() >= totalSteps) {
            return Result.ALREADY_COMPLETE;
        }
        Item nextIngredient = BrewingStageResolver.ingredientSequence(recipe).get(stage.index());

        if (BrewingStageResolver.countMatchingBottles(inv, stage.sourceItem(), stage.sourcePotion()) < BOTTLES_NEEDED) {
            return Result.MISSING_INGREDIENTS;
        }
        if (findItemSlot(inv, nextIngredient, -1) == -1) {
            return Result.MISSING_INGREDIENTS;
        }

        boolean fuelSlotEmpty = player.currentScreenHandler.getSlot(4).getStack().isEmpty();
        if (fuelSlotEmpty && findItemSlot(inv, Items.BLAZE_POWDER, -1) == -1) {
            return Result.MISSING_INGREDIENTS;
        }

        // Bottles -> the 3 bottle slots, one at a time (right-click "place
        // one" semantics), leaving any surplus back in the source slot.
        for (int bottleSlot = 0; bottleSlot < 3; bottleSlot++) {
            if (!player.currentScreenHandler.getSlot(bottleSlot).getStack().isEmpty()) continue;
            int freshSlot = BrewingStageResolver.findMatchingBottleSlot(inv, stage.sourceItem(), stage.sourcePotion(), -1);
            if (freshSlot == -1) break;
            moveOneToBrewingSlot(client, player, syncId, freshSlot, bottleSlot);
        }

        // Ingredient -> slot 3
        if (player.currentScreenHandler.getSlot(3).getStack().isEmpty()) {
            int freshSlot = findItemSlot(inv, nextIngredient, -1);
            if (freshSlot != -1) {
                moveOneToBrewingSlot(client, player, syncId, freshSlot, 3);
            }
        }

        // Fuel -> slot 4 (only if it's actually empty, so we don't waste powder)
        if (fuelSlotEmpty) {
            int freshPowderSlot = findItemSlot(inv, Items.BLAZE_POWDER, -1);
            if (freshPowderSlot != -1) {
                moveOneToBrewingSlot(client, player, syncId, freshPowderSlot, 4);
            }
        }

        return Result.FILLED;
    }

    /**
     * Explains WHY the next step can't be filled right now (which single
     * item is missing), so the UI can tell the player instead of silently
     * doing nothing. Returns null if the step is actually fillable.
     */
    public static Item missingItem(MinecraftClient client, PotionRecipe recipe) {
        if (client == null || client.player == null) return null;
        PlayerInventory inv = client.player.getInventory();

        BrewingStageResolver.Stage stage = BrewingStageResolver.furthestOwnedStage(inv, recipe, ObsidianBrewingRecipes.all());
        int totalSteps = ingredientStepCount(recipe);
        if (stage.index() >= totalSteps) return null;

        if (BrewingStageResolver.countMatchingBottles(inv, stage.sourceItem(), stage.sourcePotion()) < BOTTLES_NEEDED) {
            // Stage 0's source is plain Water Bottles - that's the actual
            // missing item to report; any other stage's "source" is an
            // intermediate potion (Awkward, Thick...) that itself has to
            // be brewed, not picked up, so report the water bottles that
            // feed it instead.
            return Items.POTION;
        }
        Item nextIngredient = BrewingStageResolver.ingredientSequence(recipe).get(stage.index());
        if (findItemSlot(inv, nextIngredient, -1) == -1) {
            return nextIngredient;
        }

        boolean fuelSlotEmpty = true;
        if (client.player.currentScreenHandler instanceof net.minecraft.screen.BrewingStandScreenHandler) {
            fuelSlotEmpty = client.player.currentScreenHandler.getSlot(4).getStack().isEmpty();
        }
        if (fuelSlotEmpty && findItemSlot(inv, Items.BLAZE_POWDER, -1) == -1) {
            return Items.BLAZE_POWDER;
        }
        return null;
    }

    // ── inventory scanning ─────────────────────────────────────────────

    /**
     * How many distinct slots it takes to reach {@code neededTotal}
     * matching bottles, scanning stacks in order (mirrors the order
     * {@link BrewingStageResolver#findMatchingBottleSlot} hands them out
     * in). Bottles cap at 1 per stack in vanilla, so this is normally
     * equal to {@code neededTotal} itself, but stays correct if that ever
     * changes.
     */
    private static int countSlotsForBottles(PlayerInventory inv, Item item, net.minecraft.registry.entry.RegistryEntry<net.minecraft.potion.Potion> potion, int neededTotal) {
        int collected = 0, slots = 0;
        for (int i = 0; i < inv.size() && collected < neededTotal; i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isEmpty() || !stack.isOf(item)) continue;
            var contents = stack.get(net.minecraft.component.DataComponentTypes.POTION_CONTENTS);
            if (contents != null && contents.potion().isPresent() && contents.potion().get().equals(potion)) {
                collected += stack.getCount();
                slots++;
            }
        }
        return slots;
    }

    /** Finds the first slot containing the given item, optionally skipping one slot index. */
    private static int findItemSlot(PlayerInventory inv, Item item, int skipSlot) {
        for (int i = 0; i < inv.size(); i++) {
            if (i == skipSlot) continue;
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty() && stack.isOf(item)) {
                return i;
            }
        }
        return -1;
    }

    // ── slot manipulation ──────────────────────────────────────────────

    /**
     * Moves whatever currently sits in hotbar slots [0, count) out into the
     * main inventory (first empty slot found), so the auto-fill has a clean
     * row to place bottles/ingredients into.
     */
    private static void clearHotbarRow(MinecraftClient client, ClientPlayerEntity player, int count) {
        PlayerInventory inv = player.getInventory();
        for (int hotbarSlot = 0; hotbarSlot < count; hotbarSlot++) {
            ItemStack current = inv.getStack(hotbarSlot);
            if (current.isEmpty()) continue;

            int emptySlot = findEmptyMainSlot(inv, hotbarSlot);
            if (emptySlot == -1) continue; // no room - leave it, the click-swap below will just merge/park it

            int containerHotbar = inventorySlotToContainerSlot(hotbarSlot);
            int containerEmpty = inventorySlotToContainerSlot(emptySlot);

            clickSlot(client, player, containerHotbar);
            clickSlot(client, player, containerEmpty);

            // If anything bounced back to the cursor (shouldn't for an empty
            // target), drop it back where it came from rather than lose it.
            ItemStack cursor = player.playerScreenHandler.getCursorStack();
            if (!cursor.isEmpty()) {
                clickSlot(client, player, containerHotbar);
            }
        }
    }

    private static int findEmptyMainSlot(PlayerInventory inv, int skipSlot) {
        for (int i = 9; i < 36; i++) {
            if (i == skipSlot) continue;
            if (inv.getStack(i).isEmpty()) return i;
        }
        return -1;
    }

    /** Moves the stack at {@code sourceInventorySlot} into a hotbar slot via a pickup/place swap. */
    private static void moveStackToHotbar(MinecraftClient client, ClientPlayerEntity player, int sourceInventorySlot, int targetHotbarSlot) {
        if (sourceInventorySlot == -1) return;
        if (sourceInventorySlot == targetHotbarSlot) return; // already there

        int containerSource = inventorySlotToContainerSlot(sourceInventorySlot);
        int containerTarget = inventorySlotToContainerSlot(targetHotbarSlot);

        clickSlot(client, player, containerSource);
        clickSlot(client, player, containerTarget);

        // If the target slot wasn't empty, its old contents are now on the
        // cursor - park them back in the (now-empty) source slot.
        ItemStack cursor = player.playerScreenHandler.getCursorStack();
        if (!cursor.isEmpty()) {
            clickSlot(client, player, containerSource);
        }
    }

    private static void clickSlot(MinecraftClient client, ClientPlayerEntity player, int containerSlot) {
        client.interactionManager.clickSlot(
                player.playerScreenHandler.syncId,
                containerSlot,
                0,
                SlotActionType.PICKUP,
                player
        );
    }

    /**
     * Picks up the whole stack at {@code sourceInventorySlot} and places
     * exactly ONE item from it into {@code targetContainerSlot} of the
     * currently open (non-player) screen handler identified by
     * {@code syncId} - right-click "place one" semantics - leaving any
     * surplus back in the source slot.
     */
    static void moveOneToBrewingSlot(MinecraftClient client, ClientPlayerEntity player, int syncId, int sourceInventorySlot, int targetContainerSlot) {
        int containerSource = inventorySlotToBrewingContainerSlot(sourceInventorySlot);

        client.interactionManager.clickSlot(syncId, containerSource, 0, SlotActionType.PICKUP, player); // pick up whole stack
        client.interactionManager.clickSlot(syncId, targetContainerSlot, 1, SlotActionType.PICKUP, player); // place one (right-click)

        ItemStack cursor = player.currentScreenHandler.getCursorStack();
        if (!cursor.isEmpty()) {
            client.interactionManager.clickSlot(syncId, containerSource, 0, SlotActionType.PICKUP, player); // return the rest
        }
    }

    /**
     * Converts a player inventory slot index (0-35) to the container slot
     * index used by the currently open Brewing Stand screen handler, which
     * has 5 of its own slots (0-4) before the player's inventory begins.
     */
    private static int inventorySlotToBrewingContainerSlot(int inventorySlot) {
        if (inventorySlot < 9) {
            return 32 + inventorySlot; // hotbar -> 32-40
        } else {
            return 5 + (inventorySlot - 9); // main inv 9-35 -> 5-31
        }
    }

    /**
     * Converts a player inventory slot index (0-35) to the container slot
     * index used by the player's own screen handler (see
     * {@code ObsidianAutoExp.inventorySlotToContainerSlot} for the same
     * mapping/reasoning).
     */
    private static int inventorySlotToContainerSlot(int inventorySlot) {
        if (inventorySlot < 9) {
            return 36 + inventorySlot;
        } else {
            return inventorySlot;
        }
    }
}
