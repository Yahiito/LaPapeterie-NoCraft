package fr.lapapeterie.nocraft;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashSet;
import java.util.Set;

/**
 * Choix des admins, sauvegardés dans le monde (data/lapapeterie_nocraft.dat).
 */
public class NoCraftData extends SavedData {
    private static final String NAME = LaPapeterieNoCraft.MODID;

    /** Recettes désactivées individuellement. */
    private final Set<ResourceLocation> disabledRecipes = new HashSet<>();
    /** Mods (espaces de noms des recettes) entièrement désactivés. */
    private final Set<String> disabledMods = new HashSet<>();

    public static NoCraftData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(NoCraftData::load, NoCraftData::new, NAME);
    }

    private static NoCraftData load(CompoundTag tag) {
        NoCraftData data = new NoCraftData();
        for (Tag t : tag.getList("recipes", Tag.TAG_STRING)) {
            ResourceLocation id = ResourceLocation.tryParse(t.getAsString());
            if (id != null) data.disabledRecipes.add(id);
        }
        for (Tag t : tag.getList("mods", Tag.TAG_STRING)) {
            data.disabledMods.add(t.getAsString());
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag recipes = new ListTag();
        disabledRecipes.forEach(id -> recipes.add(StringTag.valueOf(id.toString())));
        ListTag mods = new ListTag();
        disabledMods.forEach(m -> mods.add(StringTag.valueOf(m)));
        tag.put("recipes", recipes);
        tag.put("mods", mods);
        return tag;
    }

    public boolean isDisabled(ResourceLocation recipeId) {
        return disabledMods.contains(recipeId.getNamespace()) || disabledRecipes.contains(recipeId);
    }

    public void setRecipeDisabled(ResourceLocation id, boolean disabled) {
        if (disabled ? disabledRecipes.add(id) : disabledRecipes.remove(id)) setDirty();
    }

    public void setModDisabled(String mod, boolean disabled) {
        if (disabled ? disabledMods.add(mod) : disabledMods.remove(mod)) setDirty();
    }

    public Set<ResourceLocation> disabledRecipes() {
        return disabledRecipes;
    }

    public Set<String> disabledMods() {
        return disabledMods;
    }
}
