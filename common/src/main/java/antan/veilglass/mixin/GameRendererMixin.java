package antan.veilglass.mixin;

import antan.veilglass.client.ClientState;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @ModifyConstant(method = "tickFov", constant = @Constant(floatValue = 0.1F))
    private float veilglass$minimumFov(float original) {
        return ClientState.focalLevel() > 0 ? 0.02F : original;
    }
}
