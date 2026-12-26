package antan.veilglass.mixin;

import antan.veilglass.client.ClientState;
import antan.veilglass.config.Configs;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(LightTexture.class)
public abstract class LightTextureMixin {
    @ModifyArg(method = "updateLightTexture", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/NativeImage;setPixelRGBA(III)V"), index = 2)
    private int veilglass$catsEye(int color) {
        if (!ClientState.catsEye()) {
            return color;
        }
        double strength = Configs.client().catsEyeBrightness;
        int result = color & 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int channel = color >> shift & 0xFF;
            result |= (int) (channel + (255 - channel) * strength) << shift;
        }
        return result;
    }
}
