package net.obsidian.obsidian.brewing;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.Potions;
import net.minecraft.registry.entry.RegistryEntry;

import java.util.ArrayList;
import java.util.List;

/**
 * A vanilla brewing stand only ever applies ONE ingredient at a time.
 * Every multi-step potion (basically everything except Awkward/Thick/
 * Mundane and Weakness) therefore has to be brewed in several separate
 * loads: Water -> Awkward, then Awkward -> the actual effect potion, then
 * (for Splash/Lingering) one or two more loads on top of that.
 *
 * This class figures out, from the recipe's own step list, how far the
 * player has already gotten by checking which intermediate potion they're
 * already holding 3+ bottles of - starting from the full recipe and
 * working backwards to plain water. That "furthest owned stage" is what
 * {@link BrewingAutoFiller} needs to know which SINGLE ingredient to feed
 * the stand next, instead of demanding every ingredient the whole recipe
 * will ever need all at once (which is what made multi-step potions like
 * Swiftness impossible to start even with Awkward Potions in hand).
 */
public final class BrewingStageResolver {

    private BrewingStageResolver() {}

    private static final int BOTTLES_NEEDED = 3;

    /**
     * @param index       how many ingredient-steps of the target recipe are
     *                    already "baked in" to the bottles found (0 = plain
     *                    water bottles).
     * @param sourceItem  the item to search the inventory for (POTION,
     *                    SPLASH_POTION, or LINGERING_POTION).
     * @param sourcePotion the potion content those bottles must have.
     */
    public record Stage(int index, Item sourceItem, RegistryEntry<Potion> sourcePotion) {}

    /** Ingredient steps only, in order - the recipe's leading "Water Bottle" placeholder step is dropped. */
    public static List<Item> ingredientSequence(PotionRecipe recipe) {
        List<Item> out = new ArrayList<>(recipe.steps.size());
        for (BrewingStep step : recipe.steps) {
            if (step.ingredient == Items.GLASS_BOTTLE) continue;
            out.add(step.ingredient);
        }
        return out;
    }

    /**
     * The furthest stage of {@code target} the player already owns 3+
     * bottles of. Falls back to {@code index 0} / plain water if nothing
     * further along is found (or if there simply aren't 3 water bottles
     * either - the caller is expected to check that separately).
     *
     * Deliberately never returns the FULL target itself as a "stage"
     * (the loop stops one short of {@code targetIngredients.size()}),
     * even if the player already owns 3+ of the finished potion. If it
     * did, owning 3 finished potions would permanently look like "recipe
     * complete, nothing left to do" and Auto Brew would just stop/no-op
     * forever after the first batch - which is exactly what "not cyclic"
     * and "won't brew a second time even though I have everything"
     * turned out to mean. Ignoring the finished potion as a valid stage
     * makes the resolver fall back to the furthest *intermediate* it can
     * find instead, so each completed batch naturally starts climbing
     * the chain again for the next one, for as long as raw ingredients
     * hold out.
     */
    public static Stage furthestOwnedStage(PlayerInventory inv, PotionRecipe target, List<PotionRecipe> allRecipes) {
        List<Item> targetIngredients = ingredientSequence(target);

        for (int i = targetIngredients.size() - 1; i >= 1; i--) {
            List<Item> prefix = targetIngredients.subList(0, i);
            PotionRecipe match = findRecipeWithIngredients(allRecipes, prefix);
            if (match == null || match.potionType == null) continue;

            Item sourceItem = match.icon.getItem();
            if (countMatchingBottles(inv, sourceItem, match.potionType) >= BOTTLES_NEEDED) {
                return new Stage(i, sourceItem, match.potionType);
            }
        }

        return new Stage(0, Items.POTION, Potions.WATER);
    }

    private static PotionRecipe findRecipeWithIngredients(List<PotionRecipe> allRecipes, List<Item> ingredients) {
        for (PotionRecipe r : allRecipes) {
            if (ingredientSequence(r).equals(ingredients)) {
                return r;
            }
        }
        return null;
    }

    /** Total number of matching bottles across every stack that holds one. */
    public static int countMatchingBottles(PlayerInventory inv, Item item, RegistryEntry<Potion> potion) {
        int total = 0;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (matches(stack, item, potion)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    /** First inventory slot holding a matching bottle, or -1. */
    public static int findMatchingBottleSlot(PlayerInventory inv, Item item, RegistryEntry<Potion> potion, int skipSlot) {
        for (int i = 0; i < inv.size(); i++) {
            if (i == skipSlot) continue;
            if (matches(inv.getStack(i), item, potion)) {
                return i;
            }
        }
        return -1;
    }

    private static boolean matches(ItemStack stack, Item item, RegistryEntry<Potion> potion) {
        if (stack.isEmpty() || !stack.isOf(item)) return false;
        PotionContentsComponent contents = stack.get(DataComponentTypes.POTION_CONTENTS);
        return contents != null && contents.potion().isPresent() && contents.potion().get().equals(potion);
    }
}
