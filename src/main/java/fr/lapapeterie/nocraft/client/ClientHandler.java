package fr.lapapeterie.nocraft.client;

import fr.lapapeterie.nocraft.network.OpenScreenPacket;
import fr.lapapeterie.nocraft.network.StatePacket;
import net.minecraft.client.Minecraft;

/** Code exécuté uniquement côté client (appelé depuis les paquets). */
public final class ClientHandler {
    private ClientHandler() {}

    public static void openScreen(OpenScreenPacket packet) {
        Minecraft.getInstance().setScreen(new NoCraftScreen(packet.entries, packet.state));
    }

    public static void updateState(StatePacket state) {
        if (Minecraft.getInstance().screen instanceof NoCraftScreen screen) {
            screen.updateState(state);
        }
    }
}
