package fr.lapapeterie.nocraft.client;

import fr.lapapeterie.nocraft.network.ModNetwork;
import fr.lapapeterie.nocraft.network.OpenScreenPacket.Entry;
import fr.lapapeterie.nocraft.network.StatePacket;
import fr.lapapeterie.nocraft.network.TogglePacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.forgespi.language.IModInfo;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Écran admin : recettes de craft regroupées par mod, sections repliables,
 * une case par recette et un interrupteur par mod, avec recherche.
 */
public class NoCraftScreen extends Screen {
    private static final int ROW_H = 20;
    private static final int TOP = 56;

    /** Une recette prête à afficher. */
    private record Line(ResourceLocation id, ItemStack icon, String name, String search) {}

    /** Une ligne visible : soit un en-tête de mod, soit une recette. */
    private record Row(String mod, Line line) {}

    private final Map<String, List<Line>> byMod = new TreeMap<>();
    private final Map<String, String> modNames = new TreeMap<>();
    private final Set<String> expanded = new HashSet<>();
    private Set<ResourceLocation> disabledRecipes;
    private Set<String> disabledMods;

    private final List<Row> rows = new ArrayList<>();
    private EditBox search;
    private double scroll;
    private int left, right, bottom;

    public NoCraftScreen(List<Entry> entries, StatePacket state) {
        super(Component.literal("NoCraft — recettes de craft"));
        for (Entry e : entries) {
            ItemStack icon = e.result() == Items.AIR ? new ItemStack(Items.CRAFTING_TABLE) : new ItemStack(e.result(), Math.max(1, e.count()));
            String name = e.result() == Items.AIR ? e.id().getPath() : icon.getHoverName().getString();
            String key = (name + " " + e.id()).toLowerCase(Locale.ROOT);
            byMod.computeIfAbsent(e.id().getNamespace(), k -> new ArrayList<>()).add(new Line(e.id(), icon, name, key));
        }
        for (Map.Entry<String, List<Line>> m : byMod.entrySet()) {
            m.getValue().sort((a, b) -> a.name().compareToIgnoreCase(b.name()));
            modNames.put(m.getKey(), ModList.get().getModContainerById(m.getKey())
                    .map(c -> c.getModInfo()).map(IModInfo::getDisplayName).orElse(m.getKey()));
        }
        this.disabledRecipes = state.disabledRecipes;
        this.disabledMods = state.disabledMods;
    }

    @Override
    protected void init() {
        int panelW = Math.min(360, width - 20);
        left = (width - panelW) / 2;
        right = left + panelW;
        bottom = height - 30;

        String previous = search == null ? "" : search.getValue();
        search = new EditBox(font, left, 28, panelW - 130, 18, Component.literal("Rechercher"));
        search.setHint(Component.literal("Rechercher une recette…"));
        search.setValue(previous);
        search.setResponder(s -> { scroll = 0; rebuild(); });
        addRenderableWidget(search);

        addRenderableWidget(Button.builder(Component.literal("Tout ouvrir"), b -> { expanded.addAll(byMod.keySet()); rebuild(); })
                .bounds(right - 125, 27, 60, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Tout fermer"), b -> { expanded.clear(); rebuild(); })
                .bounds(right - 62, 27, 62, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Fermer"), b -> onClose())
                .bounds(width / 2 - 50, height - 25, 100, 20).build());
        rebuild();
    }

    public void updateState(StatePacket state) {
        this.disabledRecipes = state.disabledRecipes;
        this.disabledMods = state.disabledMods;
    }

    private void rebuild() {
        rows.clear();
        String q = search == null ? "" : search.getValue().trim().toLowerCase(Locale.ROOT);
        for (Map.Entry<String, List<Line>> m : byMod.entrySet()) {
            String mod = m.getKey();
            boolean modMatches = !q.isEmpty() && (mod.contains(q) || modNames.get(mod).toLowerCase(Locale.ROOT).contains(q));
            List<Line> matching = new ArrayList<>();
            for (Line l : m.getValue()) {
                if (q.isEmpty() || modMatches || l.search().contains(q)) matching.add(l);
            }
            if (matching.isEmpty()) continue;
            rows.add(new Row(mod, null));
            // Pendant une recherche, les sections qui contiennent un résultat sont ouvertes d'office.
            if (expanded.contains(mod) || (!q.isEmpty() && !modMatches)) {
                for (Line l : matching) rows.add(new Row(mod, l));
            }
        }
        scroll = Mth.clamp(scroll, 0, maxScroll());
    }

    private int maxScroll() {
        return Math.max(0, rows.size() * ROW_H - (bottom - TOP));
    }

    private int disabledCount(String mod) {
        if (disabledMods.contains(mod)) return byMod.get(mod).size();
        int n = 0;
        for (Line l : byMod.get(mod)) if (disabledRecipes.contains(l.id())) n++;
        return n;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        g.drawCenteredString(font, title, width / 2, 10, 0xFFFFFF);
        g.fill(left - 2, TOP - 2, right + 2, bottom + 2, 0xAA000000);

        g.enableScissor(left, TOP, right, bottom);
        int y = TOP - (int) scroll;
        for (Row row : rows) {
            if (y + ROW_H >= TOP && y <= bottom) {
                boolean hover = mouseX >= left && mouseX < right && mouseY >= y && mouseY < y + ROW_H && mouseY >= TOP && mouseY < bottom;
                if (row.line() == null) renderHeader(g, row.mod(), y, hover);
                else renderRecipe(g, row.mod(), row.line(), y, hover);
            }
            y += ROW_H;
        }
        g.disableScissor();

        if (rows.isEmpty()) g.drawCenteredString(font, "Aucune recette trouvée.", width / 2, TOP + 10, 0xAAAAAA);
        super.render(g, mouseX, mouseY, partialTick);
    }

    private void renderHeader(GuiGraphics g, String mod, int y, boolean hover) {
        g.fill(left, y + 1, right, y + ROW_H - 1, hover ? 0xFF3A3A3A : 0xFF2A2A2A);
        boolean open = expanded.contains(mod) || !search.getValue().isBlank();
        String arrow = open ? "▼ " : "▶ ";
        int total = byMod.get(mod).size();
        g.drawString(font, arrow + modNames.get(mod), left + 4, y + 6, 0xFFFFFF);
        String count = disabledCount(mod) + "/" + total + " désactivées";
        g.drawString(font, count, right - 90 - font.width(count), y + 6, 0xAAAAAA);
        boolean off = disabledMods.contains(mod);
        int bx = right - 82;
        g.fill(bx, y + 3, right - 4, y + ROW_H - 3, off ? 0xFFAA3333 : 0xFF33AA33);
        g.drawCenteredString(font, off ? "Mod désactivé" : "Mod activé", (bx + right - 4) / 2, y + 6, 0xFFFFFF);
    }

    private void renderRecipe(GuiGraphics g, String mod, Line l, int y, boolean hover) {
        if (hover) g.fill(left, y, right, y + ROW_H, 0x22FFFFFF);
        boolean modOff = disabledMods.contains(mod);
        boolean off = modOff || disabledRecipes.contains(l.id());
        // Case : cochée = recette autorisée.
        int cx = left + 14, cy = y + 5;
        g.fill(cx, cy, cx + 10, cy + 10, 0xFF888888);
        g.fill(cx + 1, cy + 1, cx + 9, cy + 9, 0xFF000000);
        if (!off) g.drawString(font, "✔", cx + 2, cy + 1, modOff ? 0x777777 : 0x55FF55);
        g.renderItem(l.icon(), left + 30, y + 2);
        int color = modOff ? 0x777777 : off ? 0xFF5555 : 0xFFFFFF;
        g.drawString(font, l.name(), left + 50, y + 6, color);
        String id = l.id().getPath();
        int maxId = right - 6 - (left + 54 + font.width(l.name()));
        if (maxId > 30) {
            g.drawString(font, font.plainSubstrByWidth(id, maxId), right - 4 - Math.min(font.width(id), maxId), y + 6, 0x666666);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        if (button != 0 || mx < left || mx >= right || my < TOP || my >= bottom) return false;
        int index = (int) ((my - TOP + scroll) / ROW_H);
        if (index < 0 || index >= rows.size()) return false;
        Row row = rows.get(index);
        if (row.line() == null) {
            if (mx >= right - 82) {
                ModNetwork.sendToServer(new TogglePacket(true, row.mod(), !disabledMods.contains(row.mod())));
            } else if (!expanded.remove(row.mod())) {
                expanded.add(row.mod());
            }
            rebuild();
        } else if (!disabledMods.contains(row.mod())) {
            ResourceLocation id = row.line().id();
            ModNetwork.sendToServer(new TogglePacket(false, id.toString(), !disabledRecipes.contains(id)));
        }
        playClick();
        return true;
    }

    private void playClick() {
        minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance
                .forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        scroll = Mth.clamp(scroll - delta * ROW_H * 2, 0, maxScroll());
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
