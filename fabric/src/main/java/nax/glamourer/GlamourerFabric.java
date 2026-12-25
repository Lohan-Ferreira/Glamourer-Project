package nax.glamourer;

import nax.glamourer.paint.FabricPaintNetworking;
import nax.glamourer.transformation.ModBlocks;
import nax.glamourer.transformation.ModComponents;
import nax.glamourer.transformation.ModMenus;
import net.fabricmc.api.ModInitializer;

public class GlamourerFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ModComponents.initialize();
        ModMenus.initialize();
        FabricPaintNetworking.initialize();
        ModBlocks.initialize();
    }
}
