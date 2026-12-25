package nax.glamourer;

import nax.glamourer.paint.PaintNetworking;
import nax.glamourer.transformation.ModBlocks;
import nax.glamourer.transformation.ModComponents;
import nax.glamourer.transformation.ModMenus;
import net.fabricmc.api.ModInitializer;

public class Glamourer implements ModInitializer {
    public static final String MOD_ID = "glamourer";

    @Override
    public void onInitialize() {
        ModComponents.initialize();
        ModMenus.initialize();
        PaintNetworking.initialize();
        ModBlocks.initialize();
    }
}
