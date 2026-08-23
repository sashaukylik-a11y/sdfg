package net.obsidian.obsidian.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ник-фича удалена (заменена на Nausea / CPS Counter / No Particles).
 * Mixin сохранён как заглушка — не трогает displayName.
 */
@Mixin(AbstractClientPlayerEntity.class)
public abstract class LocalNickMixin {

    @Inject(method = "getDisplayName", at = @At("HEAD"), cancellable = true)
    private void obsidian$localNick(CallbackInfoReturnable<Text> cir) {
        // No-op: кастомный ник удалён из мода
    }
}
