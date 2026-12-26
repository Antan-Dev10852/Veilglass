package antan.veilglass.net;

import antan.veilglass.Veilglass;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record MarkPayload() implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MarkPayload> TYPE = new CustomPacketPayload.Type<>(Veilglass.id("mark"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MarkPayload> CODEC = StreamCodec.unit(new MarkPayload());

    @Override
    public CustomPacketPayload.Type<MarkPayload> type() {
        return TYPE;
    }
}
