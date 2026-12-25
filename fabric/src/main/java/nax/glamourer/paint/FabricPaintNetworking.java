package nax.glamourer.paint;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.entity.player.Player;

public final class FabricPaintNetworking {
    private FabricPaintNetworking() {
    }

    public static void initialize() {
        PayloadTypeRegistry.playC2S().register(PaintEditPayload.TYPE, PaintEditPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(PaintEditPayload.TYPE, (payload, context) -> {
            Player player = context.player();
            context.server().execute(() -> {
                if (player.containerMenu instanceof PaintressMenu menu && menu.containerId == payload.syncId()) {
                    menu.handleEdit(payload.action(), payload.fromColor(), payload.toColor(), payload.recolorSimilarShades());
                }
            });
        });
    }
}
