package antan.veilglass.mixin;

import antan.veilglass.client.ClientState;
import antan.veilglass.config.Configs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
    @Inject(method = "getFieldOfViewModifier", at = @At("RETURN"), cancellable = true)
    private void veilglass$focalLength(CallbackInfoReturnable<Float> cir) {
        AbstractClientPlayer self = (AbstractClientPlayer) (Object) this;
        Minecraft client = Minecraft.getInstance();
        int level = ClientState.focalLevel();
        if (self == client.player && level > 0 && level <= 4 && self.isScoping() && client.options.getCameraType().isFirstPerson()) {
            cir.setReturnValue((float) Configs.client().focalFov[level - 1]);
        }
    }
}
