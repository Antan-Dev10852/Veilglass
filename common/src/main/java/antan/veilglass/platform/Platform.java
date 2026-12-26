package antan.veilglass.platform;

import java.nio.file.Path;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public interface Platform {
    Path configDir();

    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);

    void sendToServer(CustomPacketPayload payload);

    static Platform get() {
        return Holder.instance;
    }

    static void set(Platform platform) {
        Holder.instance = platform;
    }

    final class Holder {
        private static Platform instance;

        private Holder() {
        }
    }
}
