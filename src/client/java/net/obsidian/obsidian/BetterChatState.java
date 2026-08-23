package net.obsidian.obsidian;

/**
 * Глобальное состояние BetterGameplay.
 *
 * Авто-атака: включается одним нажатием ЛКМ (без прыжка).
 * No Particles: убирает все частицы.
 * Panic (X): стоп авто-атака + авто-кликер + see-invis + авто-варка.
 */
public final class BetterChatState {

    // ── Авто-атака (один режим — always, без прыжка) ──────────────────────
    private static volatile boolean autoAttackEnabled = false;

    // ── No Particles ───────────────────────────────────────────────────────

    // ── See Invis (chatColour slot) ────────────────────────────────────────
    private static volatile boolean chatColourEnabled = false;

    // ── RGB tick (для совместимости с BetterChatAutoAttack) ───────────────
    private static volatile long rgbTick = 0;

    // ── Panic (X key) ─────────────────────────────────────────────────────
    private static volatile boolean panicActive    = false;
    private static volatile long    xHoldStartTick = -1;
    private static final   long     X_HOLD_TICKS   = 60;  // 3 секунды

    // ── Флаг: ЛКМ уже была нажата (чтобы не тоглить на каждый тик) ───────
    private static volatile boolean lmbWasPressed = false;

    private BetterChatState() {}

    // ── Авто-атака ────────────────────────────────────────────────────────

    public static boolean isAutoAttackEnabled()           { return autoAttackEnabled && !panicActive; }
    public static void    setAutoAttackEnabled(boolean v) { autoAttackEnabled = v; }
    public static void    toggleAutoAttack()              { autoAttackEnabled = !autoAttackEnabled; }

    public static boolean getLmbWasPressed()           { return lmbWasPressed; }
    public static void    setLmbWasPressed(boolean v)  { lmbWasPressed = v; }

    // ── Совместимость с BetterChatAutoAttack ─────────────────────────────
    // Весь код авто-атаки теперь здесь, но BetterChatAutoAttack.register() ещё вызывается.
    // Используем единый флаг.
    public static boolean isBetterChatEnabled()           { return autoAttackEnabled; }
    public static void    setBetterChatEnabled(boolean v) { autoAttackEnabled = v; }

    public static boolean isBetterChatPlusEnabled()           { return false; }
    public static void    setBetterChatPlusEnabled(boolean v) {}

    public static boolean isBetterChatPlus2Enabled()           { return chatColourEnabled; }
    public static void    setBetterChatPlus2Enabled(boolean v) { chatColourEnabled = v; }

    public static boolean isAnyBetterChatActive()  { return autoAttackEnabled || chatColourEnabled; }
    public static boolean isAlwaysAttackMode()     { return autoAttackEnabled && !panicActive; }
    public static boolean isJumpAttackMode()       { return false; } // убрано
    public static boolean isBetterChatSeeInvis()   { return chatColourEnabled && !panicActive; }

    // ── No Particles ───────────────────────────────────────────────────────

    // ── Заглушки (ник убран) ──────────────────────────────────────────────
    public static String  getCustomNick()          { return ""; }
    public static void    setCustomNick(String n)  {}
    public static boolean hasCustomNick()          { return false; }
    public static String  getChatColourPrefix()         { return ""; }
    public static void    setChatColourPrefix(String p) {}
    public static boolean hasChatColourPrefix()         { return false; }

    // ── RGB tick ──────────────────────────────────────────────────────────
    public static void advanceRgbTick() { rgbTick++; }
    public static long getRgbTick()     { return rgbTick; }

    // ── Panic ─────────────────────────────────────────────────────────────
    public static boolean isPanicActive() { return panicActive; }

    public static void activatePanic() {
        panicActive       = true;
        xHoldStartTick    = -1;
        autoAttackEnabled = false;
    }

    public static boolean tickXHold(long tick) {
        if (xHoldStartTick < 0) xHoldStartTick = tick;
        if (tick - xHoldStartTick >= X_HOLD_TICKS) {
            panicActive    = false;
            xHoldStartTick = -1;
            return true;
        }
        return false;
    }

    public static void resetXHold() { xHoldStartTick = -1; }

    public static float xHoldProgress(long tick) {
        if (xHoldStartTick < 0 || !panicActive) return 0f;
        return Math.min(1f, (tick - xHoldStartTick) / (float) X_HOLD_TICKS);
    }
}
