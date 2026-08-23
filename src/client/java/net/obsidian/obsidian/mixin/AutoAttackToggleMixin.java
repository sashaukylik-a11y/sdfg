package net.obsidian.obsidian.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.obsidian.obsidian.AutoAttackState;
import net.obsidian.obsidian.BetterChatState;
import net.obsidian.obsidian.ObsidianHudText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Тоглит авто-атаку по кастомному бинду (по умолчанию ЛКМ).
 * При X панике — не показывает HUD текст.
 * silentHud — полностью скрывает tung/tralaleo.
 */
@Mixin(Mouse.class)
public abstract class AutoAttackToggleMixin {

    private boolean obsidian$prevBind      = false;
    private int     obsidian$screenCooldown = 0;
    // Сколько последовательных тиков комбо должно быть ОТПУЩЕНО, прежде чем
    // мы снова считаем его "новым нажатием". Комбо из нескольких клавиш
    // (ALT+C) физически почти никогда не отпускается/нажимается в один и тот
    // же тик — при обычном удержании один из опросов GLFW может на 1 тик
    // не увидеть одну из клавиш, из-за чего isBindPressed() мигает
    // true→false→true и мод считает это "новым" нажатием (тоглит дважды).
    // Требуем несколько подряд "отпущенных" тиков, прежде чем разрешаем
    // следующий тогл — это гасит дребезг, но не мешает обычному повторному
    // нажатию (человек физически не отпускает и снова жмёт комбо за 1-2 тика).
    private static final int RELEASE_DEBOUNCE_TICKS = 4;
    private int obsidian$releasedTicks = RELEASE_DEBOUNCE_TICKS;

    @Inject(method = "tick", at = @At("HEAD"))
    private void obsidian$trackBind(CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.getWindow() == null) {
            obsidian$prevBind = false;
            obsidian$releasedTicks = RELEASE_DEBOUNCE_TICKS;
            return;
        }

        if (mc.currentScreen != null) {
            obsidian$prevBind        = false;
            obsidian$screenCooldown = 3;
            obsidian$releasedTicks  = RELEASE_DEBOUNCE_TICKS;
            return;
        }

        if (obsidian$screenCooldown > 0) {
            obsidian$screenCooldown--;
            obsidian$prevBind = false;
            obsidian$releasedTicks = RELEASE_DEBOUNCE_TICKS;
            return;
        }

        long handle = mc.getWindow().getHandle();
        boolean bindNow = AutoAttackState.isBindPressed(handle);

        if (bindNow) {
            // Считаем это "новым" нажатием только если перед этим комбо
            // было стабильно отпущено достаточное число тиков подряд.
            if (!obsidian$prevBind && obsidian$releasedTicks >= RELEASE_DEBOUNCE_TICKS) {
                // Паника активна — не тоглим
                if (BetterChatState.isPanicActive()) {
                    obsidian$prevBind = true;
                    obsidian$releasedTicks = 0;
                    return;
                }

                BetterChatState.toggleAutoAttack();

                boolean on = BetterChatState.isAutoAttackEnabled();

                // Не показываем текст если паника или silentHud
                if (!BetterChatState.isPanicActive() && !AutoAttackState.isSilentHud()) {
                    if (on) {
                        ObsidianHudText.show("§6tung tung sahur!!!");
                    } else {
                        ObsidianHudText.show("§9tralaleo tralala");
                    }
                }
            }
            obsidian$releasedTicks = 0;
        } else {
            if (obsidian$releasedTicks < RELEASE_DEBOUNCE_TICKS) obsidian$releasedTicks++;
        }

        obsidian$prevBind = bindNow;
    }
}
