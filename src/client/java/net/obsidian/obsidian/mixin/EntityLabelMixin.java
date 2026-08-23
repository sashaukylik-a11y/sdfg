package net.obsidian.obsidian.mixin;

import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.obsidian.obsidian.BetterChatState;
import net.obsidian.obsidian.ObsidianState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public abstract class EntityLabelMixin {

    @Inject(method = "hasLabel", at = @At("HEAD"), cancellable = true)
    private void obsidian$hasLabel(Entity entity, double squaredDistance, CallbackInfoReturnable<Boolean> cir) {
        if (entity == null || entity.isRemoved()) return;
        boolean seeInvis = ObsidianState.isSeeInvisEnabled()
                        || BetterChatState.isBetterChatSeeInvis();
        if (!seeInvis) return;
        if (entity.isInvisible()) cir.setReturnValue(true);
    }
}
