package dev.steelpact.tweaks.armorer;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Client-safe reflection bridge querying HBM's {@code SteelPactPresetBridge} for
 * exact merged material {@link ItemStack} icons and counts (base gun, edited gun
 * with attachment deltas, and unchanged SBW/VehiclePack vehicle recipes).
 */
@OnlyIn(Dist.CLIENT)
public final class HbmRecipeCostBridge {

    public static final int ROW_HEIGHT = 20;

    public record MaterialCost(ItemStack iconStack, int totalCount, int baseCount, int deltaCount, String name) {
    }

    private static volatile boolean initialized = false;
    private static volatile boolean available = false;
    private static Method getGunCostStacksMethod;
    private static Method getGunBaseCostStacksMethod;
    private static Method getVehicleCostStacksMethod;

    private static final Map<String, List<MaterialCost>> GUN_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, List<MaterialCost>> VEHICLE_CACHE = new ConcurrentHashMap<>();

    private HbmRecipeCostBridge() {
    }

    public static void clearCache() {
        GUN_CACHE.clear();
        VEHICLE_CACHE.clear();
    }

    private static void ensureInit() {
        if (initialized) return;
        synchronized (HbmRecipeCostBridge.class) {
            if (initialized) return;
            try {
                Class<?> cls = Class.forName("com.hbm.module.machine.SteelPactPresetBridge");
                getGunCostStacksMethod = cls.getMethod("getGunCostStacks", String.class, Map.class);
                getGunBaseCostStacksMethod = cls.getMethod("getGunBaseCostStacks", String.class);
                getVehicleCostStacksMethod = cls.getMethod("getVehicleCostStacks", String.class);
                available = true;
            } catch (Throwable t) {
                available = false;
            }
            initialized = true;
        }
    }

    public static List<MaterialCost> getCostsForEntry(BlueprintCatalogIndex.CatalogEntry entry) {
        if (entry == null || entry.id == null) {
            return List.of();
        }
        if (entry.isVehicle) {
            return getVehicleCosts(entry.id.toString());
        }
        return getGunCosts(entry.id.toString(), Collections.emptyMap());
    }

    @SuppressWarnings("unchecked")
    public static List<MaterialCost> getGunCosts(String gunId, @Nullable Map<String, String> attachments) {
        if (gunId == null || gunId.isBlank()) {
            return List.of();
        }
        ensureInit();
        if (!available) {
            return List.of();
        }

        Map<String, String> sortedAtts = new TreeMap<>();
        if (attachments != null) {
            for (Map.Entry<String, String> e : attachments.entrySet()) {
                if (e.getKey() != null && e.getValue() != null && !e.getValue().isBlank()) {
                    sortedAtts.put(e.getKey(), e.getValue());
                }
            }
        }
        String cacheKey = gunId + "|" + sortedAtts;
        List<MaterialCost> cached = GUN_CACHE.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        try {
            List<ItemStack> baseStacks = (List<ItemStack>) getGunBaseCostStacksMethod.invoke(null, gunId);
            List<ItemStack> totalStacks = (List<ItemStack>) getGunCostStacksMethod.invoke(null, gunId, sortedAtts);

            Map<Item, Integer> baseCounts = new LinkedHashMap<>();
            if (baseStacks != null) {
                for (ItemStack st : baseStacks) {
                    if (st != null && !st.isEmpty()) {
                        baseCounts.merge(st.getItem(), st.getCount(), Integer::sum);
                    }
                }
            }

            List<MaterialCost> result = new ArrayList<>();
            if (totalStacks != null) {
                for (ItemStack st : totalStacks) {
                    if (st == null || st.isEmpty()) continue;
                    int total = st.getCount();
                    int base = baseCounts.getOrDefault(st.getItem(), 0);
                    int delta = Math.max(0, total - base);
                    ItemStack icon = st.copy();
                    icon.setCount(1);
                    String name = icon.getHoverName().getString();
                    result.add(new MaterialCost(icon, total, base, delta, name));
                }
            }
            List<MaterialCost> immutable = List.copyOf(result);
            if (!immutable.isEmpty()) {
                GUN_CACHE.put(cacheKey, immutable);
            }
            return immutable;
        } catch (Throwable t) {
            return List.of();
        }
    }

    @SuppressWarnings("unchecked")
    public static List<MaterialCost> getVehicleCosts(String vehicleId) {
        if (vehicleId == null || vehicleId.isBlank()) {
            return List.of();
        }
        ensureInit();
        if (!available) {
            return List.of();
        }
        List<MaterialCost> cached = VEHICLE_CACHE.get(vehicleId);
        if (cached != null) {
            return cached;
        }
        try {
            List<ItemStack> stacks = (List<ItemStack>) getVehicleCostStacksMethod.invoke(null, vehicleId);
            List<MaterialCost> result = new ArrayList<>();
            if (stacks != null) {
                for (ItemStack st : stacks) {
                    if (st == null || st.isEmpty()) continue;
                    int total = st.getCount();
                    ItemStack icon = st.copy();
                    icon.setCount(1);
                    String name = icon.getHoverName().getString();
                    result.add(new MaterialCost(icon, total, total, 0, name));
                }
            }
            List<MaterialCost> immutable = List.copyOf(result);
            if (!immutable.isEmpty()) {
                VEHICLE_CACHE.put(vehicleId, immutable);
            }
            return immutable;
        } catch (Throwable t) {
            return List.of();
        }
    }

    public static int maxScrollRow(int itemCount, int cols, int boxHeight) {
        if (itemCount <= 0 || cols <= 0) return 0;
        int totalRows = (itemCount + cols - 1) / cols;
        int visibleRows = Math.max(1, boxHeight / ROW_HEIGHT);
        return Math.max(0, totalRows - visibleRows);
    }

    /**
     * Renders a scrollable grid of real item icons + quantities inside the given box.
     * Returns the hovered {@link MaterialCost}, or {@code null} if none is hovered.
     */
    @Nullable
    public static MaterialCost renderMaterialGrid(GuiGraphics gg,
                                                  Font font,
                                                  List<MaterialCost> costs,
                                                  int x, int y, int w, int h,
                                                  int cols,
                                                  int scrollRow,
                                                  boolean showDeltas,
                                                  int mouseX, int mouseY) {
        if (costs == null || costs.isEmpty() || cols <= 0 || w <= 0 || h <= 0) {
            return null;
        }
        int cellW = Math.max(40, w / cols);
        boolean insideBox = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        MaterialCost hovered = null;

        gg.enableScissor(x, y, x + w, y + h);
        try {
            int startIndex = Math.max(0, scrollRow) * cols;
            for (int i = startIndex; i < costs.size(); i++) {
                int rel = i - startIndex;
                int row = rel / cols;
                int col = rel % cols;
                int cy = y + row * ROW_HEIGHT;
                if (cy >= y + h) break;
                int cx = x + col * cellW;

                MaterialCost cost = costs.get(i);
                if (insideBox && mouseX >= cx && mouseX < cx + cellW && mouseY >= cy && mouseY < cy + ROW_HEIGHT) {
                    gg.fill(cx + 1, cy + 1, Math.min(x + w - 1, cx + cellW - 1), cy + ROW_HEIGHT - 1, 0x552D3748);
                    hovered = cost;
                }

                gg.renderItem(cost.iconStack(), cx + 2, cy + 2);

                int tx = cx + 20;
                int ty = cy + 6;
                String qty = "x" + cost.totalCount();
                gg.drawString(font, qty, tx, ty, 0xFFE2E8F0, false);

                if (showDeltas && cost.deltaCount() > 0) {
                    String deltaStr = "(+" + cost.deltaCount() + ")";
                    int dx = tx + font.width(qty) + 2;
                    if (dx + font.width(deltaStr) <= cx + cellW - 2) {
                        gg.drawString(font, deltaStr, dx, ty, 0xFF68D391, false);
                    }
                }
            }
        } finally {
            gg.disableScissor();
        }
        return hovered;
    }
}
