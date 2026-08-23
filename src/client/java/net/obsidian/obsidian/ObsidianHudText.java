package net.obsidian.obsidian;

/**
 * Хранит текст для отображения в левом верхнем углу HUD.
 * Текст показывается 3 секунды (60 тиков), затем исчезает.
 */
public final class ObsidianHudText {

    private static volatile String text      = null;
    private static volatile long   showUntil = 0; // System.currentTimeMillis()

    private static final long DURATION_MS = 3000;

    private ObsidianHudText() {}

    /** Показать текст на 3 секунды. Поддерживает §-коды. */
    public static void show(String msg) {
        text      = msg;
        showUntil = System.currentTimeMillis() + DURATION_MS;
    }

    /** Убрать текст немедленно. */
    public static void hide() {
        text      = null;
        showUntil = 0;
    }

    /**
     * Возвращает текущий текст если он ещё активен, иначе null.
     * Вызывается из GameRendererMixin каждый кадр.
     */
    public static String getActiveText() {
        if (text == null) return null;
        if (System.currentTimeMillis() > showUntil) {
            text = null;
            return null;
        }
        return text;
    }
}
