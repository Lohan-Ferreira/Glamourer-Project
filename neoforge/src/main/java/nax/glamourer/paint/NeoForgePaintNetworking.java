package nax.glamourer.paint;

import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class NeoForgePaintNetworking {
    private NeoForgePaintNetworking() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener((RegisterPayloadHandlersEvent event) -> registerPayloads(event));
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(PaintEditPayload.TYPE, PaintEditPayload.STREAM_CODEC, NeoForgePaintNetworking::handleEdit);
    }

    private static void handleEdit(PaintEditPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player.containerMenu instanceof PaintressMenu menu && menu.containerId == payload.syncId()) {
                menu.handleEdit(payload.action(), payload.fromColor(), payload.toColor(), payload.recolorSimilarShades());
            }
        });
    }
}
