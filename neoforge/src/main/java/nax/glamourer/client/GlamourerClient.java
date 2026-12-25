package nax.glamourer.client;

import nax.glamourer.Glamourer;
import nax.glamourer.client.paint.PaintTextureCache;
import nax.glamourer.client.paint.PaintressScreen;
import nax.glamourer.client.transformation.TransformationScreen;
import nax.glamourer.transformation.ModMenus;
import nax.glamourer.paint.PaintNetworking;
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
import net.neoforged.neoforge.network.PacketDistributor;

@Mod(value = Glamourer.MOD_ID, dist = Dist.CLIENT)
public class GlamourerClient {
    public GlamourerClient(IEventBus modEventBus, ModContainer container) {
        modEventBus.register(this);
        PaintNetworking.setSender(PacketDistributor::sendToServer);
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> PaintTextureCache.tick());
        AppearanceTooltips.register();
    }

    @SubscribeEvent
    void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.transformationTable(), TransformationScreen::new);
        event.register(ModMenus.paintress(), PaintressScreen::new);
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
