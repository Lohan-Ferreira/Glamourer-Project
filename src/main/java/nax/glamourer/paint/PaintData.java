package nax.glamourer.paint;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Ordered, bounded list of paint operations stored on an item stack. The list is ordered because
 * edits are applied one after another to the base texture.
 */
public final class PaintData {
    public static final int MAX_OPERATIONS = 32;

    public static final Codec<PaintData> CODEC = Codec.list(PaintOp.CODEC).comapFlatMap(
            list -> list.size() > MAX_OPERATIONS
                    ? DataResult.error(() -> "Too many paint operations: " + list.size() + " (max " + MAX_OPERATIONS + ")")
                    : DataResult.success(new PaintData(list)),
            PaintData::operations
    );

    public static final StreamCodec<ByteBuf, PaintData> STREAM_CODEC = ByteBufCodecs
            .collection(ArrayList::new, PaintOp.STREAM_CODEC, MAX_OPERATIONS)
            .map(PaintData::new, data -> new ArrayList<>(data.operations()));

    private static final PaintData EMPTY = new PaintData(List.of());

    private final List<PaintOp> operations;

    public PaintData(List<PaintOp> operations) {
        Objects.requireNonNull(operations, "operations");
        List<PaintOp> sanitized = new ArrayList<>(Math.min(operations.size(), MAX_OPERATIONS));
        for (PaintOp operation : operations) {
            if (operation != null) {
                sanitized.add(operation);
                if (sanitized.size() == MAX_OPERATIONS) {
                    break;
                }
            }
        }
        this.operations = List.copyOf(sanitized);
    }

    public static PaintData empty() {
        return EMPTY;
    }

    public List<PaintOp> operations() {
        return this.operations;
    }

    public boolean isEmpty() {
        return this.operations.isEmpty();
    }

    public int size() {
        return this.operations.size();
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof PaintData other)) {
            return false;
        }
        return this.operations.equals(other.operations);
    }

    @Override
    public int hashCode() {
        return this.operations.hashCode();
    }

    @Override
    public String toString() {
        return "PaintData" + this.operations;
    }
}
