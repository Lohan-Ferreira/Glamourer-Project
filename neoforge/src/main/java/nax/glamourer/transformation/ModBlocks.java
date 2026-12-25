package nax.glamourer.transformation;

import nax.glamourer.Glamourer;
import nax.glamourer.paint.PaintressBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Glamourer.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Glamourer.MOD_ID);

    public static final DeferredBlock<TransformationTableBlock> TRANSFORMATION_TABLE =
            BLOCKS.registerBlock(
                    "transformation_table",
                    TransformationTableBlock::new,
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_PURPLE)
                            .instrument(NoteBlockInstrument.BASEDRUM)
                            .requiresCorrectToolForDrops()
                            .strength(3.5F)
                            .sound(SoundType.STONE)
            );

    public static final DeferredItem<BlockItem> TRANSFORMATION_TABLE_ITEM =
            ITEMS.register("transformation_table",
                    () -> new BlockItem(TRANSFORMATION_TABLE.get(), new Item.Properties()));

    public static final DeferredBlock<PaintressBlock> PAINTRESS =
            BLOCKS.registerBlock(
                    "paintress",
                    PaintressBlock::new,
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_CYAN)
                            .instrument(NoteBlockInstrument.BASEDRUM)
                            .requiresCorrectToolForDrops()
                            .strength(3.5F)
                            .sound(SoundType.STONE)
            );

    public static final DeferredItem<BlockItem> PAINTRESS_ITEM =
            ITEMS.register("paintress",
                    () -> new BlockItem(PAINTRESS.get(), new Item.Properties()));

    private ModBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        modEventBus.addListener((BuildCreativeModeTabContentsEvent event) -> addCreative(event));
    }

    public static TransformationTableBlock transformationTable() {
        return TRANSFORMATION_TABLE.get();
    }

    public static PaintressBlock paintress() {
        return PAINTRESS.get();
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(TRANSFORMATION_TABLE_ITEM.get());
            event.accept(PAINTRESS_ITEM.get());
        }
    }
}
