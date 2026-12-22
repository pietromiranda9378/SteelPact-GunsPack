package dev.steelpact.tweaks.armorer;

import dev.steelpact.tweaks.SteelPactTweaksMod;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * When HBM SteelPact Edition is loaded, removes TaCZ gun_smith_table crafting recipes
 * from the RecipeManager so weapons, ammo, and attachments are produced solely in
 * HBM's Assembly Machine (while tacz:gun_smith_table serves as the 3D Armorer Workbench).
 */
@Mod.EventBusSubscriber(modid = SteelPactTweaksMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class TaczRecipeBlocker {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaczRecipeBlocker.class);

    private TaczRecipeBlocker() {
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ModList.get().isLoaded("hbm")) {
            return;
        }
        MinecraftServer server = event.getServer();
        RecipeManager manager = server.getRecipeManager();
        try {
            Field recipesField = findField(RecipeManager.class, "recipes", "f_44007_");
            Field byNameField = findField(RecipeManager.class, "byName", "f_199900_");
            if (recipesField == null || byNameField == null) {
                return;
            }
            recipesField.setAccessible(true);
            byNameField.setAccessible(true);

            @SuppressWarnings("unchecked")
            Map<RecipeType<?>, Map<ResourceLocation, Recipe<?>>> oldRecipes =
                (Map<RecipeType<?>, Map<ResourceLocation, Recipe<?>>>) recipesField.get(manager);
            @SuppressWarnings("unchecked")
            Map<ResourceLocation, Recipe<?>> oldByName =
                (Map<ResourceLocation, Recipe<?>>) byNameField.get(manager);

            int removed = 0;
            Map<RecipeType<?>, Map<ResourceLocation, Recipe<?>>> newRecipes = new HashMap<>();
            Map<ResourceLocation, Recipe<?>> newByName = new HashMap<>(oldByName);

            for (Map.Entry<RecipeType<?>, Map<ResourceLocation, Recipe<?>>> e : oldRecipes.entrySet()) {
                RecipeType<?> type = e.getKey();
                if (String.valueOf(type).contains("gun_smith_table")) {
                    removed += e.getValue().size();
                    for (ResourceLocation id : e.getValue().keySet()) {
                        newByName.remove(id);
                    }
                } else {
                    newRecipes.put(type, e.getValue());
                }
            }

            if (removed > 0) {
                recipesField.set(manager, newRecipes);
                byNameField.set(manager, newByName);
                LOGGER.info("[SteelPact] Disabled {} TaCZ gun_smith_table crafting recipes (migrated to HBM Assembly Machine).", removed);
            }
        } catch (Throwable t) {
            LOGGER.warn("[SteelPact] Could not filter TaCZ gun_smith_table recipes", t);
        }
    }

    private static Field findField(Class<?> cls, String... names) {
        for (String n : names) {
            try {
                return cls.getDeclaredField(n);
            } catch (NoSuchFieldException ignored) {
            }
        }
        return null;
    }
}
