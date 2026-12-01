package fr.lapapeterie.nocraft.network;

import fr.lapapeterie.nocraft.NoCraftData;
import fr.lapapeterie.nocraft.RecipeFilter;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client → serveur : un admin active/désactive une recette ou un mod entier. */
public class TogglePacket {
    public final boolean mod;
    public final String key;
    public final boolean disabled;

    public TogglePacket(boolean mod, String key, boolean disabled) {
        this.mod = mod;
        this.key = key;
        this.disabled = disabled;
    }

    public TogglePacket(FriendlyByteBuf buf) {
        this(buf.readBoolean(), buf.readUtf(), buf.readBoolean());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(mod);
        buf.writeUtf(key);
        buf.writeBoolean(disabled);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer player = ctx.get().getSender();
        ctx.get().setPacketHandled(true);
        // Seuls les admins peuvent modifier : on revérifie côté serveur.
        if (player == null || !player.hasPermissions(2)) return;
        NoCraftData data = NoCraftData.get(player.server);
        if (mod) {
            data.setModDisabled(key, disabled);
        } else {
            ResourceLocation id = ResourceLocation.tryParse(key);
            if (id == null) return;
            data.setRecipeDisabled(id, disabled);
        }
        RecipeFilter.apply(player.server);
        ModNetwork.sendToAdmins(player.server, StatePacket.create(player.server));
    }
}
