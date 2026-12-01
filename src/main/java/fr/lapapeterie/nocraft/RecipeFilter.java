package fr.lapapeterie.nocraft;

import net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Retire les recettes désactivées du RecipeManager du serveur, puis renvoie la liste
 * aux clients : l'établi, l'inventaire, le livre de recettes et JEI se mettent à jour
 * immédiatement, sans redémarrage.
 */
public final class RecipeFilter {
    /** Toutes les recettes chargées par les datapacks, avant filtrage. */
    private static final Map<ResourceLocation, Recipe<?>> ALL = new LinkedHashMap<>();

    private RecipeFilter() {}

    /** À appeler juste après un (re)chargement des datapacks : le RecipeManager est alors complet. */
    public static void snapshot(MinecraftServer server) {
        ALL.clear();
        for (Recipe<?> r : server.getRecipeManager().getRecipes()) {
            ALL.put(r.getId(), r);
        }
    }

    /** Toutes les recettes de craft connues (y compris celles désactivées). */
    public static List<CraftingRecipe> craftingRecipes() {
        List<CraftingRecipe> list = new ArrayList<>();
        for (Recipe<?> r : ALL.values()) {
            if (r.getType() == RecipeType.CRAFTING && r instanceof CraftingRecipe c) list.add(c);
        }
        return list;
    }

    /** Applique les choix des admins et synchronise tous les joueurs connectés. */
    public static void apply(MinecraftServer server) {
        if (ALL.isEmpty()) snapshot(server);
        NoCraftData data = NoCraftData.get(server);
        List<Recipe<?>> kept = new ArrayList<>(ALL.size());
        for (Recipe<?> r : ALL.values()) {
            if (r.getType() == RecipeType.CRAFTING && data.isDisabled(r.getId())) continue;
            kept.add(r);
        }
        server.getRecipeManager().replaceRecipes(kept);
        // Le client (et JEI, via RecipesUpdatedEvent) reçoit la nouvelle liste tout de suite.
        server.getPlayerList().broadcastAll(new ClientboundUpdateRecipesPacket(server.getRecipeManager().getRecipes()));
    }
}
