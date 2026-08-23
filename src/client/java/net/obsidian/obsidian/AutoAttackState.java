package net.obsidian.obsidian;

import org.lwjgl.glfw.GLFW;

/**
 * Состояние Auto Attack меню.
 *  • onlyCrit  — атаковать только при падении (крит)
 *  • silentHud — не показывать tung/tralaleo тексты
 *  • bind      — кастомная клавиша/кнопка (по умолчанию ЛКМ)
 */
public final class AutoAttackState {

    // ── Only Crit ─────────────────────────────────────────────────────────
    private static volatile boolean onlyCrit = false;
    public static boolean isOnlyCrit()           { return onlyCrit; }
    public static void    setOnlyCrit(boolean v) { onlyCrit = v; }

    // ── Silent HUD (скрывать tung tung / tralaleo) ────────────────────────
    private static volatile boolean silentHud = false;
    public static boolean isSilentHud()           { return silentHud; }
    public static void    setSilentHud(boolean v) { silentHud = v; }

    // ── Custom bind (только клавиатура — клавиша или комбо) ────────────────
    // Авто-атака переключается ТОЛЬКО этим биндом. ЛКМ используется движком
    // майнкрафта для самого удара (attack key), это не настраивается здесь.
    // По умолчанию — ALT+C (свободное сочетание, X занят под панику)
    private static volatile int[]    bindKeys  = new int[]{ GLFW.GLFW_KEY_LEFT_ALT, GLFW.GLFW_KEY_C };
    private static volatile String   bindLabel = "ALT+C";

    public static int[]    getBindKeys()  { return bindKeys; }
    public static String   getBindLabel() { return bindLabel; }

    /**
     * Устанавливает бинд по строке вида "ALT+I", "CTRL+SHIFT+F", "Z" и т.д.
     * Возвращает true если успешно распознал.
     */
    public static boolean setBindFromString(String input) {
        input = input.trim().toUpperCase();
        if (input.isEmpty()) return false;

        String[] parts = input.split("\\+");
        int[] codes = new int[parts.length];
        StringBuilder label = new StringBuilder();

        for (int i = 0; i < parts.length; i++) {
            String p = parts[i].trim();
            int code = keyNameToCode(p);
            if (code == GLFW.GLFW_KEY_UNKNOWN) return false;
            codes[i] = code;
            if (i > 0) label.append("+");
            label.append(p);
        }

        bindKeys  = codes;
        bindLabel = label.toString();
        return true;
    }

    /** Проверяет нажато ли комбо прямо сейчас */
    public static boolean isBindPressed(long windowHandle) {
        if (bindKeys.length == 0) return false;
        for (int key : bindKeys) {
            if (GLFW.glfwGetKey(windowHandle, key) != GLFW.GLFW_PRESS) return false;
        }
        return true;
    }

    private static int keyNameToCode(String name) {
        return switch (name) {
            case "ALT", "LALT"   -> GLFW.GLFW_KEY_LEFT_ALT;
            case "RALT"          -> GLFW.GLFW_KEY_RIGHT_ALT;
            case "CTRL", "LCTRL" -> GLFW.GLFW_KEY_LEFT_CONTROL;
            case "RCTRL"         -> GLFW.GLFW_KEY_RIGHT_CONTROL;
            case "SHIFT", "LSHIFT" -> GLFW.GLFW_KEY_LEFT_SHIFT;
            case "RSHIFT"        -> GLFW.GLFW_KEY_RIGHT_SHIFT;
            case "SPACE"         -> GLFW.GLFW_KEY_SPACE;
            case "ENTER"         -> GLFW.GLFW_KEY_ENTER;
            case "TAB"           -> GLFW.GLFW_KEY_TAB;
            case "ESC"           -> GLFW.GLFW_KEY_ESCAPE;
            case "F1"  -> GLFW.GLFW_KEY_F1;  case "F2"  -> GLFW.GLFW_KEY_F2;
            case "F3"  -> GLFW.GLFW_KEY_F3;  case "F4"  -> GLFW.GLFW_KEY_F4;
            case "F5"  -> GLFW.GLFW_KEY_F5;  case "F6"  -> GLFW.GLFW_KEY_F6;
            case "F7"  -> GLFW.GLFW_KEY_F7;  case "F8"  -> GLFW.GLFW_KEY_F8;
            case "F9"  -> GLFW.GLFW_KEY_F9;  case "F10" -> GLFW.GLFW_KEY_F10;
            case "F11" -> GLFW.GLFW_KEY_F11;  case "F12" -> GLFW.GLFW_KEY_F12;
            case "0" -> GLFW.GLFW_KEY_0; case "1" -> GLFW.GLFW_KEY_1;
            case "2" -> GLFW.GLFW_KEY_2; case "3" -> GLFW.GLFW_KEY_3;
            case "4" -> GLFW.GLFW_KEY_4; case "5" -> GLFW.GLFW_KEY_5;
            case "6" -> GLFW.GLFW_KEY_6; case "7" -> GLFW.GLFW_KEY_7;
            case "8" -> GLFW.GLFW_KEY_8; case "9" -> GLFW.GLFW_KEY_9;
            default -> {
                // одиночная буква A-Z
                if (name.length() == 1) {
                    char c = name.charAt(0);
                    if (c >= 'A' && c <= 'Z') yield GLFW.GLFW_KEY_A + (c - 'A');
                }
                yield GLFW.GLFW_KEY_UNKNOWN;
            }
        };
    }


    // ── Клавиша(и) открытия меню Auto Attack (по умолчанию L) ─────────────
    // Поддерживает комбо, например ALT+I, так же как и bind авто-атаки.
    private static volatile int[]  menuKeys      = new int[]{ org.lwjgl.glfw.GLFW.GLFW_KEY_L };
    private static volatile String menuKeyLabel  = "L";

    public static int[]  getMenuKeys()      { return menuKeys; }
    public static String getMenuKeyLabel()  { return menuKeyLabel; }

    /** Ставит меню-бинд из одиночного кода клавиши (обратная совместимость). */
    public static void setMenuKey(int code, String label) {
        menuKeys     = new int[]{ code };
        menuKeyLabel = label;
    }

    /** Ставит меню-бинд из массива кодов (комбо). */
    public static void setMenuKeys(int[] codes, String label) {
        menuKeys     = codes;
        menuKeyLabel = label;
    }

    /**
     * Ставит бинд меню по строке вида "ALT+I", "CTRL+SHIFT+F", "Z" и т.д.
     * Возвращает true если успешно распознал.
     */
    public static boolean setMenuKeyFromString(String input) {
        input = input.trim().toUpperCase();
        if (input.isEmpty()) return false;

        String[] parts = input.split("\\+");
        int[] codes = new int[parts.length];
        StringBuilder label = new StringBuilder();

        for (int i = 0; i < parts.length; i++) {
            String p = parts[i].trim();
            int code = keyNameToCode(p);
            if (code == GLFW.GLFW_KEY_UNKNOWN) return false;
            codes[i] = code;
            if (i > 0) label.append("+");
            label.append(p);
        }

        menuKeys     = codes;
        menuKeyLabel = label.toString();
        return true;
    }

    /** Проверяет, нажато ли комбо меню прямо сейчас. */
    public static boolean isMenuKeyPressed(long windowHandle) {
        if (menuKeys.length == 0) return false;
        for (int key : menuKeys) {
            if (GLFW.glfwGetKey(windowHandle, key) != GLFW.GLFW_PRESS) return false;
        }
        return true;
    }

    private AutoAttackState() {}
}
