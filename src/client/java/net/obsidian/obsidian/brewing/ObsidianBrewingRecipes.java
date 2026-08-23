package net.obsidian.obsidian.brewing;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.potion.Potion;
import net.minecraft.potion.Potions;
import net.minecraft.registry.entry.RegistryEntry;

import java.util.ArrayList;
import java.util.List;

/**
 * Complete list of every brewable potion in vanilla Minecraft.
 *
 * For every effect potion, three versions are generated automatically:
 *   - the regular Potion       (drunk potion.png icon)
 *   - the Splash Potion        ("explosive" - thrown, area splash on impact)
 *   - the Lingering Potion     (the third kind - splashes into a lingering cloud)
 *
 * Steps are listed in order from "awkward potion" base → final product.
 */
public final class ObsidianBrewingRecipes {

    private ObsidianBrewingRecipes() {}

    // This data never changes at runtime, so it's built once and cached
    // instead of re-constructing ~60 PotionRecipe objects (each with its
    // own ItemStack + PotionContentsComponent) every single time the
    // player opens the Potion Guide screen.
    private static volatile List<PotionRecipe> cached = null;

    public static List<PotionRecipe> all() {
        List<PotionRecipe> local = cached;
        if (local == null) {
            local = build();
            cached = local;
        }
        return local;
    }

    private static List<PotionRecipe> build() {
        List<PotionRecipe> recipes = new ArrayList<>();

        // ─── BASE POTIONS ───────────────────────────────────────────────
        addFamily(recipes, "Awkward Potion", Potions.AWKWARD, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART)
        ));
        addFamily(recipes, "Thick Potion", Potions.THICK, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Glowstone Dust → Thick", Items.GLOWSTONE_DUST)
        ));
        addFamily(recipes, "Mundane Potion", Potions.MUNDANE, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Redstone → Mundane", Items.REDSTONE)
        ));

        // ─── STRENGTH ───────────────────────────────────────────────────
        addFamily(recipes, "Potion of Strength", Potions.STRENGTH, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Blaze Powder → Strength", Items.BLAZE_POWDER)
        ));
        addFamily(recipes, "Potion of Strength II", Potions.STRONG_STRENGTH, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Blaze Powder → Strength", Items.BLAZE_POWDER),
                new BrewingStep("Glowstone Dust → Strength II", Items.GLOWSTONE_DUST)
        ));
        addFamily(recipes, "Potion of Strength (Extended)", Potions.LONG_STRENGTH, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Blaze Powder → Strength", Items.BLAZE_POWDER),
                new BrewingStep("Redstone → Extended Duration", Items.REDSTONE)
        ));

        // ─── HEALING ────────────────────────────────────────────────────
        addFamily(recipes, "Potion of Healing", Potions.HEALING, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Glistering Melon Slice → Healing", Items.GLISTERING_MELON_SLICE)
        ));
        addFamily(recipes, "Potion of Healing II", Potions.STRONG_HEALING, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Glistering Melon Slice → Healing", Items.GLISTERING_MELON_SLICE),
                new BrewingStep("Glowstone Dust → Healing II", Items.GLOWSTONE_DUST)
        ));

        // ─── HARMING ────────────────────────────────────────────────────
        addFamily(recipes, "Potion of Harming", Potions.HARMING, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Glistering Melon Slice → Healing", Items.GLISTERING_MELON_SLICE),
                new BrewingStep("Fermented Spider Eye → Harming", Items.FERMENTED_SPIDER_EYE)
        ));
        addFamily(recipes, "Potion of Harming II", Potions.STRONG_HARMING, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Glistering Melon Slice → Healing", Items.GLISTERING_MELON_SLICE),
                new BrewingStep("Glowstone Dust → Healing II", Items.GLOWSTONE_DUST),
                new BrewingStep("Fermented Spider Eye → Harming II", Items.FERMENTED_SPIDER_EYE)
        ));

        // ─── SWIFTNESS ──────────────────────────────────────────────────
        addFamily(recipes, "Potion of Swiftness", Potions.SWIFTNESS, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Sugar → Swiftness", Items.SUGAR)
        ));
        addFamily(recipes, "Potion of Swiftness II", Potions.STRONG_SWIFTNESS, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Sugar → Swiftness", Items.SUGAR),
                new BrewingStep("Glowstone Dust → Swiftness II", Items.GLOWSTONE_DUST)
        ));
        addFamily(recipes, "Potion of Swiftness (Extended)", Potions.LONG_SWIFTNESS, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Sugar → Swiftness", Items.SUGAR),
                new BrewingStep("Redstone → Extended Duration", Items.REDSTONE)
        ));

        // ─── SLOWNESS ───────────────────────────────────────────────────
        addFamily(recipes, "Potion of Slowness", Potions.SLOWNESS, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Sugar → Swiftness", Items.SUGAR),
                new BrewingStep("Fermented Spider Eye → Slowness", Items.FERMENTED_SPIDER_EYE)
        ));
        addFamily(recipes, "Potion of Slowness IV", Potions.STRONG_SLOWNESS, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Sugar → Swiftness", Items.SUGAR),
                new BrewingStep("Fermented Spider Eye → Slowness", Items.FERMENTED_SPIDER_EYE),
                new BrewingStep("Glowstone Dust → Slowness IV", Items.GLOWSTONE_DUST)
        ));
        addFamily(recipes, "Potion of Slowness (Extended)", Potions.LONG_SLOWNESS, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Sugar → Swiftness", Items.SUGAR),
                new BrewingStep("Fermented Spider Eye → Slowness", Items.FERMENTED_SPIDER_EYE),
                new BrewingStep("Redstone → Extended Duration", Items.REDSTONE)
        ));

        // ─── JUMP BOOST ─────────────────────────────────────────────────
        addFamily(recipes, "Potion of Leaping", Potions.LEAPING, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Rabbit's Foot → Leaping", Items.RABBIT_FOOT)
        ));
        addFamily(recipes, "Potion of Leaping II", Potions.STRONG_LEAPING, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Rabbit's Foot → Leaping", Items.RABBIT_FOOT),
                new BrewingStep("Glowstone Dust → Leaping II", Items.GLOWSTONE_DUST)
        ));
        addFamily(recipes, "Potion of Leaping (Extended)", Potions.LONG_LEAPING, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Rabbit's Foot → Leaping", Items.RABBIT_FOOT),
                new BrewingStep("Redstone → Extended Duration", Items.REDSTONE)
        ));

        // ─── REGENERATION ───────────────────────────────────────────────
        addFamily(recipes, "Potion of Regeneration", Potions.REGENERATION, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Ghast Tear → Regeneration", Items.GHAST_TEAR)
        ));
        addFamily(recipes, "Potion of Regeneration II", Potions.STRONG_REGENERATION, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Ghast Tear → Regeneration", Items.GHAST_TEAR),
                new BrewingStep("Glowstone Dust → Regeneration II", Items.GLOWSTONE_DUST)
        ));
        addFamily(recipes, "Potion of Regeneration (Extended)", Potions.LONG_REGENERATION, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Ghast Tear → Regeneration", Items.GHAST_TEAR),
                new BrewingStep("Redstone → Extended Duration", Items.REDSTONE)
        ));

        // ─── FIRE RESISTANCE ────────────────────────────────────────────
        addFamily(recipes, "Potion of Fire Resistance", Potions.FIRE_RESISTANCE, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Magma Cream → Fire Resistance", Items.MAGMA_CREAM)
        ));
        addFamily(recipes, "Potion of Fire Resistance (Extended)", Potions.LONG_FIRE_RESISTANCE, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Magma Cream → Fire Resistance", Items.MAGMA_CREAM),
                new BrewingStep("Redstone → Extended Duration", Items.REDSTONE)
        ));

        // ─── WATER BREATHING ────────────────────────────────────────────
        addFamily(recipes, "Potion of Water Breathing", Potions.WATER_BREATHING, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Pufferfish → Water Breathing", Items.PUFFERFISH)
        ));
        addFamily(recipes, "Potion of Water Breathing (Extended)", Potions.LONG_WATER_BREATHING, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Pufferfish → Water Breathing", Items.PUFFERFISH),
                new BrewingStep("Redstone → Extended Duration", Items.REDSTONE)
        ));

        // ─── NIGHT VISION ───────────────────────────────────────────────
        addFamily(recipes, "Potion of Night Vision", Potions.NIGHT_VISION, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Golden Carrot → Night Vision", Items.GOLDEN_CARROT)
        ));
        addFamily(recipes, "Potion of Night Vision (Extended)", Potions.LONG_NIGHT_VISION, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Golden Carrot → Night Vision", Items.GOLDEN_CARROT),
                new BrewingStep("Redstone → Extended Duration", Items.REDSTONE)
        ));

        // ─── INVISIBILITY ───────────────────────────────────────────────
        addFamily(recipes, "Potion of Invisibility", Potions.INVISIBILITY, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Golden Carrot → Night Vision", Items.GOLDEN_CARROT),
                new BrewingStep("Fermented Spider Eye → Invisibility", Items.FERMENTED_SPIDER_EYE)
        ));
        addFamily(recipes, "Potion of Invisibility (Extended)", Potions.LONG_INVISIBILITY, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Golden Carrot → Night Vision", Items.GOLDEN_CARROT),
                new BrewingStep("Fermented Spider Eye → Invisibility", Items.FERMENTED_SPIDER_EYE),
                new BrewingStep("Redstone → Extended Duration", Items.REDSTONE)
        ));

        // ─── POISON ─────────────────────────────────────────────────────
        addFamily(recipes, "Potion of Poison", Potions.POISON, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Spider Eye → Poison", Items.SPIDER_EYE)
        ));
        addFamily(recipes, "Potion of Poison II", Potions.STRONG_POISON, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Spider Eye → Poison", Items.SPIDER_EYE),
                new BrewingStep("Glowstone Dust → Poison II", Items.GLOWSTONE_DUST)
        ));
        addFamily(recipes, "Potion of Poison (Extended)", Potions.LONG_POISON, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Spider Eye → Poison", Items.SPIDER_EYE),
                new BrewingStep("Redstone → Extended Duration", Items.REDSTONE)
        ));

        // ─── TURTLE MASTER ──────────────────────────────────────────────
        addFamily(recipes, "Potion of the Turtle Master", Potions.TURTLE_MASTER, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Turtle Shell → Turtle Master", Items.TURTLE_HELMET)
        ));
        addFamily(recipes, "Potion of the Turtle Master II", Potions.STRONG_TURTLE_MASTER, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Turtle Shell → Turtle Master", Items.TURTLE_HELMET),
                new BrewingStep("Glowstone Dust → Turtle Master II", Items.GLOWSTONE_DUST)
        ));
        addFamily(recipes, "Potion of the Turtle Master (Extended)", Potions.LONG_TURTLE_MASTER, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Turtle Shell → Turtle Master", Items.TURTLE_HELMET),
                new BrewingStep("Redstone → Extended Duration", Items.REDSTONE)
        ));

        // ─── SLOW FALLING ───────────────────────────────────────────────
        addFamily(recipes, "Potion of Slow Falling", Potions.SLOW_FALLING, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Phantom Membrane → Slow Falling", Items.PHANTOM_MEMBRANE)
        ));
        addFamily(recipes, "Potion of Slow Falling (Extended)", Potions.LONG_SLOW_FALLING, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Nether Wart → Awkward", Items.NETHER_WART),
                new BrewingStep("Phantom Membrane → Slow Falling", Items.PHANTOM_MEMBRANE),
                new BrewingStep("Redstone → Extended Duration", Items.REDSTONE)
        ));

        // ─── WEAKNESS ───────────────────────────────────────────────────
        addFamily(recipes, "Potion of Weakness", Potions.WEAKNESS, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Fermented Spider Eye → Weakness (no Nether Wart needed)", Items.FERMENTED_SPIDER_EYE)
        ));
        addFamily(recipes, "Potion of Weakness (Extended)", Potions.LONG_WEAKNESS, List.of(
                new BrewingStep("Water Bottle", Items.GLASS_BOTTLE),
                new BrewingStep("Fermented Spider Eye → Weakness", Items.FERMENTED_SPIDER_EYE),
                new BrewingStep("Redstone → Extended Duration", Items.REDSTONE)
        ));

        return List.copyOf(recipes);
    }

    /**
     * Adds all three brewable forms of a potion to the list:
     *   1) the regular Potion,
     *   2) the Splash Potion   ("взрывное" - explodes into an area effect on impact),
     *   3) the Lingering Potion (the third kind - leaves a lingering effect cloud).
     *
     * Each form gets the correct icon via {@link PotionRecipe}'s potion-contents
     * based rendering, and its own extra brewing step (Gunpowder, then Dragon's
     * Breath on top of that).
     */
    private static void addFamily(List<PotionRecipe> out, String baseName,
                                   RegistryEntry<Potion> potionType, List<BrewingStep> baseSteps) {
        out.add(new PotionRecipe(baseName, Items.POTION, potionType, baseSteps));

        List<BrewingStep> splashSteps = new ArrayList<>(baseSteps);
        splashSteps.add(new BrewingStep("Gunpowder → Splash", Items.GUNPOWDER));
        out.add(new PotionRecipe("Splash " + baseName, Items.SPLASH_POTION, potionType, splashSteps));

        List<BrewingStep> lingeringSteps = new ArrayList<>(splashSteps);
        lingeringSteps.add(new BrewingStep("Dragon's Breath → Lingering", Items.DRAGON_BREATH));
        out.add(new PotionRecipe("Lingering " + baseName, Items.LINGERING_POTION, potionType, lingeringSteps));
    }
}
