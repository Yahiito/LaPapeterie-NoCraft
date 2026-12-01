package fr.lapapeterie.nocraft.network;

import fr.lapapeterie.nocraft.LaPapeterieNoCraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(LaPapeterieNoCraft.MODID, "main"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    private ModNetwork() {}

    public static void register() {
        int id = 0;
        CHANNEL.messageBuilder(OpenScreenPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(OpenScreenPacket::encode)
                .decoder(OpenScreenPacket::new)
                .consumerMainThread(OpenScreenPacket::handle)
                .add();
        CHANNEL.messageBuilder(StatePacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(StatePacket::encode)
                .decoder(StatePacket::new)
                .consumerMainThread(StatePacket::handle)
                .add();
        CHANNEL.messageBuilder(TogglePacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(TogglePacket::encode)
                .decoder(TogglePacket::new)
                .consumerMainThread(TogglePacket::handle)
                .add();
    }

    public static void sendTo(ServerPlayer player, Object message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    /** Envoie un message à tous les admins connectés (permission 2). */
    public static void sendToAdmins(MinecraftServer server, Object message) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (p.hasPermissions(2)) sendTo(p, message);
        }
    }

    public static void sendToServer(Object message) {
        CHANNEL.sendToServer(message);
    }
}
