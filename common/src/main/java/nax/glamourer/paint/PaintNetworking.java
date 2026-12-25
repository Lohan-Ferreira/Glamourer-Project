package nax.glamourer.paint;

/**
 * Loader-independent hook for sending paint edits from the client screen. Each loader module
 * installs its own sender and registers its own server-side payload receiver.
 */
public final class PaintNetworking {
    @FunctionalInterface
    public interface Sender {
        void send(PaintEditPayload payload);
    }

    private static Sender sender = payload -> {
    };

    private PaintNetworking() {
    }

    public static void setSender(Sender sender) {
        PaintNetworking.sender = sender;
    }

    public static void sendToServer(PaintEditPayload payload) {
        sender.send(payload);
    }
}
