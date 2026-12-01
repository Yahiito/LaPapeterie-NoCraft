package fr.lapapeterie.nocraft;

import fr.lapapeterie.nocraft.network.ModNetwork;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;

/**
 * La Papeterie - NoCraft : permet aux admins de désactiver des recettes de craft
 * (une par une ou un mod entier) depuis l'écran ouvert par /nocraft.
 */
@Mod(LaPapeterieNoCraft.MODID)
public class LaPapeterieNoCraft {
    public static final String MODID = "lapapeterie_nocraft";

    public LaPapeterieNoCraft() {
        ModNetwork.register();
        MinecraftForge.EVENT_BUS.register(new ServerEvents());
    }
}
