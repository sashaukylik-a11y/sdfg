package net.obsidian.obsidian.mixin;

import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public abstract class CloudRenderMixin {

    @Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true)
    private void obsidian$removeClouds(CallbackInfo ci) {
        ci.cancel();
    }
}
