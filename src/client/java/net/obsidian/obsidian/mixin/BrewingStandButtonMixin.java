package net.obsidian.obsidian.mixin;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.BrewingStandScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.obsidian.obsidian.ObsidianState;
import net.obsidian.obsidian.gui.PotionGuideScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds a small "Auto Brew" button directly to the vanilla Brewing Stand
 * screen. Clicking it opens a picker screen (Potion Guide in "brewing
 * mode") where every potion is tinted green/red depending on whether it's
 * brewable right now; picking one there fills this Brewing Stand's own
 * slots directly and vanilla starts brewing automatically.
 *
 * Targets HandledScreen (the shared base of every inventory-like vanilla
 * screen) rather than BrewingStandScreen directly, since HandledScreen is
 * guaranteed to declare its own init() - BrewingStandScreen may not
 * override it at all, which would make it an invalid Mixin target. The
 * instanceof check below scopes the actual effect to the brewing stand
 * only; every other handled screen (inventory, chests, etc.) is untouched.
 *
 * The button is also gated on {@link ObsidianState#isDeleted()}: pressing
 * X is meant as an emergency "turn off everything risky" switch for the
 * session, so once that's been pressed this button stops being added at
 * all (existing open screens aren't retroactively touched - only screens
 * opened after X was pressed skip the button).
 */
@Mixin(HandledScreen.class)
public abstract class BrewingStandButtonMixin extends Screen {

    @Shadow protected int x;
    @Shadow protected int y;

    protected BrewingStandButtonMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void obsidian$addAutoBrewButton(CallbackInfo ci) {
        if (!(((Object) this) instanceof BrewingStandScreen)) {
            return;
        }
        if (ObsidianState.isDeleted()) {
            return;
        }

        ButtonWidget button = ButtonWidget.builder(Text.literal("Auto Brew"), btn -> {
            if (this.client != null) {
                // Pass this Brewing Stand screen as the parent so the guide
                // returns to it on close/fill instead of nulling the screen
                // outright, which would leave its ScreenHandler open on the
                // server with nothing showing on screen and desync every
                // slot click after that point.
                this.client.setScreen(new PotionGuideScreen(true, this));
            }
        }).dimensions(this.x + 118, this.y + 24, 54, 16).build();

        this.addDrawableChild(button);
    }
}
