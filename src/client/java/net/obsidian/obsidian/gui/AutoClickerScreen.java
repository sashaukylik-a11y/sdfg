package net.obsidian.obsidian.gui;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.obsidian.obsidian.AutoClickerState;
import org.lwjgl.glfw.GLFW;

/**
 * AutoClicker экран — точный стиль Meteor Client.
 * Два блока окон: STANDART | HOLD, как категории в Meteor.
 */
public class AutoClickerScreen extends Screen {

    // ── Meteor exact palette ──────────────────────────────────────────
    private static final int C_BG        = 0xF01E2327;
    private static final int C_BG_HDR    = 0xF01A1F22;
    private static final int C_BG_ROW    = 0xF01E2327;
    private static final int C_BG_HOV    = 0xF0252D31;
    private static final int C_BG_ON     = 0xF0202A2E;
    private static final int C_BG_ON_HOV = 0xF0263238;
    private static final int C_BG_BTN    = 0xF01A2024;
    private static final int C_BG_BTN_H  = 0xF0222C30;
    private static final int C_BG_BTN_ON = 0xF01C2C38;

    private static final int C_BORDER    = 0xFF2F3B3F;
    private static final int C_SEP       = 0xFF2A3338;
    private static final int C_SEP_SEC   = 0xFF3A4548;

    private static final int C_ACCENT_A  = 0xFF22AADD;
    private static final int C_ACCENT_B  = 0xFF44FFEE;

    private static final int C_CHECK_ON  = 0xFF44CCFF;
    private static final int C_CHECK_OFF = 0xFF3A4548;
    private static final int C_CHECK_BG  = 0xFF1A2124;

    private static final int C_TEXT      = 0xFFE0E4E6;
    private static final int C_TEXT_DIM  = 0xFF6A7E85;
    private static final int C_TEXT_ON   = 0xFF44DDFF;
    private static final int C_TITLE     = 0xFF88DDFF;
    private static final int C_SHADOW    = 0xCC000000;

    // ── Layout ───────────────────────────────────────────────────────
    private static final int PW     = 280;
    private static final int PAD    = 6;
    private static final int HDR_H  = 42;
    private static final int TAB_H  = 17;
    private static final int ROW_H  = 22;
    private static final int BTN_H  = 20;
    private static final int CHECK  = 8;
    private static final int GAP    = 1;
    private static final int FH     = 16;

    // ── State ────────────────────────────────────────────────────────
    private int panelX, panelY, panelH;
    private int tabStdX, tabHoldX, tabY, tabW;
    private int toggleY, bindY, clickY, speedY, fieldY;
    private int lmbX, rmbX, bothX, btnW2, btnW3;
    private int msX, cpsX;
    private int minX, plusX;
    private TextFieldWidget field;
    private boolean waitBind = false;

    public AutoClickerScreen() { super(Text.literal("Auto Clicker")); }

    private boolean isStd() { return AutoClickerState.getMainMode() == AutoClickerState.MainMode.STANDART; }
    private boolean isCps() { return AutoClickerState.getSpeedMode() == AutoClickerState.SpeedMode.CPS; }

    private int calcH() {
        int h = HDR_H + 1 + TAB_H + 1;  // header + sep + tabs + sep
        h += ROW_H + GAP;                 // ON/OFF row
        if (isStd()) h += ROW_H + GAP;   // bind row
        h += BTN_H + GAP;                 // LMB/RMB buttons
        h += 1 + 17 + 1;                  // speed section header
        h += BTN_H + GAP;                 // MS/CPS buttons
        h += FH + PAD + 4;                // value + +/-
        return h;
    }

    @Override
    protected void init() {
        super.init();
        rebuildField();
    }

    private void rebuildField() {
        if (field != null) { remove(field); field = null; }
        panelH = calcH();
        panelX = (width  - PW) / 2;
        panelY = (height - panelH) / 2;

        int fy = panelY + panelH - PAD - FH - 2;
        int fw = PW - PAD * 2 - 56;

        field = new TextFieldWidget(textRenderer, panelX + PAD + 4, fy, fw, FH, Text.empty());
        field.setMaxLength(5);
        field.setText(isCps()
                ? String.valueOf(AutoClickerState.getCpsValue())
                : String.valueOf(AutoClickerState.getDelayMs()));
        field.setChangedListener(s -> {
            try {
                int v = Integer.parseInt(s.trim());
                if (isCps()) AutoClickerState.setCpsValue(v);
                else         AutoClickerState.setDelayMs(v);
            } catch (NumberFormatException ignored) {}
        });
        addDrawableChild(field);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        panelH = calcH();
        panelX = (width  - PW) / 2;
        panelY = (height - panelH) / 2;

        // shadow
        ctx.fill(panelX + 3, panelY + 4, panelX + PW + 3, panelY + panelH + 4, C_SHADOW);
        // body
        ctx.fill(panelX, panelY, panelX + PW, panelY + panelH, C_BG);
        // header bg
        ctx.fill(panelX, panelY, panelX + PW, panelY + HDR_H, C_BG_HDR);
        // accent bar 3px
        for (int i = 0; i < PW; i++) {
            float t = (float) i / PW;
            ctx.fill(panelX + i, panelY, panelX + i + 1, panelY + 3, lerp(C_ACCENT_A, C_ACCENT_B, t));
        }
        brd(ctx, panelX, panelY, PW, panelH, C_BORDER);

        // header text
        ctx.drawTextWithShadow(textRenderer, Text.literal("AUTO CLICKER"),
                panelX + PAD + 4, panelY + 8, C_TITLE);
        ctx.drawTextWithShadow(textRenderer, Text.literal("§8автоматические клики"),
                panelX + PAD + 4, panelY + 22, C_TEXT_DIM);

        ctx.fill(panelX, panelY + HDR_H, panelX + PW, panelY + HDR_H + 1, C_SEP);

        int cy = panelY + HDR_H + 1;

        // ── Tabs ─────────────────────────────────────────────────────
        tabY  = cy;
        tabW  = (PW - 1) / 2;
        tabStdX  = panelX;
        tabHoldX = panelX + tabW + 1;
        boolean std = isStd();

        drawTab(ctx, tabStdX,  cy, tabW, std,  hov(mx,my, tabStdX,  cy, tabW, TAB_H), "СТАНДАРТ");
        ctx.fill(panelX + tabW, cy, panelX + tabW + 1, cy + TAB_H, C_SEP);
        drawTab(ctx, tabHoldX, cy, PW - tabW - 1, !std,
                hov(mx,my, tabHoldX, cy, PW-tabW-1, TAB_H), "УДЕРЖАНИЕ");
        cy += TAB_H;
        ctx.fill(panelX, cy, panelX + PW, cy + 1, C_SEP_SEC);
        cy += 1;

        // ── ON/OFF toggle ─────────────────────────────────────────────
        toggleY = cy;
        if (std) {
            boolean en = AutoClickerState.isStdEnabled();
            drawCheckRow(ctx, panelX, cy, PW, mx, my, en,
                    en ? "ВКЛЮЧЁН" : "ВЫКЛЮЧЕН",
                    en ? "§8кликает по биндингу" : "§8не активен");
        } else {
            drawInfoRow(ctx, panelX, cy, PW, "Удерживай кнопку — кликер работает");
        }
        cy += ROW_H + GAP;

        // ── Bind ─────────────────────────────────────────────────────
        bindY = -1;
        if (std) {
            bindY = cy;
            boolean wbh = hov(mx,my, panelX, cy, PW, ROW_H);
            drawCheckRow(ctx, panelX, cy, PW, mx, my, waitBind,
                    waitBind ? "Нажми клавишу..." : "Клавиша: " + AutoClickerState.getBindLabel(),
                    waitBind ? "§8ESC = отмена" : "§8кнопка активации");
            cy += ROW_H + GAP;
        }

        // ── Click buttons ─────────────────────────────────────────────
        ctx.fill(panelX, cy, panelX + PW, cy + 1, C_SEP);
        cy += 1;
        clickY = cy;
        if (std) {
            btnW2 = (PW - 1) / 2;
            lmbX = panelX; rmbX = panelX + btnW2 + 1; bothX = -1;
            boolean lmb = AutoClickerState.getStdClick() == AutoClickerState.ClickMode.LMB;
            drawModeBtn(ctx, lmbX,  cy, btnW2, BTN_H, "ЛКМ",  lmb,  hov(mx,my, lmbX,  cy, btnW2, BTN_H));
            ctx.fill(panelX + btnW2, cy, panelX + btnW2 + 1, cy + BTN_H, C_SEP);
            drawModeBtn(ctx, rmbX,  cy, PW-btnW2-1, BTN_H, "ПКМ", !lmb, hov(mx,my, rmbX, cy, PW-btnW2-1, BTN_H));
        } else {
            btnW3 = (PW - 2) / 3;
            lmbX = panelX; rmbX = panelX + btnW3 + 1; bothX = panelX + (btnW3+1)*2;
            boolean lmb  = AutoClickerState.getHoldTarget() == AutoClickerState.HoldTarget.LMB;
            boolean rmb  = AutoClickerState.getHoldTarget() == AutoClickerState.HoldTarget.RMB;
            boolean both = AutoClickerState.getHoldTarget() == AutoClickerState.HoldTarget.BOTH;
            drawModeBtn(ctx, lmbX,  cy, btnW3, BTN_H, "ЛКМ",  lmb,  hov(mx,my, lmbX,  cy, btnW3, BTN_H));
            ctx.fill(rmbX-1, cy, rmbX, cy+BTN_H, C_SEP);
            drawModeBtn(ctx, rmbX,  cy, btnW3, BTN_H, "ПКМ",  rmb,  hov(mx,my, rmbX,  cy, btnW3, BTN_H));
            ctx.fill(bothX-1, cy, bothX, cy+BTN_H, C_SEP);
            drawModeBtn(ctx, bothX, cy, PW-(btnW3+1)*2, BTN_H, "ОБА", both, hov(mx,my, bothX, cy, PW-(btnW3+1)*2, BTN_H));
        }
        cy += BTN_H + GAP;

        // ── Speed section ─────────────────────────────────────────────
        ctx.fill(panelX, cy, panelX + PW, cy + 1, C_SEP_SEC);
        cy += 1;
        ctx.fill(panelX, cy, panelX + PW, cy + 16, C_BG_HDR);
        ctx.drawTextWithShadow(textRenderer, Text.literal("§8СКОРОСТЬ"),
                panelX + PAD + 4, cy + 4, C_TEXT_DIM);
        cy += 16;
        ctx.fill(panelX, cy, panelX + PW, cy + 1, C_SEP);
        cy += 1;
        speedY = cy;
        int spW = (PW - 1) / 2;
        msX = panelX; cpsX = panelX + spW + 1;
        boolean ms = !isCps();
        drawModeBtn(ctx, msX,  cy, spW, BTN_H, "Миллисекунды", ms,  hov(mx,my, msX,  cy, spW, BTN_H));
        ctx.fill(panelX+spW, cy, panelX+spW+1, cy+BTN_H, C_SEP);
        drawModeBtn(ctx, cpsX, cy, PW-spW-1, BTN_H, "CPS",  !ms, hov(mx,my, cpsX, cy, PW-spW-1, BTN_H));
        cy += BTN_H + GAP;

        // ── Value row ─────────────────────────────────────────────────
        ctx.fill(panelX, cy, panelX + PW, cy + 1, C_SEP);
        cy += 1;
        fieldY = cy;

        // value display (large, bright)
        String valLabel = isCps() ? "CPS: " : "мс:  ";
        String valNum   = isCps()
                ? String.valueOf(AutoClickerState.getCpsValue())
                : String.valueOf(AutoClickerState.getDelayMs());

        int labelX = panelX + PAD + 4;
        int numX   = labelX + textRenderer.getWidth(valLabel) + 2;

        ctx.drawTextWithShadow(textRenderer, Text.literal("§8" + valLabel),
                labelX, cy + (FH - textRenderer.fontHeight)/2 + 2, C_TEXT_DIM);
        ctx.drawTextWithShadow(textRenderer, Text.literal("§b" + valNum),
                numX, cy + (FH - textRenderer.fontHeight)/2 + 2, C_TEXT_ON);

        // +/- buttons (Meteor style: small square buttons on right)
        int smW = 20, smH = FH - 2;
        minX  = panelX + PW - smW * 2 - PAD - 3;
        plusX = panelX + PW - smW - PAD;
        drawSmBtn(ctx, minX,  cy + 1, smW, smH, "−", hov(mx,my, minX,  cy+1, smW, smH));
        drawSmBtn(ctx, plusX, cy + 1, smW, smH, "+", hov(mx,my, plusX, cy+1, smW, smH));

        // reposition text field
        if (field != null) {
            field.setX(numX + textRenderer.getWidth(valNum) + 4);
            field.setY(cy + 1);
            field.setWidth(Math.max(10, minX - (numX + textRenderer.getWidth(valNum) + 8)));
        }

        super.render(ctx, mx, my, delta);
    }

    // ── Draw helpers ─────────────────────────────────────────────────────

    private void drawTab(DrawContext ctx, int x, int y, int w,
                         boolean active, boolean h, String label) {
        int bg = active ? C_BG_ON : (h ? C_BG_HOV : C_BG_HDR);
        ctx.fill(x, y, x + w, y + TAB_H, bg);
        if (active) {
            // mini accent bar at top of active tab
            for (int i = 0; i < w; i++) {
                float t = (float) i / w;
                ctx.fill(x + i, y, x + i + 1, y + 2, lerp(C_ACCENT_A, C_ACCENT_B, t));
            }
        }
        int lw = textRenderer.getWidth(label);
        int lc = active ? C_TEXT_ON : C_TEXT_DIM;
        ctx.drawTextWithShadow(textRenderer, Text.literal(label),
                x + (w - lw) / 2, y + (TAB_H - textRenderer.fontHeight) / 2, lc);
    }

    // Строка с чекбоксом — точно как Meteor модуль
    private void drawCheckRow(DrawContext ctx, int rx, int ry, int rw, int mx, int my,
                               boolean on, String label, String sub) {
        boolean h = hov(mx, my, rx, ry, rw, ROW_H);
        int bg = on ? (h ? C_BG_ON_HOV : C_BG_ON) : (h ? C_BG_HOV : C_BG_ROW);
        ctx.fill(rx, ry, rx + rw, ry + ROW_H, bg);
        ctx.fill(rx, ry + ROW_H - 1, rx + rw, ry + ROW_H, C_SEP);

        if (on) {
            // left accent strip
            for (int i = 0; i < ROW_H; i++) {
                float t = (float) i / ROW_H;
                ctx.fill(rx, ry + i, rx + 2, ry + i + 1, lerp(C_ACCENT_A, C_ACCENT_B, t));
            }
        }

        // checkbox (right)
        int chkX = rx + rw - CHECK - PAD;
        int chkY = ry + (ROW_H - 10) / 2;
        ctx.fill(chkX - 1, chkY - 1, chkX + CHECK + 1, chkY + 11, C_CHECK_BG);
        ctx.fill(chkX, chkY, chkX + CHECK, chkY + 10, on ? C_CHECK_ON : C_CHECK_OFF);

        // texts
        int ty = ry + (ROW_H - textRenderer.fontHeight * 2 - 2) / 2;
        ctx.drawTextWithShadow(textRenderer, Text.literal(label),
                rx + PAD + 6, ty, on ? C_TEXT_ON : C_TEXT);
        ctx.drawTextWithShadow(textRenderer, Text.literal(sub),
                rx + PAD + 6, ty + textRenderer.fontHeight + 2, C_TEXT_DIM);
    }

    private void drawInfoRow(DrawContext ctx, int rx, int ry, int rw, String text) {
        ctx.fill(rx, ry, rx + rw, ry + ROW_H, C_BG_ROW);
        ctx.fill(rx, ry + ROW_H - 1, rx + rw, ry + ROW_H, C_SEP);
        int tw = textRenderer.getWidth(text);
        ctx.drawTextWithShadow(textRenderer, Text.literal("§8" + text),
                rx + (rw - tw) / 2, ry + (ROW_H - textRenderer.fontHeight) / 2, C_TEXT_DIM);
    }

    private void drawModeBtn(DrawContext ctx, int x, int y, int w, int h,
                              String label, boolean on, boolean hov) {
        int bg = on ? (hov ? C_BG_ON_HOV : C_BG_ON) : (hov ? C_BG_HOV : C_BG_BTN);
        ctx.fill(x, y, x + w, y + h, bg);
        if (on) {
            // mini accent top
            for (int i = 0; i < w; i++) {
                float t = (float) i / w;
                ctx.fill(x + i, y, x + i + 1, y + 2, lerp(C_ACCENT_A, C_ACCENT_B, t));
            }
        }
        int lw = textRenderer.getWidth(label);
        ctx.drawTextWithShadow(textRenderer, Text.literal(label),
                x + (w - lw) / 2, y + (h - textRenderer.fontHeight) / 2,
                on ? C_TEXT_ON : C_TEXT_DIM);
    }

    private void drawSmBtn(DrawContext ctx, int x, int y, int w, int h,
                           String label, boolean hov) {
        ctx.fill(x, y, x + w, y + h, hov ? C_BG_HOV : C_BG_BTN);
        brd(ctx, x, y, w, h, C_SEP);
        int lw = textRenderer.getWidth(label);
        ctx.drawTextWithShadow(textRenderer, Text.literal(label),
                x + (w - lw) / 2, y + (h - textRenderer.fontHeight) / 2, C_TEXT_ON);
    }

    private void brd(DrawContext ctx, int x, int y, int w, int h, int c) {
        ctx.fill(x, y, x + w, y + 1, c);
        ctx.fill(x, y + h - 1, x + w, y + h, c);
        ctx.fill(x, y, x + 1, y + h, c);
        ctx.fill(x + w - 1, y, x + w, y + h, c);
    }

    private boolean hov(int mx, int my, int rx, int ry, int rw, int rh) {
        return mx >= rx && mx < rx + rw && my >= ry && my < ry + rh;
    }

    private static int lerp(int a, int b, float t) {
        int ar=(a>>16)&0xFF, ag=(a>>8)&0xFF, ab=a&0xFF;
        int br=(b>>16)&0xFF, bg=(b>>8)&0xFF, bb=b&0xFF;
        return 0xFF000000
                | ((int)(ar+(br-ar)*t)<<16)
                | ((int)(ag+(bg-ag)*t)<<8)
                |  (int)(ab+(bb-ab)*t);
    }

    // ── Input ────────────────────────────────────────────────────────────

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int mx=(int)click.x(), my=(int)click.y();

        if (hov(mx,my, tabStdX,  tabY, tabW, TAB_H)) {
            AutoClickerState.setMainMode(AutoClickerState.MainMode.STANDART);
            clearChildren(); rebuildField(); return true;
        }
        if (hov(mx,my, tabHoldX, tabY, PW-tabW-1, TAB_H)) {
            AutoClickerState.setMainMode(AutoClickerState.MainMode.HOLD);
            clearChildren(); rebuildField(); return true;
        }

        if (isStd() && toggleY >= 0 && hov(mx,my, panelX, toggleY, PW, ROW_H)) {
            AutoClickerState.toggleStd(); return true;
        }
        if (isStd() && bindY >= 0 && hov(mx,my, panelX, bindY, PW, ROW_H)) {
            waitBind = !waitBind; return true;
        }

        if (isStd()) {
            if (hov(mx,my, lmbX, clickY, btnW2, BTN_H)) { AutoClickerState.setStdClick(AutoClickerState.ClickMode.LMB); return true; }
            if (hov(mx,my, rmbX, clickY, PW-btnW2-1, BTN_H)) { AutoClickerState.setStdClick(AutoClickerState.ClickMode.RMB); return true; }
        } else {
            if (hov(mx,my, lmbX, clickY, btnW3, BTN_H))  { AutoClickerState.setHoldTarget(AutoClickerState.HoldTarget.LMB); return true; }
            if (hov(mx,my, rmbX, clickY, btnW3, BTN_H))  { AutoClickerState.setHoldTarget(AutoClickerState.HoldTarget.RMB); return true; }
            if (bothX>=0 && hov(mx,my, bothX, clickY, PW-(btnW3+1)*2, BTN_H)) { AutoClickerState.setHoldTarget(AutoClickerState.HoldTarget.BOTH); return true; }
        }

        int spW = (PW - 1) / 2;
        if (hov(mx,my, msX,  speedY, spW, BTN_H)) { AutoClickerState.setSpeedMode(AutoClickerState.SpeedMode.MS);  clearChildren(); rebuildField(); return true; }
        if (hov(mx,my, cpsX, speedY, PW-spW-1, BTN_H)) { AutoClickerState.setSpeedMode(AutoClickerState.SpeedMode.CPS); clearChildren(); rebuildField(); return true; }

        if (hov(mx,my, minX,  fieldY+1, 20, FH-2)) { step(-1); return true; }
        if (hov(mx,my, plusX, fieldY+1, 20, FH-2)) { step(+1); return true; }

        return super.mouseClicked(click, doubled);
    }

    private void step(int d) {
        if (isCps()) {
            int v = Math.max(1, Math.min(9999, AutoClickerState.getCpsValue() + d));
            AutoClickerState.setCpsValue(v);
        } else {
            int v = Math.max(1, Math.min(9999, AutoClickerState.getDelayMs() + d * 10));
            AutoClickerState.setDelayMs(v);
        }
        if (field != null) field.setText(isCps()
                ? String.valueOf(AutoClickerState.getCpsValue())
                : String.valueOf(AutoClickerState.getDelayMs()));
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        if (v != 0) { step((int) Math.signum(v)); return true; }
        return super.mouseScrolled(mx, my, h, v);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (waitBind) {
            int key = input.key();
            if (key == GLFW.GLFW_KEY_ESCAPE) { waitBind = false; return true; }
            String lbl = GLFW.glfwGetKeyName(key, 0);
            AutoClickerState.setStdBindKey(key, lbl != null ? lbl.toUpperCase() : "KEY_" + key);
            waitBind = false;
            return true;
        }
        if (field != null && field.isFocused() && field.keyPressed(input)) return true;
        if (input.key() == GLFW.GLFW_KEY_ESCAPE) { if (client != null) client.setScreen(null); return true; }
        return super.keyPressed(input);
    }

    @Override public boolean shouldPause() { return false; }
}
