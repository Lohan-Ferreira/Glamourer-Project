package nax.glamourer.client;

import nax.glamourer.Glamourer;
import nax.glamourer.client.paint.PaintTextureCache;
import nax.glamourer.client.paint.PaintressScreen;
import nax.glamourer.client.transformation.TransformationScreen;
import nax.glamourer.paint.PaintNetworking;
import nax.glamourer.transformation.ModMenus;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

public class GlamourerClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MenuScreens.register(ModMenus.transformationTable(), TransformationScreen::new);
        MenuScreens.register(ModMenus.paintress(), PaintressScreen::new);
        PaintNetworking.setSender(ClientPlayNetworking::send);
        AppearanceTooltips.register();

        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new PaintReloadListener());
        ClientTickEvents.END_CLIENT_TICK.register(client -> PaintTextureCache.tick());
    }

    private static final class PaintReloadListener implements ResourceManagerReloadListener, IdentifiableResourceReloadListener {
        @Override
        public ResourceLocation getFabricId() {
            return ResourceLocation.fromNamespaceAndPath(Glamourer.MOD_ID, "paint_cache");
        }

        @Override
        public void onResourceManagerReload(ResourceManager resourceManager) {
            PaintTextureCache.clear();
        }
    }
}
