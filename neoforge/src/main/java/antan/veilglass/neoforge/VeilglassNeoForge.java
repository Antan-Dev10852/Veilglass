package antan.veilglass.neoforge;

import antan.veilglass.Veilglass;
import antan.veilglass.client.ClientState;
import antan.veilglass.content.ModContent;
import antan.veilglass.net.MarkPayload;
import antan.veilglass.net.RevealPayload;
import antan.veilglass.platform.Platform;
import antan.veilglass.server.ServerLogic;
import java.nio.file.Path;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(Veilglass.MOD_ID)
public final class VeilglassNeoForge {
    public VeilglassNeoForge(IEventBus bus) {
        Veilglass.init(new Platform() {
            @Override
            public Path configDir() {
                return FMLPaths.CONFIGDIR.get();
            }

            @Override
            public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
                if (player.connection.hasChannel(payload.type())) {
                    PacketDistributor.sendToPlayer(player, payload);
                }
            }

            @Override
            public void sendToServer(CustomPacketPayload payload) {
                PacketDistributor.sendToServer(payload);
            }
        });
        bus.addListener(this::register);
        bus.addListener(this::payloads);
        bus.addListener(this::creativeTabs);
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> ServerLogic.tick(event.getServer()));
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> ServerLogic.clear());
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                ServerLogic.forget(player);
            }
        });
        if (FMLEnvironment.dist.isClient()) {
            VeilglassNeoForgeClient.init(bus);
        }
    }

    private void register(RegisterEvent event) {
        event.register(Registries.ITEM, Veilglass.id("veil_lens"), ModContent::createVeilLens);
    }

    private void payloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(RevealPayload.TYPE, RevealPayload.CODEC, (payload, context) -> ClientState.accept(payload));
        registrar.playToServer(MarkPayload.TYPE, MarkPayload.CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) {
                ServerLogic.requestMark(player);
            }
        });
    }

    private void creativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModContent.veilLens());
        }
    }
}
