package net.obsidian.obsidian.gui;

/**
 * Very small language-toggle used by the potion guide UI. This is
 * independent of Minecraft's own system language setting - it only
 * affects Obsidian's custom screens (potion guide, potion detail,
 * ingredient info).
 */
public enum Lang {
    EN,
    RU;

    private static volatile Lang current = EN;

    public static Lang current() {
        return current;
    }

    public static void toggle() {
        current = (current == EN) ? RU : EN;
    }

    public static boolean isRu() {
        return current == RU;
    }
}
