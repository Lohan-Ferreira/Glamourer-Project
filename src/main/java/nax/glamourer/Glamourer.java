package nax.glamourer;

import nax.glamourer.paint.PaintNetworking;
import nax.glamourer.transformation.ModBlocks;
import nax.glamourer.transformation.ModComponents;
import nax.glamourer.transformation.ModMenus;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Glamourer.MOD_ID)
public class Glamourer {
    public static final String MOD_ID = "glamourer";

    public Glamourer(IEventBus modEventBus) {
        ModComponents.register(modEventBus);
        ModMenus.register(modEventBus);
        ModBlocks.register(modEventBus);
        PaintNetworking.register(modEventBus);
    }
}
