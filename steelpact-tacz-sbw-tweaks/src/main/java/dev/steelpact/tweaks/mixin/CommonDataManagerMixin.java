package dev.steelpact.tweaks.mixin;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.tacz.guns.resource.manager.CommonDataManager;
import com.tacz.guns.resource.network.DataType;
import dev.steelpact.tweaks.GunDebloatManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

/**
 * Strips removed duplicate guns from CommonDataManager BEFORE dataMap and networkCache
 * are built (so they never register on server, client, creative tabs, or smithing tables),
 * and rewrites Gun Smith Table block tab icons that pointed to removed default guns.
 */
@Mixin(value = CommonDataManager.class, remap = false)
public abstract class CommonDataManagerMixin {
    @Unique
    private static final Logger SP_LOGGER = LoggerFactory.getLogger(CommonDataManagerMixin.class);

    @Shadow
    @Final
    private DataType type;

    @Inject(
        method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
        at = @At("HEAD")
    )
    private void steelpact$filterRemovedGunsAndRemapIcons(
        Map<ResourceLocation, JsonElement> dataMap,
        ResourceManager resourceManager,
        ProfilerFiller profiler,
        CallbackInfo ci
    ) {
        if (dataMap == null || dataMap.isEmpty()) {
            return;
        }
        if (this.type == DataType.GUN_INDEX) {
            int before = dataMap.size();
            dataMap.keySet().removeIf(GunDebloatManager::isRemovedGun);
            int removed = before - dataMap.size();
            if (removed > 0) {
                SP_LOGGER.info("[SteelPact Tweaks] Filtered {} duplicate guns before GUN_INDEX load/sync", removed);
            }
        } else if (this.type == DataType.BLOCK_DATA) {
            for (JsonElement element : dataMap.values()) {
                steelpact$rewriteTabIcons(element);
            }
        }
    }

    @Unique
    private static void steelpact$rewriteTabIcons(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return;
        }
        if (element.isJsonObject()) {
            JsonObject obj = element.getAsJsonObject();
            if (obj.has("GunId") && obj.get("GunId").isJsonPrimitive()) {
                String current = obj.get("GunId").getAsString();
                String mapped = GunDebloatManager.remapTabIcon(current);
                if (mapped != null) {
                    obj.addProperty("GunId", mapped);
                }
            }
            for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
                steelpact$rewriteTabIcons(entry.getValue());
            }
        } else if (element.isJsonArray()) {
            JsonArray arr = element.getAsJsonArray();
            for (JsonElement child : arr) {
                steelpact$rewriteTabIcons(child);
            }
        }
    }
}
