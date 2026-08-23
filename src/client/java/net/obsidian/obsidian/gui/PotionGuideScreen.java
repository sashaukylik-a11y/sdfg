package net.obsidian.obsidian.gui;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.obsidian.obsidian.brewing.BrewingAutoFiller;
import net.obsidian.obsidian.brewing.BrewingStep;
import net.obsidian.obsidian.brewing.IngredientChecker;
import net.obsidian.obsidian.brewing.ObsidianAutoBrewCycle;
import net.obsidian.obsidian.brewing.ObsidianBrewingGuideState;
import net.obsidian.obsidian.brewing.ObsidianBrewingRecipes;
import net.obsidian.obsidian.brewing.PotionRecipe;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Standalone potion guide, opened with B at any time (pre- and post-X).
 * Grid view: every brewable potion as an icon + name, scrollable, with a
 * type-to-search filter box.
 * Detail view: click an icon to see its brewing steps; click any
 * ingredient icon in that list to open its info popup.
 * A RU/EN button in the corner switches the guide's display language.
 * Press X (in-screen) to go back a level. Esc/V closes the screen entirely.
 */
public class PotionGuideScreen extends Screen {

    private static final int COLS = 6;
    private static final int CELL = 36;
    private static final int PAD = 12;
    private static final int HEADER_H = 34;
    private static final int MAX_PANEL_H_MARGIN = 24;

    // ── Meteor-style palette ──────────────────────────────────────────
    private static final int C_BG        = 0xFFdce9f7;
    private static final int C_BORDER    = 0xFF7aa8d4;
    private static final int C_CELL      = 0xFFe8f2fc;
    private static final int C_CELL_HOV  = 0xFFc8dff5;
    private static final int C_TITLE     = 0xFF1a3a6a;
    private static final int C_WHITE     = 0xFF1a3a6a;
    private static final int C_HAVE      = 0xFF44EE88;
    private static final int C_MISS      = 0xFFEE4444;
    private static final int C_GOLD      = 0xFFFFCC44;
    private static final int C_HINT      = 0xFF5580aa;
    private static final int C_SEARCH_BG = 0xFFdce9f7;
    private static final int C_SEARCH_BG_ACTIVE = 0xFFc8dff5;
    private static final int C_BTN       = 0xFFe8f2fc;
    private static final int C_BTN_HOV   = 0xFFc8dff5;
    private static final int C_ACCENT    = 0xFF2a6db5;
    private static final int C_SHADOW    = 0x44000000;

    private final List<PotionRecipe> allRecipes;
    private List<PotionRecipe> filtered;
    private PotionRecipe selected = null;

    /**
     * When true, this screen behaves as a recipe *picker* for the Brewing
     * Stand's "Auto Brew" button instead of the normal guide: clicking a
     * potion doesn't open its step-by-step recipe, it selects that recipe
     * and - if every ingredient (including fuel) is available - fills the
     * currently open Brewing Stand directly and closes. Each grid cell is
     * tinted green/red so it's obvious at a glance what's brewable right
     * now.
     */
    private final boolean brewingMode;

    /**
     * Screen to return to when this guide closes (Esc/X, or after a
     * successful auto-brew fill). When opened in {@code brewingMode} this
     * MUST be the Brewing Stand screen it replaced - closing straight to
     * null instead would leave that screen's still-open ScreenHandler
     * orphaned (the server was never told it closed), which desyncs every
     * slot click after that point. {@code null} for the standalone guide
     * (opened via the N key), which isn't replacing any other screen.
     */
    private final Screen parent;

    /** Row scroll offset in the grid view (in rows, not pixels). */
    private int scrollRow = 0;

    private String searchQuery = "";
    private boolean searchFocused = false;

    public PotionGuideScreen() {
        this(false, null);
    }

    public PotionGuideScreen(boolean brewingMode) {
        this(brewingMode, null);
    }

    public PotionGuideScreen(boolean brewingMode, Screen parent) {
        super(Text.literal(brewingMode ? "Obsidian Auto Brew" : "Obsidian Potion Guide"));
        this.brewingMode = brewingMode;
        this.parent = parent;
        this.allRecipes = ObsidianBrewingRecipes.all();
        this.filtered = allRecipes;
    }

    /**
     * Returns to {@link #parent} instead of nulling the screen outright, so
     * a Brewing Stand this guide replaced is properly restored (and its
     * ScreenHandler stays valid) rather than left open-but-invisible.
     */
    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }

    @Override
    protected void init() {
        super.init();
    }

    private String t(String en, String ru) {
        return Lang.isRu() ? ru : en;
    }

    /** Whether the search box currently has keyboard focus (checked by the N keybind before closing). */
    public boolean isSearchFocused() {
        return searchFocused;
    }

    private void applySearch() {
        if (searchQuery.isEmpty()) {
            filtered = allRecipes;
        } else {
            String q = searchQuery.toLowerCase();
            List<PotionRecipe> out = new ArrayList<>();
            for (PotionRecipe r : allRecipes) {
                if (r.name.toLowerCase().contains(q) || r.effectKey.contains(q)) {
                    out.add(r);
                }
            }
            filtered = out;
        }
        scrollRow = 0;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (selected == null) {
            renderGrid(ctx, mouseX, mouseY);
        } else {
            renderDetail(ctx, mouseX, mouseY);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    // ── grid geometry helpers ──────────────────────────────────────────

    private int totalRows() {
        return Math.max(1, (filtered.size() + COLS - 1) / COLS);
    }

    private int maxVisibleRows() {
        int available = this.height - MAX_PANEL_H_MARGIN * 2 - PAD * 2 - HEADER_H;
        int rows = Math.max(1, available / CELL);
        return Math.min(rows, totalRows());
    }

    private int panelWidth() {
        return COLS * CELL + PAD * 2;
    }

    private int panelHeight(int visibleRows) {
        return visibleRows * CELL + PAD * 2 + HEADER_H;
    }

    private int maxScrollRow() {
        return Math.max(0, totalRows() - maxVisibleRows());
    }

    // lang button bounds, recomputed each render
    private int[] langBtnBox = new int[4];
    // search box bounds
    private int[] searchBox = new int[4];
    // scroll arrow bounds
    private int[] scrollUpBox = new int[4];
    private int[] scrollDownBox = new int[4];

    // ── grid view ───────────────────────────────────────────────────────

    private void renderGrid(DrawContext ctx, int mouseX, int mouseY) {
        int visibleRows = maxVisibleRows();
        int panelW = panelWidth();
        int panelH = panelHeight(visibleRows);

        int px = (this.width - panelW) / 2;
        int py = (this.height - panelH) / 2;

        ctx.fill(px + 4, py + 5, px + panelW + 4, py + panelH + 5, C_SHADOW);
        ctx.fill(px, py, px + panelW, py + panelH, C_BG);
        // Gradient top bar
        for (int gi = 0; gi < panelW; gi++) {
            float gt = (float) gi / panelW;
            int gc = lerpColor(0xFF7B5EA7, 0xFF2a6db5, gt);
            ctx.fill(px + gi, py, px + gi + 1, py + 2, gc);
        }
        ctx.fill(px, py + 2, px + panelW, py + HEADER_H, 0xF0141422);
        border(ctx, px, py, panelW, panelH);
        ctx.fill(px + 1, py + 2, px + panelW - 1, py + 3, 0x22FFFFFF);

        String headerLabel = brewingMode
                ? t("Select Potion to Auto-Brew", "Выбери зелье для автоварки")
                : t("Potion Guide", "Справочник зелий");
        String header = "§l§d" + headerLabel + " §8(" + filtered.size() + ")";
        ctx.drawTextWithShadow(this.textRenderer, Text.literal(header), px + PAD, py + 7, C_TITLE);
        ctx.fill(px + PAD, py + HEADER_H - 5, px + panelW - PAD, py + HEADER_H - 4, C_BORDER);

        // language toggle button, top-right
        String langLabel = Lang.isRu() ? "RU" : "EN";
        int langW = 28, langH = 14;
        int langX = px + panelW - PAD - langW;
        int langY = py + 4;
        langBtnBox = new int[]{langX, langY, langX + langW, langY + langH};
        boolean langHov = mouseX >= langX && mouseX < langX + langW && mouseY >= langY && mouseY < langY + langH;
        ctx.fill(langX, langY, langX + langW, langY + langH, langHov ? C_BTN_HOV : C_BTN);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal(langLabel), (langX + langW / 2) - this.textRenderer.getWidth(langLabel) / 2, langY + 3, C_WHITE);

        // scroll arrow buttons (touch-friendly - some launchers don't send real mouse-wheel events)
        boolean canScroll = maxScrollRow() > 0;
        int arrowW = 14, arrowH = 14;
        int arrowDownX = langX - 6 - arrowW;
        int arrowUpX = arrowDownX - 4 - arrowW;
        int arrowY = langY;
        scrollUpBox = new int[]{arrowUpX, arrowY, arrowUpX + arrowW, arrowY + arrowH};
        scrollDownBox = new int[]{arrowDownX, arrowY, arrowDownX + arrowW, arrowY + arrowH};
        boolean upEnabled = canScroll && scrollRow > 0;
        boolean downEnabled = canScroll && scrollRow < maxScrollRow();
        boolean upHov = upEnabled && mouseX >= arrowUpX && mouseX < arrowUpX + arrowW && mouseY >= arrowY && mouseY < arrowY + arrowH;
        boolean downHov = downEnabled && mouseX >= arrowDownX && mouseX < arrowDownX + arrowW && mouseY >= arrowY && mouseY < arrowY + arrowH;
        ctx.fill(arrowUpX, arrowY, arrowUpX + arrowW, arrowY + arrowH, upHov ? C_BTN_HOV : C_BTN);
        ctx.fill(arrowDownX, arrowY, arrowDownX + arrowW, arrowY + arrowH, downHov ? C_BTN_HOV : C_BTN);
        String upLabel = "▲", downLabel = "▼";
        int upColor = upEnabled ? C_WHITE : C_HINT;
        int downColor = downEnabled ? C_WHITE : C_HINT;
        ctx.drawTextWithShadow(this.textRenderer, Text.literal(upLabel), (arrowUpX + arrowW / 2) - this.textRenderer.getWidth(upLabel) / 2, arrowY + 3, upColor);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal(downLabel), (arrowDownX + arrowW / 2) - this.textRenderer.getWidth(downLabel) / 2, arrowY + 3, downColor);

        // search box
        int searchX = px + PAD;
        int searchY = py + 18;
        int searchW = arrowUpX - 6 - searchX;
        int searchH = 12;
        searchBox = new int[]{searchX, searchY, searchX + searchW, searchY + searchH};
        ctx.fill(searchX, searchY, searchX + searchW, searchY + searchH, searchFocused ? C_SEARCH_BG_ACTIVE : C_SEARCH_BG);
        border(ctx, searchX, searchY, searchW, searchH);
        String shown = searchQuery.isEmpty()
                ? "§7" + t("search...", "поиск...")
                : "§f" + searchQuery + (searchFocused ? "§7_" : "");
        ctx.drawTextWithShadow(this.textRenderer, Text.literal(shown), searchX + 3, searchY + 2, C_WHITE);

        // (row indicator omitted to avoid crowding the header row - arrows and lang button already communicate state)

        int gridY = py + HEADER_H;
        int gridBottom = py + panelH - 4;
        ctx.enableScissor(px, gridY, px + panelW, gridBottom);

        if (filtered.isEmpty()) {
            ctx.drawTextWithShadow(this.textRenderer,
                    Text.literal(t("No potions found", "Ничего не найдено")), px + PAD, gridY + 4, C_HINT);
        }

        int firstIndex = scrollRow * COLS;
        int lastIndex = Math.min(filtered.size(), firstIndex + (visibleRows + 1) * COLS);

        for (int i = firstIndex; i < lastIndex; i++) {
            PotionRecipe r = filtered.get(i);
            int col = i % COLS;
            int row = i / COLS - scrollRow;
            int cx = px + PAD + col * CELL;
            int cy = gridY + row * CELL;

            boolean hov = mouseX >= cx && mouseX < cx + CELL - 2 && mouseY >= cy && mouseY < cy + CELL - 2
                    && mouseY >= gridY && mouseY < gridBottom;

            ctx.fill(cx, cy, cx + CELL - 2, cy + CELL - 2, hov ? C_CELL_HOV : C_CELL);

            if (brewingMode && this.client != null && this.client.player != null) {
                boolean available = IngredientChecker.isFullyAvailable(this.client.player.getInventory(), r);
                int tint = available ? 0x5555FF55 : 0x55FF5555;
                ctx.fill(cx, cy, cx + CELL - 2, cy + CELL - 2, tint);
            }

            if (hov) {
                rowBorder(ctx, cx, cy, CELL - 2, CELL - 2, C_ACCENT);
            }
            ctx.drawItem(r.icon, cx + 8, cy + 4);

            if (hov) {
                String tip = r.displayName(Lang.current());
                if (brewingMode && this.client != null && this.client.player != null) {
                    boolean available = IngredientChecker.isFullyAvailable(this.client.player.getInventory(), r);
                    tip += available
                            ? "\n§a" + t("Ready to brew", "Можно варить")
                            : "\n§c" + t("Missing ingredients or fuel", "Не хватает ингредиентов/топлива");
                }
                ctx.drawTooltip(this.textRenderer, Text.literal(tip), mouseX, mouseY);
            }
        }

        ctx.disableScissor();
    }

    // ── detail view ─────────────────────────────────────────────────────

    // Widened from the original 240 so ingredient names (and their EN/RU
    // description text) have room to show in full instead of getting
    // truncated with "..." - the panel now sizes itself to content instead
    // of fighting a cramped fixed width.
    private static final int DETAIL_PANEL_W = 288;
    private static final int DETAIL_ROW_H = 18;
    // Extra row reserved at the bottom of the ingredient list for the
    // Blaze Powder fuel requirement, which isn't one of the recipe's own
    // steps but is still required before the brewing stand will start.
    private static final int FUEL_ROW_H = 20;
    private static final int SUMMARY_ROW_H = 12;

    private static final class DetailLayout {
        int px, py, panelW, panelH, rowStart, fuelRowY, summaryY;
    }

    private DetailLayout computeDetailLayout() {
        DetailLayout l = new DetailLayout();
        int visibleSteps = Math.min(selected.steps.size(), 8);
        l.panelW = DETAIL_PANEL_W;
        l.panelH = Math.min(32 + visibleSteps * DETAIL_ROW_H + FUEL_ROW_H + SUMMARY_ROW_H + 14,
                this.height - MAX_PANEL_H_MARGIN);
        l.px = (this.width - l.panelW) / 2;
        l.py = (this.height - l.panelH) / 2;
        l.rowStart = l.py + 32;
        l.fuelRowY = l.rowStart + visibleSteps * DETAIL_ROW_H + 4;
        l.summaryY = l.fuelRowY + FUEL_ROW_H;
        return l;
    }

    /** Returns {ingredientIndex, iconX, iconY} boxes for the current detail layout. Recomputed fresh every call - never cached across frames. */
    private List<int[]> detailHitboxes(DetailLayout l) {
        List<int[]> boxes = new ArrayList<>();
        int cy = l.rowStart;
        for (int i = 0; i < selected.steps.size(); i++) {
            if (cy + DETAIL_ROW_H > l.py + l.panelH - 6) break;
            int iconX = l.px + 20;
            int iconY = cy;
            // hitbox padded by 2px on each side for easier clicking
            boxes.add(new int[]{i, iconX - 2, iconY - 2, iconX + 18, iconY + 18});
            cy += DETAIL_ROW_H;
        }
        return boxes;
    }

    private void renderDetail(DrawContext ctx, int mouseX, int mouseY) {
        DetailLayout l = computeDetailLayout();
        int px = l.px, py = l.py, panelW = l.panelW, panelH = l.panelH;

        ctx.fill(px + 4, py + 5, px + panelW + 4, py + panelH + 5, C_SHADOW);
        ctx.fill(px, py, px + panelW, py + panelH, C_BG);
        // Gradient top bar
        for (int gi = 0; gi < panelW; gi++) {
            float gt = (float) gi / panelW;
            int gc = lerpColor(0xFF7B5EA7, 0xFF2a6db5, gt);
            ctx.fill(px + gi, py, px + gi + 1, py + 2, gc);
        }
        ctx.fill(px, py + 2, px + panelW, py + 32, 0xF0141422);
        border(ctx, px, py, panelW, panelH);
        ctx.fill(px + 1, py + 2, px + panelW - 1, py + 3, 0x22FFFFFF);

        String title = selected.displayName(Lang.current());
        int maxTitleW = panelW - 40;
        if (this.textRenderer.getWidth(title) > maxTitleW) {
            title = trimToWidth(title, maxTitleW - this.textRenderer.getWidth("...")) + "...";
        }
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("§l" + title), px + 8, py + 6, C_TITLE);

        // language toggle button, top-right of detail panel too
        String langLabel = Lang.isRu() ? "RU" : "EN";
        int langW = 24, langH = 12;
        int langX = px + panelW - 6 - langW;
        int langY = py + 5;
        langBtnBox = new int[]{langX, langY, langX + langW, langY + langH};
        boolean langHov = mouseX >= langX && mouseX < langX + langW && mouseY >= langY && mouseY < langY + langH;
        ctx.fill(langX, langY, langX + langW, langY + langH, langHov ? C_BTN_HOV : C_BTN);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal(langLabel), (langX + langW / 2) - this.textRenderer.getWidth(langLabel) / 2, langY + 2, C_WHITE);

        ctx.drawTextWithShadow(this.textRenderer,
                Text.literal("§7X: " + t("back", "назад") + "   §7" + t("Click ingredient: info", "Клик по ингредиенту: инфо")),
                px + 8, py + 16, C_HINT);

        Set<Item> present = Set.of();
        if (this.client != null && this.client.player != null) {
            present = IngredientChecker.presentIngredients(this.client.player.getInventory(), selected);
        }

        List<int[]> hitboxes = detailHitboxes(l);

        for (int[] box : hitboxes) {
            int i = box[0];
            BrewingStep s = selected.steps.get(i);
            boolean has = present.contains(s.ingredient);

            int iconX = box[1] + 2;
            int iconY = box[2] + 2;

            ctx.drawTextWithShadow(this.textRenderer, Text.literal((i + 1) + "."), px + 8, iconY + 4, C_GOLD);
            ctx.drawItem(s.asStack(), iconX, iconY);

            boolean iconHov = mouseX >= box[1] && mouseX < box[3] && mouseY >= box[2] && mouseY < box[4];
            if (iconHov) {
                ctx.fill(iconX - 1, iconY - 1, iconX + 17, iconY + 17, 0x33FFFFFF);
                rowBorder(ctx, box[1], box[2], box[3] - box[1], box[4] - box[2], C_ACCENT);
            }

            String desc = Lang.isRu() ? ItemNames.get(s.ingredient) : s.description;
            int maxW = panelW - 74;
            if (this.textRenderer.getWidth(desc) > maxW) {
                String ell = "...";
                desc = trimToWidth(desc, maxW - this.textRenderer.getWidth(ell)) + ell;
            }
            ctx.drawTextWithShadow(this.textRenderer, Text.literal(desc), px + 42, iconY + 4, has ? C_HAVE : C_MISS);

            String mark = has ? "§a✔" : "§c✘";
            String markPlain = has ? "✔" : "✘";
            int markX = px + panelW - 8 - this.textRenderer.getWidth(markPlain);
            ctx.drawTextWithShadow(this.textRenderer, Text.literal(mark), markX, iconY + 4, has ? C_HAVE : C_MISS);

            if (iconHov) {
                ctx.drawTooltip(this.textRenderer, Text.literal(ItemNames.get(s.ingredient)), mouseX, mouseY);
            }
        }

        // ── fuel row ────────────────────────────────────────────────────
        // Blaze Powder isn't part of the recipe's own step list, but the
        // brewing stand won't start without it - shown here as its own
        // clearly-separated row so it's obvious at a glance.
        boolean hasFuel = this.client != null && this.client.player != null
                && IngredientChecker.hasBlazePowder(this.client.player.getInventory());

        ctx.fill(px + 6, l.fuelRowY - 3, px + panelW - 6, l.fuelRowY - 2, C_BORDER);

        int fuelIconX = px + 20;
        int fuelIconY = l.fuelRowY + 2;
        ItemStack fuelStack = new ItemStack(Items.BLAZE_POWDER);
        ctx.drawItem(fuelStack, fuelIconX, fuelIconY);

        boolean fuelHov = mouseX >= fuelIconX - 2 && mouseX < fuelIconX + 18
                && mouseY >= fuelIconY - 2 && mouseY < fuelIconY + 18;
        if (fuelHov) {
            ctx.fill(fuelIconX - 1, fuelIconY - 1, fuelIconX + 17, fuelIconY + 17, 0x33FFFFFF);
        }

        String fuelLabel = t("Fuel: ", "Топливо: ") + ItemNames.get(Items.BLAZE_POWDER);
        int fuelMaxW = panelW - 74;
        if (this.textRenderer.getWidth(fuelLabel) > fuelMaxW) {
            fuelLabel = trimToWidth(fuelLabel, fuelMaxW - this.textRenderer.getWidth("...")) + "...";
        }
        ctx.drawTextWithShadow(this.textRenderer, Text.literal(fuelLabel), px + 42, fuelIconY + 4, hasFuel ? C_HAVE : C_MISS);

        String fuelMark = hasFuel ? "§a✔" : "§c✘";
        String fuelMarkPlain = hasFuel ? "✔" : "✘";
        int fuelMarkX = px + panelW - 8 - this.textRenderer.getWidth(fuelMarkPlain);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal(fuelMark), fuelMarkX, fuelIconY + 4, hasFuel ? C_HAVE : C_MISS);

        if (fuelHov) {
            ctx.drawTooltip(this.textRenderer, Text.literal(ItemNames.get(Items.BLAZE_POWDER)), mouseX, mouseY);
        }

        // ── overall status summary ─────────────────────────────────────
        boolean allReady = this.client != null && this.client.player != null
                && IngredientChecker.isFullyAvailable(this.client.player.getInventory(), selected);
        String summary = allReady
                ? "§a" + t("Ready to brew", "Можно варить")
                : "§c" + t("Missing ingredients or fuel", "Не хватает ингредиентов/топлива");
        int summaryW = this.textRenderer.getWidth(summary.replace("§a", "").replace("§c", ""));
        ctx.drawTextWithShadow(this.textRenderer, Text.literal(summary), px + panelW / 2 - summaryW / 2, l.summaryY, C_WHITE);
    }

    private String trimToWidth(String text, int maxWidth) {
        if (this.textRenderer.getWidth(text) <= maxWidth) return text;
        while (!text.isEmpty() && this.textRenderer.getWidth(text) > maxWidth) {
            text = text.substring(0, text.length() - 1);
        }
        return text;
    }

    // ── input ───────────────────────────────────────────────────────────

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();

        // language toggle button is shared between grid/detail
        if (mouseX >= langBtnBox[0] && mouseX < langBtnBox[2] && mouseY >= langBtnBox[1] && mouseY < langBtnBox[3]) {
            Lang.toggle();
            return true;
        }

        if (selected == null) {
            // scroll arrow buttons
            if (mouseX >= scrollUpBox[0] && mouseX < scrollUpBox[2] && mouseY >= scrollUpBox[1] && mouseY < scrollUpBox[3]) {
                if (scrollRow > 0) scrollRow--;
                return true;
            }
            if (mouseX >= scrollDownBox[0] && mouseX < scrollDownBox[2] && mouseY >= scrollDownBox[1] && mouseY < scrollDownBox[3]) {
                if (scrollRow < maxScrollRow()) scrollRow++;
                return true;
            }

            // search box focus
            if (mouseX >= searchBox[0] && mouseX < searchBox[2] && mouseY >= searchBox[1] && mouseY < searchBox[3]) {
                searchFocused = true;
                return true;
            }
            searchFocused = false;

            int visibleRows = maxVisibleRows();
            int panelW = panelWidth();
            int panelH = panelHeight(visibleRows);
            int px = (this.width - panelW) / 2;
            int py = (this.height - panelH) / 2;
            int gridY = py + HEADER_H;
            int gridBottom = py + panelH - 4;

            int firstIndex = scrollRow * COLS;
            int lastIndex = Math.min(filtered.size(), firstIndex + (visibleRows + 1) * COLS);

            for (int i = firstIndex; i < lastIndex; i++) {
                int col = i % COLS;
                int row = i / COLS - scrollRow;
                int cx = px + PAD + col * CELL;
                int cy = gridY + row * CELL;

                if (mouseX >= cx && mouseX < cx + CELL - 2 && mouseY >= cy && mouseY < cy + CELL - 2
                        && mouseY >= gridY && mouseY < gridBottom) {
                    PotionRecipe clicked = filtered.get(i);
                    ObsidianBrewingGuideState.setSelected(clicked); // so the Brewing Stand's "Auto Brew" button knows what to make

                    if (brewingMode) {
                        // Fills the ACTUAL open Brewing Stand slots directly (not the
                        // hotbar) with the recipe's next step - vanilla starts brewing
                        // itself the moment valid bottles + ingredient + fuel are all
                        // in place.
                        BrewingAutoFiller.Result result = BrewingAutoFiller.tryFillBrewingStand(this.client, clicked);
                        if (result == BrewingAutoFiller.Result.FILLED) {
                            // Keep auto-loading the next step, and the one after that,
                            // until the potion's done, ingredients run out, or the
                            // inventory fills up - see ObsidianAutoBrewCycle.
                            ObsidianAutoBrewCycle.start(clicked);
                            this.close();
                        } else if (result == BrewingAutoFiller.Result.ALREADY_COMPLETE) {
                            this.close();
                        } else if (this.client != null && this.client.player != null) {
                            // Tell the player exactly what's missing instead of
                            // just sitting there looking unclicked - this is what's
                            // needed for the NEXT step only (e.g. Nether Wart to
                            // start Awkward), not the whole recipe at once.
                            Item missing = BrewingAutoFiller.missingItem(this.client, clicked);
                            if (missing != null) {
                                this.client.player.sendMessage(
                                        Text.literal(t("Missing: ", "Не хватает: ") + ItemNames.get(missing)),
                                        true
                                );
                            }
                        }
                        // else: stay here - the red tint on this cell already shows
                        // something's missing, no separate detail view in this mode.
                    } else {
                        // Stage whatever's needed for the next step into the hotbar
                        // if it's all on hand, but always open the ingredient detail
                        // view too - that's the actual step-by-step guide, and it
                        // should show up whether or not anything got auto-filled.
                        BrewingAutoFiller.tryFill(this.client, clicked);
                        selected = clicked;
                    }
                    return true;
                }
            }
        } else {
            DetailLayout l = computeDetailLayout();
            for (int[] box : detailHitboxes(l)) {
                if (mouseX >= box[1] && mouseX < box[3] && mouseY >= box[2] && mouseY < box[4]) {
                    BrewingStep s = selected.steps.get(box[0]);
                    if (this.client != null) {
                        this.client.setScreen(new IngredientInfoScreen(this, s.ingredient));
                    }
                    return true;
                }
            }

            // fuel row is clickable too, same as any ingredient icon
            int fuelIconX = l.px + 20;
            int fuelIconY = l.fuelRowY + 2;
            if (mouseX >= fuelIconX - 2 && mouseX < fuelIconX + 18
                    && mouseY >= fuelIconY - 2 && mouseY < fuelIconY + 18) {
                if (this.client != null) {
                    this.client.setScreen(new IngredientInfoScreen(this, Items.BLAZE_POWDER));
                }
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (selected == null) {
            int max = maxScrollRow();
            if (max > 0) {
                scrollRow -= (int) Math.signum(verticalAmount);
                if (scrollRow < 0) scrollRow = 0;
                if (scrollRow > max) scrollRow = max;
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.key();

        if (selected == null && searchFocused) {
            if (key == GLFW.GLFW_KEY_BACKSPACE) {
                if (!searchQuery.isEmpty()) {
                    searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
                    applySearch();
                }
                return true;
            }
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                searchFocused = false;
                return true;
            }
            // Letters, digits, space: GLFW key codes for A-Z/0-9/SPACE match their ASCII values.
            if ((key >= GLFW.GLFW_KEY_A && key <= GLFW.GLFW_KEY_Z)
                    || (key >= GLFW.GLFW_KEY_0 && key <= GLFW.GLFW_KEY_9)
                    || key == GLFW.GLFW_KEY_SPACE
                    || key == GLFW.GLFW_KEY_MINUS) {
                if (searchQuery.length() < 32) {
                    char c = (char) key;
                    if (key == GLFW.GLFW_KEY_SPACE) c = ' ';
                    if (key == GLFW.GLFW_KEY_MINUS) c = '-';
                    searchQuery += Character.toLowerCase(c);
                    applySearch();
                }
                return true;
            }
        }

        if (key == GLFW.GLFW_KEY_X) {
            if (selected != null) {
                selected = null;
            } else if (searchFocused) {
                searchFocused = false;
            } else {
                this.close();
            }
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }


    // ── Meteor-style color lerp ───────────────────────────────────────────
    private static int lerpColor(int a, int b, float t) {
        int ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int br = (b >> 16) & 0xFF, bg2 = (b >> 8) & 0xFF, bb = b & 0xFF;
        return 0xFF000000
                | ((int)(ar + (br - ar) * t) << 16)
                | ((int)(ag + (bg2 - ag) * t) << 8)
                |  (int)(ab + (bb - ab) * t);
    }

    private static final int C_BORDER_HI = 0x33FFFFFF; // faint translucent white

    private void border(DrawContext ctx, int x, int y, int w, int h) {
        // outer frame
        ctx.fill(x, y, x + w, y + 1, C_BORDER);
        ctx.fill(x, y + h - 1, x + w, y + h, C_BORDER);
        ctx.fill(x, y, x + 1, y + h, C_BORDER);
        ctx.fill(x + w - 1, y, x + w, y + h, C_BORDER);
        // faint inner highlight along the top edge for a bit of depth/polish
        ctx.fill(x + 2, y + 1, x + w - 2, y + 2, C_BORDER_HI);
    }

    private void rowBorder(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y, x + 1, y + h, color);
        ctx.fill(x + w - 1, y, x + w, y + h, color);
    }
}
