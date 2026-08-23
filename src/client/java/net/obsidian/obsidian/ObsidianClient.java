package net.obsidian.obsidian;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.Window;
import net.minecraft.util.Identifier;
import net.obsidian.obsidian.AutoAttackState;
import net.obsidian.obsidian.brewing.ObsidianAutoBrewCycle;
import net.obsidian.obsidian.gui.AutoAttackScreen;
import net.obsidian.obsidian.gui.ObsidianModMenuScreen;
import net.obsidian.obsidian.ObsidianHudText;
import net.obsidian.obsidian.gui.PotionGuideScreen;
import org.lwjgl.glfw.GLFW;

public class ObsidianClient implements ClientModInitializer {

    private boolean seeInvisWasDown = false;
    private boolean xWasDown        = false;
    private boolean lWasDown         = false;
    private long    tickCounter      = 0;

    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of("obsidian", "main"));

    public static KeyBinding openMenuKey;
    public static KeyBinding potionGuideKey;

    @Override
    public void onInitializeClient() {
        ObsidianDurabilityTooltip.register();
        ObsidianShieldStatus.register();
        ObsidianAutoExp.register();
        BetterChatAutoAttack.register();
        BetterChatMessageHandler.register();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.obsidian.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                CATEGORY
        ));
        potionGuideKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.obsidian.potion_guide",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_N,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(MinecraftClient client) {
        tickCounter++;
        ObsidianAutoBrewCycle.tick(client);

        if (client.getWindow() == null) return;
        Window window = client.getWindow();

        boolean vDown      = InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_V);
        boolean xDown      = InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_X);
        boolean blockInput = client.currentScreen != null;

        while (openMenuKey.wasPressed()) {
            if (client.currentScreen instanceof ObsidianModMenuScreen) client.setScreen(null);
            else if (client.currentScreen == null) client.setScreen(new ObsidianModMenuScreen());
        }

        while (potionGuideKey.wasPressed()) {
            if (client.currentScreen instanceof PotionGuideScreen g) {
                if (!g.isSearchFocused()) client.setScreen(null);
            } else if (client.currentScreen == null) client.setScreen(new PotionGuideScreen());
        }

        if (!ObsidianState.isDeleted()) {
            if (vDown && !seeInvisWasDown && !blockInput) {
                ObsidianState.setSeeInvisEnabled(!ObsidianState.isSeeInvisEnabled());
            }
        }
        seeInvisWasDown = vDown;

        // X — паника: выключает авто-атаку, see-invis, авто-варку
        if (!blockInput) {
            if (xDown && !xWasDown) {
                BetterChatState.setAutoAttackEnabled(false);
                ObsidianState.setSeeInvisEnabled(false);
                ObsidianAutoBrewCycle.stop();
                BetterChatState.activatePanic();
                // Скрыть HUD тексты при панике
                ObsidianHudText.hide();
            }

            if (xDown) {
                if (BetterChatState.isPanicActive()) {
                    boolean released = BetterChatState.tickXHold(tickCounter);
                    if (released) {
                        ObsidianHudText.show("§9tralaleo tralala");
                    }
                }
            } else {
                BetterChatState.resetXHold();
            }
        }
        xWasDown = xDown;

        // L (или кастомное комбо, напр. ALT+I) — открывает меню Auto Attack
        // Не открывается при панике и если уже открыт какой-то экран
        boolean lDown = AutoAttackState.isMenuKeyPressed(window.getHandle());
        if (lDown && !lWasDown && !BetterChatState.isPanicActive()) {
            if (client.currentScreen instanceof AutoAttackScreen) {
                client.setScreen(null);
            } else if (client.currentScreen == null) {
                client.setScreen(new AutoAttackScreen());
            }
        }
        lWasDown = lDown;
    }
}
