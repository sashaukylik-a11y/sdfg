package net.obsidian.obsidian.gui;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.obsidian.obsidian.brewing.IngredientInfo;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Popup ингредиента — стиль Meteor Client.
 * Purple/cyan, тёмный BG, gradient top bar.
 */
public class IngredientInfoScreen extends Screen {

    // ── Palette ──────────────────────────────────────────────────────────
    private static final int BG        = 0xF0101018;
    private static final int BG2       = 0xF0141422;
    private static final int BORDER    = 0xFF2A2A44;
    private static final int BORDER_HI = 0xFF3A3A5A;
    private static final int SEP       = 0xFF1A1A2C;
    private static final int SHADOW    = 0x88000000;

    private static final int TITLE_C   = 0xFFD4AAFF;
    private static final int HINT_C    = 0xFF556688;
    private static final int TEXT_C    = 0xFFDDDDDD;
    private static final int GOLD_C    = 0xFFFFCC44;
    private static final int HAVE_C    = 0xFF44EE88;
    private static final int MISS_C    = 0xFFEE4444;

    private static final int BTN_BG    = 0xFF0C0C1E;
    private static final int BTN_HOV   = 0xFF141430;
    private static final int BTN_BRD   = 0xFF2A2A50;

    // ── State ────────────────────────────────────────────────────────────
    private final Screen parent;
    private final Item item;
    private final IngredientInfo.Entry info;
    private final List<String> wrappedSource = new ArrayList<>();

    private static final int PANEL_W = 276;
    private int[] langBtnBox = new int[4];

    public IngredientInfoScreen(Screen parent, Item item) {
        super(Text.literal("Ingredient Info"));
        this.parent = parent;
        this.item   = item;
        this.info   = IngredientInfo.get(item);
    }

    private String t(String en, String ru) { return Lang.isRu() ? ru : en; }

    @Override
    protected void init() {
        super.init();
        rewrap();
    }

    private void rewrap() {
        wrappedSource.clear();
        String src = Lang.isRu() ? info.sourceRu : info.sourceEn;
        wrappedSource.addAll(wrap(src, PANEL_W - 20));
    }

    private List<String> wrap(String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        if (text == null || text.isEmpty()) return lines;
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        for (String word : words) {
            String candidate = line.isEmpty() ? word : line + " " + word;
            if (this.textRenderer.getWidth(candidate) > maxWidth && !line.isEmpty()) {
                lines.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(candidate);
            }
        }
        if (!line.isEmpty()) lines.add(line.toString());
        return lines;
    }

    private String stationName(String en) {
        if (en == null) return "";
        if (!Lang.isRu()) return en;
        return switch (en) {
            case "Crafting Table" -> "Крафтинг-стол";
            case "Inventory (2x2) or Crafting Table" -> "Инвентарь (2x2) или крафтинг-стол";
            default -> en;
        };
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        int panelW = PANEL_W;
        int lines  = 3 + wrappedSource.size() + 2
                + (info.craftable ? (2 + info.recipe.size()) : 1);
        int panelH = 24 + lines * 11 + 16;
        panelH = Math.min(panelH, this.height - 20);

        int px = (this.width  - panelW) / 2;
        int py = (this.height - panelH) / 2;

        // Shadow
        ctx.fill(px + 4, py + 5, px + panelW + 4, py + panelH + 5, SHADOW);

        // Body + header
        ctx.fill(px, py, px + panelW, py + panelH, BG);
        ctx.fill(px, py, px + panelW, py + 28, BG2);

        // Gradient top bar
        for (int i = 0; i < panelW; i++) {
            float t = (float) i / panelW;
            int c = lerpColor(0xFF7B5EA7, 0xFF44AACC, t);
            ctx.fill(px + i, py, px + i + 1, py + 2, c);
        }

        brd(ctx, px, py, panelW, panelH, BORDER);
        ctx.fill(px + 1, py + 2, px + panelW - 1, py + 3, 0x22FFFFFF);
        ctx.fill(px + 6, py + 28, px + panelW - 6, py + 29, SEP);

        // Item icon + title
        ctx.drawItem(new ItemStack(item), px + 6, py + 6);
        String title = ItemNames.get(item);
        while (this.textRenderer.getWidth(title) > panelW - 66)
            title = title.substring(0, title.length() - 1);
        ctx.drawTextWithShadow(textRenderer, Text.literal("§l" + title), px + 28, py + 7, TITLE_C);
        ctx.drawTextWithShadow(textRenderer,
                Text.literal("§8" + t("X — back", "X — назад")), px + 28, py + 18, HINT_C);

        // Lang button
        String langLabel = Lang.isRu() ? "RU" : "EN";
        int langW = 26, langH = 13;
        int langX = px + panelW - 6 - langW;
        int langY = py + 8;
        langBtnBox = new int[]{langX, langY, langX + langW, langY + langH};
        boolean langHov = mx >= langX && mx < langX + langW && my >= langY && my < langY + langH;
        ctx.fill(langX, langY, langX + langW, langY + langH, langHov ? BTN_HOV : BTN_BG);
        brd(ctx, langX, langY, langW, langH, BTN_BRD);
        int llw = textRenderer.getWidth(langLabel);
        ctx.drawTextWithShadow(textRenderer, Text.literal("§b" + langLabel),
                langX + (langW - llw) / 2, langY + 3, TEXT_C);

        int cy = py + 34;

        // ── Where to get ─────────────────────────────────────────────
        ctx.drawTextWithShadow(textRenderer,
                Text.literal("§6" + t("Where to get:", "Где добыть:")), px + 8, cy, GOLD_C);
        cy += 11;
        for (String line : wrappedSource) {
            if (cy > py + panelH - 12) break;
            ctx.drawTextWithShadow(textRenderer, Text.literal("§7" + line), px + 8, cy, TEXT_C);
            cy += 10;
        }
        cy += 5;

        // ── Craftable ─────────────────────────────────────────────────
        if (info.craftable) {
            ctx.drawTextWithShadow(textRenderer,
                    Text.literal("§6" + t("Craftable:", "Крафтится:") + " §a✔"), px + 8, cy, TEXT_C);
            cy += 11;
            String station = stationName(info.craftedAt == null || info.craftedAt.isEmpty()
                    ? "Crafting Table" : info.craftedAt);
            ctx.drawTextWithShadow(textRenderer,
                    Text.literal("§8" + t("Station:", "Место:") + " §7" + station
                            + "  §8(" + t("makes", "даёт") + " " + info.recipeOutput + ")"),
                    px + 8, cy, HINT_C);
            cy += 13;
            for (IngredientInfo.CraftIngredient ci : info.recipe) {
                if (cy + 18 > py + panelH - 8) break;
                ctx.drawItem(IngredientInfo.stackOf(ci), px + 8, cy);
                String name = ci.count() + "x " + ItemNames.get(ci.item());
                int maxW = panelW - 42;
                while (this.textRenderer.getWidth(name) > maxW)
                    name = name.substring(0, name.length() - 1);
                ctx.drawTextWithShadow(textRenderer, Text.literal("§f" + name), px + 28, cy + 4, TEXT_C);
                cy += 16;
            }
        } else {
            ctx.drawTextWithShadow(textRenderer,
                    Text.literal("§6" + t("Craftable:", "Крафтится:") + " §c✘ " + t("No", "Нет")),
                    px + 8, cy, TEXT_C);
        }

        super.render(ctx, mx, my, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        if (mx >= langBtnBox[0] && mx < langBtnBox[2] && my >= langBtnBox[1] && my < langBtnBox[3]) {
            Lang.toggle();
            rewrap();
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_X || input.key() == GLFW.GLFW_KEY_ESCAPE) {
            if (this.client != null) this.client.setScreen(parent);
            return true;
        }
        return super.keyPressed(input);
    }

    @Override public boolean shouldPause() { return false; }

    @Override
    public void close() {
        if (this.client != null) this.client.setScreen(parent);
    }

    private static int lerpColor(int a, int b, float t) {
        int ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        return 0xFF000000
                | ((int)(ar + (br - ar) * t) << 16)
                | ((int)(ag + (bg - ag) * t) << 8)
                |  (int)(ab + (bb - ab) * t);
    }

    private void brd(DrawContext ctx, int x, int y, int w, int h, int c) {
        ctx.fill(x, y, x + w, y + 1, c);
        ctx.fill(x, y + h - 1, x + w, y + h, c);
        ctx.fill(x, y, x + 1, y + h, c);
        ctx.fill(x + w - 1, y, x + w, y + h, c);
    }
}
