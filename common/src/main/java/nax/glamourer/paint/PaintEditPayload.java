package nax.glamourer.paint;

import nax.glamourer.Glamourer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server request to mutate the pending paint edits in a Paintress menu. The result slot
 * is synchronized back through the normal container slot protocol.
 */
public record PaintEditPayload(int syncId, int action, int fromColor, int toColor, boolean recolorSimilarShades)
        implements CustomPacketPayload {
    public static final int ACTION_SET = 0;
    public static final int ACTION_REMOVE = 1;
    public static final int ACTION_CLEAR = 2;

    public static final Type<PaintEditPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(Glamourer.MOD_ID, "paint_edit")
    );

    public static final StreamCodec<FriendlyByteBuf, PaintEditPayload> STREAM_CODEC = CustomPacketPayload.codec(
            PaintEditPayload::write,
            PaintEditPayload::read
    );

    private void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.syncId);
        buffer.writeVarInt(this.action);
        buffer.writeVarInt(this.fromColor);
        buffer.writeVarInt(this.toColor);
        buffer.writeBoolean(this.recolorSimilarShades);
    }

    private static PaintEditPayload read(FriendlyByteBuf buffer) {
        return new PaintEditPayload(
                buffer.readVarInt(),
                buffer.readVarInt(),
                buffer.readVarInt(),
                buffer.readVarInt(),
                buffer.readBoolean()
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
