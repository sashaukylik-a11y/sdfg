package net.obsidian.obsidian;

import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;

/**
 * Intercepts outgoing chat messages via Fabric API event.
 * When BetterChat Addon 2 is active and a colour prefix is set,
 * prepends it to every message sent by the player.
 *
 * & codes are converted to § so servers with formatting support show them correctly.
 */
public final class BetterChatMessageHandler {

    private BetterChatMessageHandler() {}

    public static void register() {
        ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
            // returning true = allow, we modify below via MODIFY event
            return true;
        });

        ClientSendMessageEvents.MODIFY_CHAT.register(message -> {
            if (!BetterChatState.isBetterChatPlus2Enabled()) return message;
            String prefix = BetterChatState.getChatColourPrefix();
            if (prefix.isEmpty()) return message;
            // Convert & codes to §
            String converted = prefix.replace('&', '§');
            return converted + message;
        });
    }
}
