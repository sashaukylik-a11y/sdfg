package net.obsidian.obsidian.brewing;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** One step in a brewing recipe: the ingredient you place in the stand. */
public final class BrewingStep {
    public final String description;
    public final Item ingredient;

    public BrewingStep(String description, Item ingredient) {
        this.description = description;
        this.ingredient = ingredient;
    }

    public ItemStack asStack() {
        return new ItemStack(ingredient);
    }
}
