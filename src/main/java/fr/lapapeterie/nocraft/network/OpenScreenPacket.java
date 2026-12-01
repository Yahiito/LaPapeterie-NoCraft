package fr.lapapeterie.nocraft.network;

import fr.lapapeterie.nocraft.RecipeFilter;
import fr.lapapeterie.nocraft.client.ClientHandler;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Serveur → client : liste complète des recettes de craft + état actuel, ouvre l'écran. */
public class OpenScreenPacket {
    /** Une recette : son identifiant et l'objet produit (sans NBT, pour rester léger). */
    public record Entry(ResourceLocation id, Item result, int count) {}

    public final List<Entry> entries;
    public final StatePacket state;

    public OpenScreenPacket(List<Entry> entries, StatePacket state) {
        this.entries = entries;
        this.state = state;
    }

    public static OpenScreenPacket create(MinecraftServer server) {
        List<Entry> entries = new ArrayList<>();
        for (CraftingRecipe r : RecipeFilter.craftingRecipes()) {
            ItemStack out;
            try {
                out = r.getResultItem(server.registryAccess());
            } catch (Exception e) {
                out = ItemStack.EMPTY; // recettes spéciales (feux d'artifice, etc.)
            }
            entries.add(new Entry(r.getId(), out.getItem(), out.getCount()));
        }
        return new OpenScreenPacket(entries, StatePacket.create(server));
    }

    public OpenScreenPacket(FriendlyByteBuf buf) {
        int n = buf.readVarInt();
        entries = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            ResourceLocation id = buf.readResourceLocation();
            Item item = buf.readById(BuiltInRegistries.ITEM);
            int count = buf.readVarInt();
            entries.add(new Entry(id, item, count));
        }
        state = new StatePacket(buf);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(entries.size());
        for (Entry e : entries) {
            buf.writeResourceLocation(e.id());
            buf.writeId(BuiltInRegistries.ITEM, e.result());
            buf.writeVarInt(e.count());
        }
        state.encode(buf);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHandler.openScreen(this));
        ctx.get().setPacketHandled(true);
    }
}
