package nax.glamourer.transformation;

import nax.glamourer.Glamourer;
import nax.glamourer.paint.PaintressBlock;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

public final class ModBlocks {
    public static final Block TRANSFORMATION_TABLE = Registry.register(
            BuiltInRegistries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(Glamourer.MOD_ID, "transformation_table"),
            new TransformationTableBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_PURPLE)
                            .instrument(NoteBlockInstrument.BASEDRUM)
                            .requiresCorrectToolForDrops()
                            .strength(3.5F)
                            .sound(SoundType.STONE)
            )
    );

    public static final Item TRANSFORMATION_TABLE_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            ResourceLocation.fromNamespaceAndPath(Glamourer.MOD_ID, "transformation_table"),
            new BlockItem(TRANSFORMATION_TABLE, new Item.Properties())
    );

    public static final Block PAINTRESS = Registry.register(
            BuiltInRegistries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(Glamourer.MOD_ID, "paintress"),
            new PaintressBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_CYAN)
                            .instrument(NoteBlockInstrument.BASEDRUM)
                            .requiresCorrectToolForDrops()
                            .strength(3.5F)
                            .sound(SoundType.STONE)
            )
    );

    public static final Item PAINTRESS_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            ResourceLocation.fromNamespaceAndPath(Glamourer.MOD_ID, "paintress"),
            new BlockItem(PAINTRESS, new Item.Properties())
    );

    private ModBlocks() {
    }

    public static void initialize() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .register(entries -> {
                    entries.accept(TRANSFORMATION_TABLE_ITEM);
                    entries.accept(PAINTRESS_ITEM);
                });
    }

    public static TransformationTableBlock transformationTable() {
        return (TransformationTableBlock) TRANSFORMATION_TABLE;
    }

    public static PaintressBlock paintress() {
        return (PaintressBlock) PAINTRESS;
    }
}
