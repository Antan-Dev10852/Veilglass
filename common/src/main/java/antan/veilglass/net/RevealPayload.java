package antan.veilglass.net;

import antan.veilglass.Veilglass;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record RevealPayload(boolean catsEye, int focalLevel, List<Target> targets) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<RevealPayload> TYPE = new CustomPacketPayload.Type<>(Veilglass.id("reveal"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RevealPayload> CODEC = StreamCodec.of(RevealPayload::write, RevealPayload::read);

    private static void write(RegistryFriendlyByteBuf buf, RevealPayload payload) {
        buf.writeBoolean(payload.catsEye);
        buf.writeVarInt(payload.focalLevel);
        buf.writeVarInt(payload.targets.size());
        payload.targets.forEach(target -> target.write(buf));
    }

    private static RevealPayload read(RegistryFriendlyByteBuf buf) {
        boolean catsEye = buf.readBoolean();
        int focalLevel = buf.readVarInt();
        int size = buf.readVarInt();
        List<Target> targets = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            targets.add(Target.read(buf));
        }
        return new RevealPayload(catsEye, focalLevel, targets);
    }

    @Override
    public CustomPacketPayload.Type<RevealPayload> type() {
        return TYPE;
    }
}
