package nax.glamourer.client;

import nax.glamourer.Glamourer;
import nax.glamourer.client.paint.PaintTextureCache;
import nax.glamourer.client.paint.PaintressScreen;
import nax.glamourer.client.transformation.TransformationScreen;
import nax.glamourer.transformation.ModMenus;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = Glamourer.MOD_ID, dist = Dist.CLIENT)
public class GlamourerClient {
    public GlamourerClient(IEventBus modEventBus, ModContainer container) {
        modEventBus.register(this);
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> PaintTextureCache.tick());
        AppearanceTooltips.register();
    }

    @SubscribeEvent
    void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.TRANSFORMATION_TABLE.get(), TransformationScreen::new);
        event.register(ModMenus.PAINTRESS.get(), PaintressScreen::new);
    }

    @SubscribeEvent
    void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new PaintReloadListener());
    }

    private static final class PaintReloadListener implements ResourceManagerReloadListener {
        @Override
        public void onResourceManagerReload(ResourceManager resourceManager) {
            PaintTextureCache.clear();
        }
    }
}
