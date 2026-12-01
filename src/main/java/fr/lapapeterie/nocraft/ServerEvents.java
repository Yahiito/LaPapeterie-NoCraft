package fr.lapapeterie.nocraft;

import fr.lapapeterie.nocraft.network.ModNetwork;
import fr.lapapeterie.nocraft.network.OpenScreenPacket;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ServerEvents {

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        RecipeFilter.snapshot(event.getServer());
        RecipeFilter.apply(event.getServer());
    }

    /** Après /reload, le RecipeManager est rechargé en entier : on refait la photo puis on filtre. */
    @SubscribeEvent
    public void onDatapackSync(OnDatapackSyncEvent event) {
        if (event.getPlayer() != null) return; // simple connexion d'un joueur : rien à refaire
        RecipeFilter.snapshot(event.getPlayerList().getServer());
        RecipeFilter.apply(event.getPlayerList().getServer());
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("nocraft")
                .requires(src -> src.hasPermission(2))
                .executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    ModNetwork.sendTo(player, OpenScreenPacket.create(player.server));
                    return 1;
                }));
    }
}
