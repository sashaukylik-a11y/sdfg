package net.obsidian.obsidian;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

/**
 * Авто-атака.
 * Если onlyCrit включён — атакует только когда игрок ПАДАЕТ (y velocity < 0),
 * то есть именно в момент криткального удара (после прыжка на спуске).
 */
public final class BetterChatAutoAttack {

    private static final int COOLDOWN_TICKS = 3;
    private static int cooldown = 0;

    private BetterChatAutoAttack() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(BetterChatAutoAttack::onTick);
    }

    private static void onTick(MinecraftClient client) {
        if (BetterChatState.isAnyBetterChatActive()) {
            BetterChatState.advanceRgbTick();
        }

        if (BetterChatState.isPanicActive()) return;
        if (!BetterChatState.isAutoAttackEnabled()) return;

        ClientPlayerEntity player = client.player;
        if (player == null || client.currentScreen != null || client.interactionManager == null) return;

        if (cooldown > 0) { cooldown--; return; }

        float attackCooldown = player.getAttackCooldownProgress(0.5f);
        if (attackCooldown < 0.9f) return;

        // ── Only Crit: атакуем ТОЛЬКО когда падаем (y < 0 и не на земле) ──
        if (AutoAttackState.isOnlyCrit()) {
            boolean falling = !player.isOnGround()
                    && player.getVelocity().y < 0
                    && player.fallDistance > 0.1f;
            if (!falling) return;
        }

        HitResult hit = client.crosshairTarget;
        if (hit == null || hit.getType() != HitResult.Type.ENTITY) return;

        EntityHitResult entityHit = (EntityHitResult) hit;
        Entity target = entityHit.getEntity();
        if (!(target instanceof LivingEntity)) return;
        if (target == player) return;

        Hand hand;
        try { hand = player.getActiveHand(); }
        catch (NullPointerException e) { hand = Hand.MAIN_HAND; }

        client.interactionManager.attackEntity(player, target);
        player.swingHand(hand);
        cooldown = COOLDOWN_TICKS;
    }
}
