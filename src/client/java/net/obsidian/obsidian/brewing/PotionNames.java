package net.obsidian.obsidian.brewing;

import java.util.HashMap;
import java.util.Map;

/** Builds a Russian display name for a potion recipe from its effect key/kind/tier. */
public final class PotionNames {

    private PotionNames() {}

    private static final Map<String, String> EFFECT_RU = new HashMap<>();
    static {
        EFFECT_RU.put("awkward", "неопределённое");
        EFFECT_RU.put("thick", "крепкое");
        EFFECT_RU.put("mundane", "тусклое");
        EFFECT_RU.put("strength", "силы");
        EFFECT_RU.put("healing", "лечения");
        EFFECT_RU.put("harming", "урона");
        EFFECT_RU.put("swiftness", "скорости");
        EFFECT_RU.put("slowness", "замедления");
        EFFECT_RU.put("leaping", "прыгучести");
        EFFECT_RU.put("regeneration", "регенерации");
        EFFECT_RU.put("fire resistance", "огнестойкости");
        EFFECT_RU.put("water breathing", "водного дыхания");
        EFFECT_RU.put("night vision", "ночного зрения");
        EFFECT_RU.put("invisibility", "невидимости");
        EFFECT_RU.put("poison", "яда");
        EFFECT_RU.put("turtle master", "мастера черепах");
        EFFECT_RU.put("slow falling", "медленного падения");
        EFFECT_RU.put("weakness", "слабости");
    }

    public static String ru(String effectKey, PotionRecipe.Kind kind, PotionRecipe.Tier tier) {
        String effect = EFFECT_RU.getOrDefault(effectKey, effectKey);
        boolean isBaseType = effectKey.equals("awkward") || effectKey.equals("thick") || effectKey.equals("mundane");

        String kindPrefix = switch (kind) {
            case NORMAL -> "Зелье";
            case SPLASH -> "Бросаемое зелье";
            case LINGERING -> "Задерживающееся зелье";
        };

        StringBuilder sb = new StringBuilder(kindPrefix);
        if (isBaseType) {
            sb.append(' ').append(effect);
        } else {
            sb.append(" (").append(effect).append(')');
        }

        switch (tier) {
            case STRONG -> sb.append(" II");
            case EXTENDED -> sb.append(" (длит.)");
            case BASE -> { if (!isBaseType) sb.append(" I"); }
        }
        return sb.toString();
    }
}
