package net.obsidian.obsidian;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

/**
 * Almost Auto Exp — makes throwing XP bottles easier.
 *
 * When enabled: the mod watches the player's currently selected hotbar slot.
 * If that slot contains an Experience Bottle (glass bottle with XP, item ID:
 * experience_bottle) and it reaches 0 (the slot becomes empty), the mod
 * automatically searches the player's inventory for another stack of
 * Experience Bottles and moves one stack into that same hotbar slot.
 * This way, you never have to manually swap bottles mid-throw session.
 *
 * The check is simple and passive — it only fires when:
 *   1. Almost Auto Exp is toggled ON via the Mod Menu.
 *   2. The selected hotbar slot just became empty (was an exp bottle, now empty).
 *   3. Another exp bottle stack exists somewhere in the inventory.
 */
public final class ObsidianAutoExp {

	private ObsidianAutoExp() {
	}

	// Track what was in the selected slot last tick
	private static boolean wasExpBottle = false;
	private static int lastSelectedSlot = -1;

	public static void register() {
		ClientTickEvents.END_CLIENT_TICK.register(ObsidianAutoExp::onTick);
	}

	private static void onTick(MinecraftClient client) {
		if (!ObsidianState.isAlmostAutoExpEnabled()) {
			wasExpBottle = false;
			lastSelectedSlot = -1;
			return;
		}

		ClientPlayerEntity player = client.player;
		if (player == null || client.currentScreen != null) {
			return;
		}

		int selectedSlot = player.getInventory().getSelectedSlot();
		ItemStack currentStack = player.getInventory().getStack(selectedSlot);

		boolean currentIsExpBottle = currentStack.isOf(Items.EXPERIENCE_BOTTLE);

		// Detect: last tick we had an exp bottle in this slot, now it's empty
		if (wasExpBottle && !currentIsExpBottle && currentStack.isEmpty() && lastSelectedSlot == selectedSlot) {
			// Search inventory for another exp bottle stack (slots 0-35, excluding hotbar would also work but search all)
			int foundSlot = findExpBottleInInventory(player, selectedSlot);
			if (foundSlot != -1) {
				// Move the found stack into the now-empty hotbar slot via container click
				// Hotbar slots in the player's container are slots 36-44 (selectedSlot 0 = container slot 36, etc.)
				// Inventory slots 9-35 = container slots 9-35
				// Inventory slots 0-8 (hotbar) = container slots 36-44
				int containerTargetSlot = 36 + selectedSlot;
				int containerSourceSlot = inventorySlotToContainerSlot(foundSlot);

				// Swap source into target using PICKUP (left click)
				client.interactionManager.clickSlot(
						player.playerScreenHandler.syncId,
						containerSourceSlot,
						0,
						SlotActionType.PICKUP,
						player
				);
				// Now cursor holds the stack; click the target slot to place it
				client.interactionManager.clickSlot(
						player.playerScreenHandler.syncId,
						containerTargetSlot,
						0,
						SlotActionType.PICKUP,
						player
				);
				// If cursor still has something (shouldn't, slot was empty), return it
				// by clicking source slot again — only needed if source had partial stack
				// but exp bottles are stackable so this handles edge cases
				ItemStack cursor = player.playerScreenHandler.getCursorStack();
				if (!cursor.isEmpty()) {
					client.interactionManager.clickSlot(
							player.playerScreenHandler.syncId,
							containerSourceSlot,
							0,
							SlotActionType.PICKUP,
							player
					);
				}
			}
		}

		wasExpBottle = currentIsExpBottle;
		lastSelectedSlot = selectedSlot;
	}

	/**
	 * Finds the first inventory slot (0-35) containing Experience Bottles,
	 * skipping the currently selected hotbar slot to avoid a no-op swap.
	 * Returns -1 if none found.
	 */
	private static int findExpBottleInInventory(ClientPlayerEntity player, int skipHotbarSlot) {
		// Search main inventory (slots 9-35 first — non-hotbar), then hotbar (0-8)
		for (int i = 9; i < 36; i++) {
			ItemStack stack = player.getInventory().getStack(i);
			if (stack.isOf(Items.EXPERIENCE_BOTTLE)) {
				return i;
			}
		}
		// Then check other hotbar slots
		for (int i = 0; i < 9; i++) {
			if (i == skipHotbarSlot) continue;
			ItemStack stack = player.getInventory().getStack(i);
			if (stack.isOf(Items.EXPERIENCE_BOTTLE)) {
				return i;
			}
		}
		return -1;
	}

	/**
	 * Converts a player inventory slot index (0-35) to the container slot index
	 * used by the player's own screen handler.
	 *
	 * PlayerScreenHandler layout:
	 *   Slot  0        = crafting output
	 *   Slots 1-4      = crafting grid
	 *   Slots 5-8      = armor
	 *   Slots 9-35     = main inventory (rows top to bottom)
	 *   Slots 36-44    = hotbar (0-8)
	 *   Slot  45       = offhand
	 *
	 * Inventory index mapping:
	 *   inventory[0..8]   = hotbar  → container slots 36-44
	 *   inventory[9..35]  = main    → container slots 9-35
	 */
	private static int inventorySlotToContainerSlot(int inventorySlot) {
		if (inventorySlot < 9) {
			// Hotbar
			return 36 + inventorySlot;
		} else {
			// Main inventory
			return inventorySlot;
		}
	}
}
