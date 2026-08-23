package net.obsidian.obsidian.brewing;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.Potions;

import java.util.*;

/**
 * Utility that scans the player's inventory and classifies each ingredient
 * needed by a recipe as present (green highlight) or missing.
 *
 * The recipe's implicit "bottle" step (BrewingStep with Items.GLASS_BOTTLE)
 * is resolved against *filled* water bottles, not empty glass ones - that's
 * what actually goes in a brewing stand. Blaze Powder (brewing fuel) is
 * checked separately since it isn't part of any recipe's own step list, but
 * is required for anything to actually brew.
 *
 * ОПТИМИЗАЦИЯ: результат кэшируется на несколько тиков (~200ms) —
 * пересчёт происходит не каждый кадр (60fps), а примерно 5 раз в
 * секунду. Это сокращает количество сканирований инвентаря в 10-12
 * раз при 60fps без заметной разницы для игрока. При смене рецепта
 * кэш сбрасывается немедленно.
 */
public final class IngredientChecker {

    private IngredientChecker() {}

    // Кэш: действует ~200ms (4 тика при 20tps). Refresh каждые 4 game-ticks.
    private static Set<Item>    cachedPresent  = Collections.emptySet();
    private static PotionRecipe cachedRecipe   = null;
    private static long         cacheExpiresAt = 0L; // System.nanoTime()

    private static final long CACHE_TTL_NS      = 200_000_000L; // 200ms
    private static final int  WATER_BOTTLES_NEEDED = 3;

    /**
     * Total number of plain water bottles (Potions.WATER) across the WHOLE
     * inventory - summed across every matching stack, not read off a single
     * slot. Potion bottles have a max stack size of 1 in vanilla, so 3
     * water bottles almost always live in 3 separate slots; summing is the
     * only correct way to count them.
     */
    public static int countWaterBottles(PlayerInventory inventory) {
        int total = 0;
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            if (stack.isEmpty() || !stack.isOf(Items.POTION)) continue;
            PotionContentsComponent contents = stack.get(DataComponentTypes.POTION_CONTENTS);
            if (contents != null
                    && contents.potion().isPresent()
                    && contents.potion().get().equals(Potions.WATER)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    /**
     * True if the player has at least {@code minCount} plain water bottles
     * (Potions.WATER) anywhere in their inventory, counted across every
     * stack that holds one (see {@link #countWaterBottles}).
     */
    public static boolean hasWaterBottles(PlayerInventory inventory, int minCount) {
        return countWaterBottles(inventory) >= minCount;
    }

    /** True if the player has at least one Blaze Powder (brewing stand fuel) anywhere in their inventory. */
    public static boolean hasBlazePowder(PlayerInventory inventory) {
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            if (!stack.isEmpty() && stack.isOf(Items.BLAZE_POWDER)) return true;
        }
        return false;
    }

    /**
     * Returns the set of Items (from the recipe's own ingredient list)
     * that the player currently has at least one of - the bottle step is
     * resolved against water bottles, not empty glass ones.
     * Результат кэшируется — безопасно вызывать каждый кадр рендера.
     */
    public static Set<Item> presentIngredients(PlayerInventory inventory, PotionRecipe recipe) {
        long now = System.nanoTime();

        // Кэш валиден если тот же рецепт и время не вышло
        if (recipe == cachedRecipe && now < cacheExpiresAt) {
            return cachedPresent;
        }

        // Пересчёт
        Set<Item> present = new HashSet<>();
        int size = inventory.size();
        boolean waterOk = hasWaterBottles(inventory, WATER_BOTTLES_NEEDED);

        for (BrewingStep step : recipe.steps) {
            Item ingredient = step.ingredient;
            if (present.contains(ingredient)) continue;

            if (ingredient == Items.GLASS_BOTTLE) {
                if (waterOk) present.add(ingredient);
                continue;
            }

            for (int i = 0; i < size; i++) {
                ItemStack stack = inventory.getStack(i);
                if (!stack.isEmpty() && stack.isOf(ingredient)) {
                    present.add(ingredient);
                    break;
                }
            }
        }

        cachedRecipe   = recipe;
        cachedPresent  = present;
        cacheExpiresAt = now + CACHE_TTL_NS;
        return present;
    }

    /**
     * Invalidates the cache immediately (e.g. when the user changes recipe).
     */
    public static void invalidate() {
        cachedRecipe  = null;
        cacheExpiresAt = 0L;
    }

    /**
     * Returns all ingredients in the recipe that the player is missing.
     */
    public static List<BrewingStep> missingIngredients(PlayerInventory inventory, PotionRecipe recipe) {
        Set<Item> present = presentIngredients(inventory, recipe);
        List<BrewingStep> missing = new ArrayList<>();
        for (BrewingStep step : recipe.steps) {
            if (!present.contains(step.ingredient)) {
                missing.add(step);
            }
        }
        return missing;
    }

    /**
     * True if the recipe is fully brewable right now: every step is present
     * (bottle step resolved against water bottles) AND there's at least
     * one Blaze Powder available for fuel.
     */
    public static boolean isFullyAvailable(PlayerInventory inventory, PotionRecipe recipe) {
        if (!hasBlazePowder(inventory)) return false;
        return missingIngredients(inventory, recipe).isEmpty();
    }
}
