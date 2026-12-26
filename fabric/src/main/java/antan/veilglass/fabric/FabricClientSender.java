package antan.veilglass.fabric;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

final class FabricClientSender {
    private FabricClientSender() {
    }

    static void send(CustomPacketPayload payload) {
        if (ClientPlayNetworking.canSend(payload.type().id())) {
            ClientPlayNetworking.send(payload);
        }
    }
}
