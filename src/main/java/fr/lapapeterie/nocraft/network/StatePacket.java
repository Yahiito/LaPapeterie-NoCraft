package fr.lapapeterie.nocraft.network;

import fr.lapapeterie.nocraft.NoCraftData;
import fr.lapapeterie.nocraft.client.ClientHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

/** Serveur → client : recettes et mods actuellement désactivés. */
public class StatePacket {
    public final Set<ResourceLocation> disabledRecipes;
    public final Set<String> disabledMods;

    public StatePacket(Set<ResourceLocation> disabledRecipes, Set<String> disabledMods) {
        this.disabledRecipes = disabledRecipes;
        this.disabledMods = disabledMods;
    }

    public static StatePacket create(MinecraftServer server) {
        NoCraftData data = NoCraftData.get(server);
        return new StatePacket(new HashSet<>(data.disabledRecipes()), new HashSet<>(data.disabledMods()));
    }

    public StatePacket(FriendlyByteBuf buf) {
        disabledRecipes = buf.readCollection(HashSet::new, FriendlyByteBuf::readResourceLocation);
        disabledMods = buf.readCollection(HashSet::new, FriendlyByteBuf::readUtf);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeCollection(disabledRecipes, FriendlyByteBuf::writeResourceLocation);
        buf.writeCollection(disabledMods, FriendlyByteBuf::writeUtf);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHandler.updateState(this));
        ctx.get().setPacketHandled(true);
    }
}
