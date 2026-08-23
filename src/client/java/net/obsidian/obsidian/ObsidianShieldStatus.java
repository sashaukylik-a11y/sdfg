package net.obsidian.obsidian;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

/**
 * Small HUD label shown whenever the local player is holding a shield:
 * green while the shield can currently block, red while it's disabled.
 * Can be toggled on/off via the Obsidian Mod Menu (B key).
 *
 * ОПТИМИЗАЦИЯ: Text-объекты создаются один раз (static final),
 * а не при каждом вызове HUD-коллбека (60+ раз в секунду).
 * Позиция X пересчитывается только при изменении размера окна
 * (сохраняется последний результат + последнее окно-ширина).
 */
public final class ObsidianShieldStatus {

	private static final int COLOR_READY    = 0xFF55FF55;
	private static final int COLOR_DISABLED = 0xFFFF5555;

	// Один раз — и навсегда. Нет смысла пересоздавать каждый кадр.
	private static final Text LABEL_READY    = Text.literal("Shield: ready");
	private static final Text LABEL_DISABLED = Text.literal("Shield: disabled");

	// Кэш позиций для двух состояний (готов / выключен)
	private static int cachedWidth = -1;
	private static int cachedXReady    = 0;
	private static int cachedXDisabled = 0;

	private ObsidianShieldStatus() {}

	public static void register() {
		HudRenderCallback.EVENT.register(ObsidianShieldStatus::onHudRender);
	}

	private static void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
		if (!ObsidianState.isShieldStatusEnabled()) return;

		MinecraftClient client = MinecraftClient.getInstance();
		PlayerEntity player = client.player;
		if (player == null || client.options.hudHidden) return;

		ItemStack shield = findShield(player);
		if (shield.isEmpty()) return;

		boolean disabled = player.getItemCooldownManager().isCoolingDown(shield);
		Text label = disabled ? LABEL_DISABLED : LABEL_READY;
		int color  = disabled ? COLOR_DISABLED : COLOR_READY;

		int screenW = context.getScaledWindowWidth();

		// Пересчитываем X только если изменилась ширина окна
		if (screenW != cachedWidth) {
			cachedWidth    = screenW;
			cachedXReady    = (screenW - client.textRenderer.getWidth(LABEL_READY))    / 2;
			cachedXDisabled = (screenW - client.textRenderer.getWidth(LABEL_DISABLED)) / 2;
		}

		int x = disabled ? cachedXDisabled : cachedXReady;
		int y = context.getScaledWindowHeight() / 2 + 24;
		context.drawTextWithShadow(client.textRenderer, label, x, y, color);
	}

	private static ItemStack findShield(PlayerEntity player) {
		ItemStack mainHand = player.getMainHandStack();
		if (mainHand.isOf(Items.SHIELD)) return mainHand;
		ItemStack offHand = player.getOffHandStack();
		if (offHand.isOf(Items.SHIELD)) return offHand;
		return ItemStack.EMPTY;
	}
}
