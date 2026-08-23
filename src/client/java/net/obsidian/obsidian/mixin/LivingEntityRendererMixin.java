package net.obsidian.obsidian.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.LivingEntity;
import net.obsidian.obsidian.BetterChatState;
import net.obsidian.obsidian.ObsidianState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    @Inject(method = "updateRenderState", at = @At("TAIL"))
    private void obsidian$updateState(
            LivingEntity entity,
            LivingEntityRenderState state,
            float tickDelta,
            CallbackInfo ci
    ) {
        if (entity == null || state == null || entity.isRemoved()) return;

        // --- See Invis ---
        if ((ObsidianState.isSeeInvisEnabled() || BetterChatState.isBetterChatSeeInvis())
                && entity.isInvisible()) {
            state.invisible = false;
        }

        // Ник-рендеринг удалён (RGB ник и кастомный ник убраны из мода)
    }
}
