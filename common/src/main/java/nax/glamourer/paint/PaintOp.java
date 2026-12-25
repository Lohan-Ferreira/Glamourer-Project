package nax.glamourer.paint;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * One paint edit: a source colour in the item's base texture is replaced by a target colour.
 * Colours are packed as opaque 0xRRGGBB values; alpha is never part of an edit.
 */
public record PaintOp(int fromColor, int toColor, boolean recolorSimilarShades) {
    public static final int MAX_COLOR = 0xFFFFFF;

    public static final Codec<PaintOp> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(0, MAX_COLOR).fieldOf("from").forGetter(PaintOp::fromColor),
            Codec.intRange(0, MAX_COLOR).fieldOf("to").forGetter(PaintOp::toColor),
            Codec.BOOL.optionalFieldOf("similar_shades", false).forGetter(PaintOp::recolorSimilarShades)
    ).apply(instance, PaintOp::new));

    public static final StreamCodec<ByteBuf, PaintOp> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, PaintOp::fromColor,
            ByteBufCodecs.VAR_INT, PaintOp::toColor,
            ByteBufCodecs.BOOL, PaintOp::recolorSimilarShades,
            PaintOp::new
    );

    public PaintOp {
        fromColor &= MAX_COLOR;
        toColor &= MAX_COLOR;
    }
}
