package antan.veilglass.net;

import net.minecraft.network.FriendlyByteBuf;

public record Target(int entityId, Kind kind, double x, double y, double z, float width, float height) {
    public enum Kind {
        INFRARED,
        ECHO,
        MARK,
        FOCUS
    }

    void write(FriendlyByteBuf buf) {
        buf.writeVarInt(entityId);
        buf.writeEnum(kind);
        buf.writeDouble(x);
        buf.writeDouble(y);
        buf.writeDouble(z);
        buf.writeFloat(width);
        buf.writeFloat(height);
    }

    static Target read(FriendlyByteBuf buf) {
        return new Target(buf.readVarInt(), buf.readEnum(Kind.class), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat(), buf.readFloat());
    }
}
