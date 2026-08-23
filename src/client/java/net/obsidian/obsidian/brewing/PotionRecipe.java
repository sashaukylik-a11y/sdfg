package net.obsidian.obsidian.brewing;

import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.registry.entry.RegistryEntry;

import java.util.List;
import java.util.Locale;

/**
 * Represents one brewable potion with its name, icon, and brewing steps.
 *
 * The icon is built with the actual potion contents (via
 * {@link PotionContentsComponent}) so it renders as the correct coloured
 * potion in the guide.
 *
 * effectKey/kind/tier are parsed out of the English name automatically so
 * the guide can render a Russian display name too, without needing every
 * call site in ObsidianBrewingRecipes to be touched.
 */
public final class PotionRecipe {

    public enum Kind { NORMAL, SPLASH, LINGERING }
    public enum Tier { BASE, STRONG, EXTENDED }

    /** Original English name as passed in, unmodified (used for icon/effect parsing). */
    public final String rawName;
    /** Display name for EN, with a "I" tier suffix added to base-tier effect potions. */
    public final String name;
    public final ItemStack icon;
    public final List<BrewingStep> steps;
    public final RegistryEntry<Potion> potionType;

    public final String effectKey;
    public final Kind kind;
    public final Tier tier;

    public PotionRecipe(String name, Item resultItem, RegistryEntry<Potion> potionType, List<BrewingStep> steps) {
        this.rawName = name;
        this.potionType = potionType;
        this.steps = List.copyOf(steps);
        this.icon = potionType != null
                ? PotionContentsComponent.createStack(resultItem, potionType)
                : new ItemStack(resultItem);

        Kind k = Kind.NORMAL;
        String base = name;
        if (base.startsWith("Splash ")) { k = Kind.SPLASH; base = base.substring("Splash ".length()); }
        else if (base.startsWith("Lingering ")) { k = Kind.LINGERING; base = base.substring("Lingering ".length()); }
        this.kind = k;

        Tier t = Tier.BASE;
        if (base.endsWith(" (Extended)")) { t = Tier.EXTENDED; base = base.substring(0, base.length() - " (Extended)".length()); }
        else if (base.endsWith(" II")) { t = Tier.STRONG; base = base.substring(0, base.length() - 3); }
        else if (base.endsWith(" IV")) { t = Tier.STRONG; base = base.substring(0, base.length() - 3); }
        this.tier = t;

        String key = base;
        if (key.startsWith("Potion of the ")) key = key.substring("Potion of the ".length());
        else if (key.startsWith("Potion of ")) key = key.substring("Potion of ".length());
        else if (key.endsWith(" Potion")) key = key.substring(0, key.length() - " Potion".length());
        this.effectKey = key.toLowerCase(Locale.ROOT);

        // Add a "I" tier marker to base-tier effect potions (Strength -> Strength I)
        // so tier is visually obvious at a glance, matching the "II" that already
        // appears on strong potions. The three brewing-base potions (Awkward/Thick/
        // Mundane) have no tiers and are left untouched.
        boolean isBaseType = effectKey.equals("awkward") || effectKey.equals("thick") || effectKey.equals("mundane");
        this.name = (t == Tier.BASE && !isBaseType) ? (name + " I") : name;
    }

    /** Localized display name for the guide UI. */
    public String displayName(net.obsidian.obsidian.gui.Lang lang) {
        if (lang == net.obsidian.obsidian.gui.Lang.EN) {
            return name;
        }
        return PotionNames.ru(effectKey, kind, tier);
    }
}
