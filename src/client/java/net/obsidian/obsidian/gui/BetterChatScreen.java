package net.obsidian.obsidian.gui;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/**
 * Заглушка — меню M убрано.
 */
public class BetterChatScreen extends Screen {
    public BetterChatScreen() { super(Text.literal("")); }
    @Override public boolean shouldPause() { return false; }
}
