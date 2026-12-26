package antan.veilglass.fabric;

import antan.veilglass.client.ClientHooks;
import antan.veilglass.client.ClientState;
import antan.veilglass.client.SilhouetteRenderer;
import antan.veilglass.net.RevealPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

public final class VeilglassFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBindingHelper.registerKeyBinding(ClientHooks.MARK_KEY);
        ClientPlayNetworking.registerGlobalReceiver(RevealPayload.TYPE, (payload, context) -> ClientState.accept(payload));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientState.reset());
        ClientTickEvents.END_CLIENT_TICK.register(client -> ClientHooks.tick());
        WorldRenderEvents.AFTER_TRANSLUCENT.register(context ->
                SilhouetteRenderer.render(context.camera(), context.tickCounter().getGameTimeDeltaPartialTick(false)));
    }
}
