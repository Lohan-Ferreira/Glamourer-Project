package nax.glamourer.transformation;

import nax.glamourer.Glamourer;
import nax.glamourer.paint.PaintData;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModComponents {
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Glamourer.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemStack>> APPEARANCE =
            COMPONENTS.registerComponentType("appearance", builder -> builder
                    .persistent(ItemStack.CODEC)
                    .networkSynchronized(ItemStack.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<PaintData>> PAINT =
            COMPONENTS.registerComponentType("paint", builder -> builder
                    .persistent(PaintData.CODEC)
                    .networkSynchronized(PaintData.STREAM_CODEC));

    private ModComponents() {
    }

    public static void register(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
    }
}
