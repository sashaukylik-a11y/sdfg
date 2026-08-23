package net.obsidian.obsidian.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.obsidian.obsidian.ObsidianHudText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    @Shadow public abstract Camera getCamera();

    @Inject(method = "renderWorld", at = @At("HEAD"), cancellable = true)
    private void obsidian$guardRenderWorld(RenderTickCounter tickCounter, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.world == null) {
            ci.cancel();
            return;
        }
        Camera camera = this.getCamera();
        if (camera == null || camera.getFocusedEntity() == null) {
            ci.cancel();
        }
    }

    // HUD text (ObsidianHudText) рендерится через InGameHudMixin — см. InGameHudMixin.java
}
