package nax.glamourer.transformation;

import nax.glamourer.Glamourer;
import nax.glamourer.paint.PaintressMenu;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public final class ModMenus {
    public static final MenuType<TransformationMenu> TRANSFORMATION_TABLE = Registry.register(
            BuiltInRegistries.MENU,
            ResourceLocation.fromNamespaceAndPath(Glamourer.MOD_ID, "transformation_table"),
            new MenuType<>(TransformationMenu::new, FeatureFlags.VANILLA_SET)
    );

    public static final MenuType<PaintressMenu> PAINTRESS = Registry.register(
            BuiltInRegistries.MENU,
            ResourceLocation.fromNamespaceAndPath(Glamourer.MOD_ID, "paintress"),
            new MenuType<>(PaintressMenu::new, FeatureFlags.VANILLA_SET)
    );

    private ModMenus() {
    }

    public static void initialize() {
        // Loading this class registers the menu types.
    }

    public static MenuType<TransformationMenu> transformationTable() {
        return TRANSFORMATION_TABLE;
    }

    public static MenuType<PaintressMenu> paintress() {
        return PAINTRESS;
    }
}
