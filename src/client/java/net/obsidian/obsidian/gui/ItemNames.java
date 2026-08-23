package net.obsidian.obsidian.gui;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

/** RU display names for the ingredient items used by the potion guide. */
public final class ItemNames {

    private ItemNames() {}

    /** Looked up by raw vanilla item id - the exact mapped field name for this item has moved between versions. */
    private static final Item SCUTE = Registries.ITEM.get(Identifier.of("minecraft", "scute"));

    private static final Map<Item, String> RU = new HashMap<>();

    static {
        RU.put(Items.GLASS_BOTTLE, "Стеклянная бутылка");
        RU.put(Items.GLASS, "Стекло");
        RU.put(Items.NETHER_WART, "Нижний нарост");
        RU.put(Items.BLAZE_POWDER, "Огненный порошок");
        RU.put(Items.BLAZE_ROD, "Жезл ифрита");
        RU.put(Items.GLOWSTONE_DUST, "Светящаяся пыль");
        RU.put(Items.REDSTONE, "Редстоун");
        RU.put(Items.GLISTERING_MELON_SLICE, "Мерцающий ломтик дыни");
        RU.put(Items.MELON_SLICE, "Ломтик дыни");
        RU.put(Items.GOLD_NUGGET, "Золотой самородок");
        RU.put(Items.FERMENTED_SPIDER_EYE, "Ферментированный паучий глаз");
        RU.put(Items.SPIDER_EYE, "Паучий глаз");
        RU.put(Items.SUGAR, "Сахар");
        RU.put(Items.SUGAR_CANE, "Сахарный тростник");
        RU.put(Items.BROWN_MUSHROOM, "Коричневый гриб");
        RU.put(Items.TURTLE_HELMET, "Панцирь черепахи");
        RU.put(SCUTE, "Чешуйка черепахи");
        RU.put(Items.RABBIT_FOOT, "Кроличья лапка");
        RU.put(Items.GHAST_TEAR, "Слеза гаста");
        RU.put(Items.MAGMA_CREAM, "Магменный крем");
        RU.put(Items.SLIME_BALL, "Слизневый шарик");
        RU.put(Items.PUFFERFISH, "Рыба-шар");
        RU.put(Items.GOLDEN_CARROT, "Золотая морковь");
        RU.put(Items.CARROT, "Морковь");
        RU.put(Items.PHANTOM_MEMBRANE, "Перепонка фантома");
        RU.put(Items.GUNPOWDER, "Порох");
        RU.put(Items.DRAGON_BREATH, "Дыхание дракона");
    }

    public static String get(Item item) {
        if (Lang.isRu()) {
            String ru = RU.get(item);
            if (ru != null) return ru;
        }
        return item.getName().getString();
    }
}
