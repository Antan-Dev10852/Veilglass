package antan.veilglass.fabric;

import antan.veilglass.Veilglass;
import antan.veilglass.content.ModContent;
import antan.veilglass.net.MarkPayload;
import antan.veilglass.net.RevealPayload;
import antan.veilglass.platform.Platform;
import antan.veilglass.server.ServerLogic;
import java.nio.file.Path;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;

public final class VeilglassFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Veilglass.init(new Platform() {
            @Override
            public Path configDir() {
                return FabricLoader.getInstance().getConfigDir();
            }

            @Override
            public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
                if (ServerPlayNetworking.canSend(player, payload.type().id())) {
                    ServerPlayNetworking.send(player, payload);
                }
            }

            @Override
            public void sendToServer(CustomPacketPayload payload) {
                if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
                    FabricClientSender.send(payload);
                }
            }
        });
        Registry.register(BuiltInRegistries.ITEM, Veilglass.id("veil_lens"), ModContent.createVeilLens());
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> entries.accept(ModContent.veilLens()));
        PayloadTypeRegistry.playS2C().register(RevealPayload.TYPE, RevealPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(MarkPayload.TYPE, MarkPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(MarkPayload.TYPE, (payload, context) -> ServerLogic.requestMark(context.player()));
        ServerTickEvents.END_SERVER_TICK.register(ServerLogic::tick);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> ServerLogic.forget(handler.player));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ServerLogic.clear());
    }
}
