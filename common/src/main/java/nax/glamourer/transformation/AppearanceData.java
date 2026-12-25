package nax.glamourer.transformation;

import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.component.DyedItemColor;

/**
 * Immutable stored representation of a copied appearance. Only the data that affects the worn or
 * held model is kept, and the value has proper value-based equals/hashCode as required for data
 * component values.
 */
public record AppearanceData(Item item, Optional<DyedItemColor> dyeColor, Optional<ArmorTrim> trim) {
    public static final Codec<AppearanceData> CODEC =
            ItemStack.CODEC.xmap(AppearanceData::fromStack, AppearanceData::toStack);

    public static final StreamCodec<RegistryFriendlyByteBuf, AppearanceData> STREAM_CODEC =
            ItemStack.STREAM_CODEC.map(AppearanceData::fromStack, AppearanceData::toStack);

    public static AppearanceData fromStack(ItemStack stack) {
        if (stack.isEmpty()) {
            return new AppearanceData(Items.AIR, Optional.empty(), Optional.empty());
        }

        return new AppearanceData(
                stack.getItem(),
                Optional.ofNullable(stack.get(DataComponents.DYED_COLOR)),
                Optional.ofNullable(stack.get(DataComponents.TRIM))
        );
    }

    public ItemStack toStack() {
        if (this.item == Items.AIR) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = new ItemStack(this.item);
        this.dyeColor.ifPresent(dye -> stack.set(DataComponents.DYED_COLOR, dye));
        this.trim.ifPresent(trim -> stack.set(DataComponents.TRIM, trim));
        return stack;
    }
}
