package net.obsidian.obsidian;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;

import java.util.List;

/**
 * Appends an exact "Durability: used/max" line to every damageable item's
 * tooltip. Can be toggled on/off via the Obsidian Mod Menu (B key).
 */
public final class ObsidianDurabilityTooltip {

	private ObsidianDurabilityTooltip() {
	}

	public static void register() {
		ItemTooltipCallback.EVENT.register(ObsidianDurabilityTooltip::onTooltip);
	}

	private static void onTooltip(ItemStack stack, Item.TooltipContext context, TooltipType type, List<Text> lines) {
		if (!ObsidianState.isDurabilityEnabled()) {
			return;
		}

		if (!stack.isDamageable()) {
			return;
		}

		int maxDamage = stack.getMaxDamage();
		int damage = stack.getDamage();
		int remaining = maxDamage - damage;

		lines.add(Text.literal("Durability: " + remaining + " / " + maxDamage));
	}
}
