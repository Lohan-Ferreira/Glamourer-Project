package nax.glamourer.transformation;

import nax.glamourer.Glamourer;
import nax.glamourer.paint.PaintressMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, Glamourer.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<TransformationMenu>> TRANSFORMATION_TABLE =
            MENUS.register("transformation_table",
                    () -> new MenuType<>(TransformationMenu::new, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<PaintressMenu>> PAINTRESS =
            MENUS.register("paintress",
                    () -> new MenuType<>(PaintressMenu::new, FeatureFlags.VANILLA_SET));

    private ModMenus() {
    }

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }

    public static MenuType<TransformationMenu> transformationTable() {
        return TRANSFORMATION_TABLE.get();
    }

    public static MenuType<PaintressMenu> paintress() {
        return PAINTRESS.get();
    }
}
