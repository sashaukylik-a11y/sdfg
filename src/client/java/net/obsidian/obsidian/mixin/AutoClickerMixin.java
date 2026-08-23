package net.obsidian.obsidian.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.obsidian.obsidian.AutoClickerState;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Авто-кликер.
 * STANDART: бинд вкл/выкл, симулирует ЛКМ или ПКМ.
 * HOLD: зажал кнопку → кликает. LMB/RMB/BOTH.
 * X (паника) НЕ влияет на кликер.
 */
@Mixin(Mouse.class)
public abstract class AutoClickerMixin {

    // Для STANDART бинда
    private boolean obsidian$prevBind = false;

    @Inject(method = "tick", at = @At("HEAD"))
    private void obsidian$autoClick(CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.interactionManager == null) return;
        if (mc.currentScreen != null) { obsidian$prevBind = false; return; }

        long handle = mc.getWindow() != null ? mc.getWindow().getHandle() : 0;
        if (handle == 0) return;

        boolean lmbDown = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_LEFT)  == GLFW.GLFW_PRESS;
        boolean rmbDown = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;

        // ── STANDART бинд — тогл ──────────────────────────────────────
        if (AutoClickerState.getMainMode() == AutoClickerState.MainMode.STANDART) {
            int bindKey = AutoClickerState.getStdBindKey();
            boolean bindNow = GLFW.glfwGetKey(handle, bindKey) == GLFW.GLFW_PRESS;
            if (bindNow && !obsidian$prevBind) {
                AutoClickerState.toggleStd();
            }
            obsidian$prevBind = bindNow;
        } else {
            obsidian$prevBind = false;
        }

        long now = System.currentTimeMillis();
        long interval = AutoClickerState.getIntervalMs();

        // ── ЛКМ клик ──────────────────────────────────────────────────
        if (AutoClickerState.shouldClickLmb(lmbDown, rmbDown)) {
            if (now - AutoClickerState.getLastLmbMs() >= interval) {
                AutoClickerState.setLastLmbMs(now);
                doClick(mc, true);
            }
        }

        // ── ПКМ клик ──────────────────────────────────────────────────
        if (AutoClickerState.shouldClickRmb(lmbDown, rmbDown)) {
            if (now - AutoClickerState.getLastRmbMs() >= interval) {
                AutoClickerState.setLastRmbMs(now);
                doClick(mc, false);
            }
        }
    }

    private void doClick(MinecraftClient mc, boolean left) {
        ClientPlayerEntity player = mc.player;
        if (player == null) return;

        HitResult hit = mc.crosshairTarget;
        if (hit == null) return;

        if (left) {
            // ЛКМ
            if (hit.getType() == HitResult.Type.ENTITY) {
                mc.interactionManager.attackEntity(player, ((EntityHitResult) hit).getEntity());
                player.swingHand(Hand.MAIN_HAND);
            } else if (hit.getType() == HitResult.Type.BLOCK) {
                mc.interactionManager.updateBlockBreakingProgress(
                    ((BlockHitResult) hit).getBlockPos(),
                    ((BlockHitResult) hit).getSide()
                );
            }
        } else {
            // ПКМ
            if (hit.getType() == HitResult.Type.BLOCK) {
                mc.interactionManager.interactBlock(
                    player,
                    Hand.MAIN_HAND,
                    (BlockHitResult) hit
                );
            } else if (hit.getType() == HitResult.Type.ENTITY) {
                mc.interactionManager.interactEntity(
                    player,
                    ((EntityHitResult) hit).getEntity(),
                    Hand.MAIN_HAND
                );
            } else {
                mc.interactionManager.interactItem(player, Hand.MAIN_HAND);
            }
        }
    }
}
