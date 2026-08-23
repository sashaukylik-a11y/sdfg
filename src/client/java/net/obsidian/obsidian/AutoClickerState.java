package net.obsidian.obsidian;

/**
 * Состояние Auto Clicker.
 *
 * STANDART режим:
 *   - Выбор ЛКМ или ПКМ
 *   - Настраиваемый бинд (хранится как GLFW key code)
 *   - Нажал бинд → включился, ещё раз → выключился
 *
 * HOLD режим:
 *   - Выбор ЛКМ / ПКМ / BOTH
 *   - Зажал выбранную кнопку → кликер работает, отпустил → стоп
 *   - Бинда нет
 *
 * X (паника) НЕ отключает кликер.
 */
public final class AutoClickerState {

    public enum SpeedMode  { MS, CPS }
    public enum ClickMode  { LMB, RMB }         // какую кнопку симулировать
    public enum MainMode   { STANDART, HOLD }
    public enum HoldTarget { LMB, RMB, BOTH }   // только для HOLD

    // ── Общий режим ───────────────────────────────────────────────────────
    private static volatile MainMode   mainMode   = MainMode.STANDART;

    // ── STANDART ──────────────────────────────────────────────────────────
    private static volatile boolean   stdEnabled  = false;
    private static volatile ClickMode stdClick    = ClickMode.LMB;
    private static volatile int       stdBindKey  = org.lwjgl.glfw.GLFW.GLFW_KEY_K; // default K

    // ── HOLD ──────────────────────────────────────────────────────────────
    private static volatile HoldTarget holdTarget = HoldTarget.LMB;

    // ── Скорость (общая для обоих режимов) ────────────────────────────────
    private static volatile SpeedMode speedMode  = SpeedMode.CPS;
    private static volatile int       delayMs    = 100;   // 1–1000
    private static volatile int       cpsValue   = 10;    // 1–1000

    // ── Внутренние таймеры (два таймера для BOTH) ─────────────────────────
    private static volatile long lastLmbMs = 0;
    private static volatile long lastRmbMs = 0;

    // ── Лейбл бинда для отображения ───────────────────────────────────────
    private static volatile String bindLabel = "K";

    private AutoClickerState() {}

    // ── Main mode ─────────────────────────────────────────────────────────
    public static MainMode   getMainMode()            { return mainMode; }
    public static void       setMainMode(MainMode m)  { mainMode = m; stdEnabled = false; }

    // ── STANDART ──────────────────────────────────────────────────────────
    public static boolean   isStdEnabled()            { return stdEnabled; }
    public static void      setStdEnabled(boolean v)  { stdEnabled = v; }
    public static void      toggleStd()               { stdEnabled = !stdEnabled; }

    public static ClickMode getStdClick()             { return stdClick; }
    public static void      setStdClick(ClickMode c)  { stdClick = c; }

    public static int       getStdBindKey()           { return stdBindKey; }
    public static void      setStdBindKey(int key, String label) {
        stdBindKey = key;
        bindLabel  = label;
    }
    public static String    getBindLabel()            { return bindLabel; }

    // ── HOLD ──────────────────────────────────────────────────────────────
    public static HoldTarget getHoldTarget()              { return holdTarget; }
    public static void       setHoldTarget(HoldTarget t)  { holdTarget = t; }

    // ── Скорость ──────────────────────────────────────────────────────────
    public static SpeedMode getSpeedMode()             { return speedMode; }
    public static void      setSpeedMode(SpeedMode m)  { speedMode = m; }

    public static int  getDelayMs()          { return delayMs; }
    public static void setDelayMs(int v)     { delayMs = Math.max(1, Math.min(1000, v)); }

    public static int  getCpsValue()         { return cpsValue; }
    public static void setCpsValue(int v)    { cpsValue = Math.max(1, Math.min(1000, v)); }

    public static long getIntervalMs() {
        if (speedMode == SpeedMode.MS) return delayMs;
        return Math.max(1L, 1000L / cpsValue);
    }

    // ── Таймеры ───────────────────────────────────────────────────────────
    public static long getLastLmbMs()       { return lastLmbMs; }
    public static void setLastLmbMs(long t) { lastLmbMs = t; }

    public static long getLastRmbMs()       { return lastRmbMs; }
    public static void setLastRmbMs(long t) { lastRmbMs = t; }

    // ── Удобный метод: должен ли кликер сейчас кликать ЛКМ/ПКМ ──────────
    // Вызывается из миксина каждый тик
    public static boolean shouldClickLmb(boolean lmbDown, boolean rmbDown) {
        if (mainMode == MainMode.STANDART) {
            if (!stdEnabled) return false;
            return stdClick == ClickMode.LMB;
        } else { // HOLD
            if (holdTarget == HoldTarget.LMB)  return lmbDown;
            if (holdTarget == HoldTarget.BOTH)  return lmbDown;
            return false;
        }
    }

    public static boolean shouldClickRmb(boolean lmbDown, boolean rmbDown) {
        if (mainMode == MainMode.STANDART) {
            if (!stdEnabled) return false;
            return stdClick == ClickMode.RMB;
        } else { // HOLD
            if (holdTarget == HoldTarget.RMB)  return rmbDown;
            if (holdTarget == HoldTarget.BOTH)  return rmbDown;
            return false;
        }
    }
}
