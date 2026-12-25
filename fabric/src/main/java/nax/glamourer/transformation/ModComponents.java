package nax.glamourer.transformation;

import nax.glamourer.Glamourer;
import nax.glamourer.paint.PaintData;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public final class ModComponents {
    public static final DataComponentType<AppearanceData> APPEARANCE = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            ResourceLocation.fromNamespaceAndPath(Glamourer.MOD_ID, "appearance"),
            DataComponentType.<AppearanceData>builder()
                    .persistent(AppearanceData.CODEC)
                    .networkSynchronized(AppearanceData.STREAM_CODEC)
                    .build()
    );

    public static final DataComponentType<PaintData> PAINT = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            ResourceLocation.fromNamespaceAndPath(Glamourer.MOD_ID, "paint"),
            DataComponentType.<PaintData>builder()
                    .persistent(PaintData.CODEC)
                    .networkSynchronized(PaintData.STREAM_CODEC)
                    .build()
    );

    private ModComponents() {
    }

    public static void initialize() {
        // Loading this class registers the components.
    }

    public static DataComponentType<AppearanceData> appearance() {
        return APPEARANCE;
    }

    public static DataComponentType<PaintData> paint() {
        return PAINT;
    }
}
