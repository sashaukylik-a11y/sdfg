package net.obsidian.obsidian.brewing;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Static reference data describing where every brewing ingredient comes
 * from: whether it can be found/mined/looted in the world, and whether it
 * can be crafted (with the exact crafting ingredients, if so).
 *
 * Source text is provided in both English and Russian; the caller picks
 * the right one based on the guide's current {@code Lang}.
 */
public final class IngredientInfo {

    private IngredientInfo() {}

    /** One ingredient of a crafting recipe: the item and how many are needed. */
    public record CraftIngredient(Item item, int count) {}

    /** Full info entry for a single ingredient item. */
    public static final class Entry {
        public final String sourceEn;
        public final String sourceRu;
        public final boolean craftable;
        public final List<CraftIngredient> recipe;
        public final int recipeOutput;
        /** Crafting station, English key ("Crafting Table") - translated at render time. */
        public final String craftedAt;

        Entry(String sourceEn, String sourceRu, boolean craftable, List<CraftIngredient> recipe, int recipeOutput, String craftedAt) {
            this.sourceEn = sourceEn;
            this.sourceRu = sourceRu;
            this.craftable = craftable;
            this.recipe = recipe;
            this.recipeOutput = recipeOutput;
            this.craftedAt = craftedAt;
        }
    }

    /**
     * Looked up by raw vanilla item id instead of an {@code Items.*} constant,
     * since that field's exact name in the generated mappings jar has moved
     * around between Minecraft/Yarn versions - the id itself never changes.
     */
    private static final Item SCUTE = Registries.ITEM.get(Identifier.of("minecraft", "scute"));

    private static final Map<Item, Entry> DATA = new HashMap<>();

    private static void notCraftable(Item item, String sourceEn, String sourceRu) {
        DATA.put(item, new Entry(sourceEn, sourceRu, false, null, 0, null));
    }

    private static void craftable(Item item, String sourceEn, String sourceRu, String station, int output, CraftIngredient... ingredients) {
        DATA.put(item, new Entry(sourceEn, sourceRu, true, List.of(ingredients), output, station));
    }

    static {
        craftable(Items.GLASS_BOTTLE,
                "Not found naturally - only crafted.",
                "Не добывается напрямую в мире - только крафтится.",
                "Crafting Table", 3,
                new CraftIngredient(Items.GLASS, 3));

        notCraftable(Items.NETHER_WART,
                "Grows on soul sand in the Nether, mainly inside Nether Fortresses. Also sold by farmer villagers for emeralds.",
                "Растёт на душевном песке (soul sand) в Нижнем мире, в основном в крепостях Нижнего мира (Nether Fortress). Также продаётся жителем-фермером за изумруды.");

        craftable(Items.BLAZE_POWDER,
                "Not found directly - crafted from a Blaze Rod, dropped by Blazes in Nether Fortresses.",
                "Не добывается напрямую - только крафтится из Blaze Rod (жезл ифрита), который выпадает из блейзов в крепостях Нижнего мира.",
                "Inventory (2x2) or Crafting Table", 2,
                new CraftIngredient(Items.BLAZE_ROD, 1));

        notCraftable(Items.GLOWSTONE_DUST,
                "Mined by breaking Glowstone blocks, found on Nether cave ceilings and Nether outposts. Also a rare drop from Drowned.",
                "Добывается разрушением блока светокамня (Glowstone), который генерируется в Нижнем мире (потолок пещер, форпосты). Также выпадает с рыбаков-утопленников (drowned) с малым шансом.");

        notCraftable(Items.REDSTONE,
                "Mined from Redstone Ore, found deep underground, mostly around mountains and caves.",
                "Добывается из руды красного камня (Redstone Ore), которая генерируется глубоко под землёй, в основном в районе гор и пещер.");

        craftable(Items.GLISTERING_MELON_SLICE,
                "Not found directly - only crafted.",
                "Не добывается напрямую - только крафтится.",
                "Crafting Table", 1,
                new CraftIngredient(Items.MELON_SLICE, 1),
                new CraftIngredient(Items.GOLD_NUGGET, 8));

        craftable(Items.FERMENTED_SPIDER_EYE,
                "Not found directly - only crafted.",
                "Не добывается напрямую - только крафтится.",
                "Crafting Table", 1,
                new CraftIngredient(Items.SPIDER_EYE, 1),
                new CraftIngredient(Items.SUGAR, 1),
                new CraftIngredient(Items.BROWN_MUSHROOM, 1));

        craftable(Items.SUGAR,
                "Crafted from sugar cane, which grows next to water and can be harvested by hand.",
                "Крафтится из сахарного тростника, который растёт возле воды и его можно собирать вручную.",
                "Crafting Table", 3,
                new CraftIngredient(Items.SUGAR_CANE, 1));

        craftable(Items.TURTLE_HELMET,
                "The \"turtle shell\" used for brewing is the same item as the turtle helmet. Crafted from Scutes, obtained when baby turtles grow up.",
                "«Панцирь черепахи» для варки зелий - тот же предмет, что и шлем-панцирь. Крафтится из чешуек (Scute), которые получают от детёнышей черепах, когда те взрослеют.",
                "Crafting Table", 1,
                new CraftIngredient(SCUTE, 5));

        notCraftable(Items.RABBIT_FOOT,
                "Dropped by rabbits on death (small chance, boosted by Looting). Rarely sold by wandering traders.",
                "Выпадает с кроликов при убийстве (небольшой шанс, увеличивается с Looting). Также продаётся жителем-разбойником (wandering trader/witch loot) в редких случаях.");

        notCraftable(Items.GHAST_TEAR,
                "Dropped by Ghasts in the Nether on death.",
                "Выпадает с гастов (Ghast) в Нижнем мире при убийстве.");

        craftable(Items.MAGMA_CREAM,
                "Dropped by Magma Cubes in the Nether and bastions. Also craftable.",
                "Выпадает с магмовых кубов (Magma Cube) в Нижнем мире и бастионах. Также крафтится.",
                "Crafting Table", 1,
                new CraftIngredient(Items.BLAZE_POWDER, 1),
                new CraftIngredient(Items.SLIME_BALL, 1));

        notCraftable(Items.PUFFERFISH,
                "Caught by fishing, or found swimming in ocean/river biomes.",
                "Ловится удочкой (рыбалка) или добывается из воды в океанских/речных биомах, где плавает как моб.");

        craftable(Items.GOLDEN_CARROT,
                "Not found directly - only crafted.",
                "Не добывается напрямую - только крафтится.",
                "Crafting Table", 1,
                new CraftIngredient(Items.CARROT, 1),
                new CraftIngredient(Items.GOLD_NUGGET, 8));

        notCraftable(Items.SPIDER_EYE,
                "Dropped by spiders and cave spiders on death.",
                "Выпадает с пауков и пещерных пауков при убийстве.");

        notCraftable(Items.PHANTOM_MEMBRANE,
                "Dropped by Phantoms, which spawn at night if the player hasn't slept in a while.",
                "Выпадает с фантомов (Phantom), которые появляются ночью, если игрок долго не спал.");

        notCraftable(Items.GUNPOWDER,
                "Dropped by Creepers, Witches and Ghasts on death. Also found in dungeon/mineshaft chests.",
                "Выпадает с крипперов, ведьм и гастов при убийстве. Также иногда находится в сундуках подземелий/шахт.");

        notCraftable(Items.DRAGON_BREATH,
                "Collected with a glass bottle directly from the Ender Dragon's breath cloud during the fight.",
                "Собирается стеклянной бутылкой прямо из облака дыхания Дракона Края (Ender Dragon) во время боя с ним.");
    }

    /** Returns info for an ingredient, or a generic "unknown" fallback if not catalogued. */
    public static Entry get(Item item) {
        Entry e = DATA.get(item);
        if (e != null) return e;
        return new Entry(
                "The exact source of this item isn't documented in the guide yet.",
                "Точный источник этого предмета пока не описан в справочнике.",
                false, null, 0, null);
    }

    public static ItemStack stackOf(CraftIngredient ci) {
        return new ItemStack(ci.item(), ci.count());
    }
}
