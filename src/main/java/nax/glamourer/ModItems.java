package nax.glamourer;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public final class ModItems {
    private ModItems() {
    }

    public static Item register(Item item, String id) {
        ResourceLocation itemId = ResourceLocation.fromNamespaceAndPath(Glamourer.MOD_ID, id);
        return Registry.register(BuiltInRegistries.ITEM, itemId, item);
    }
}
