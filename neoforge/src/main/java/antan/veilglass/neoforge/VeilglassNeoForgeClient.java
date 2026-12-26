package antan.veilglass.neoforge;

import antan.veilglass.client.ClientHooks;
import antan.veilglass.client.ClientState;
import antan.veilglass.client.SilhouetteRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

final class VeilglassNeoForgeClient {
    private VeilglassNeoForgeClient() {
    }

    static void init(IEventBus bus) {
        bus.addListener((RegisterKeyMappingsEvent event) -> event.register(ClientHooks.MARK_KEY));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> ClientHooks.tick());
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> ClientState.reset());
        NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent event) -> {
            if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
                SilhouetteRenderer.render(event.getCamera(), event.getPartialTick().getGameTimeDeltaPartialTick(false));
            }
        });
    }
}
