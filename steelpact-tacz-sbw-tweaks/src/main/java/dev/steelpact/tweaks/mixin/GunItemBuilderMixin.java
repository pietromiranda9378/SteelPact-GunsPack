package dev.steelpact.tweaks.mixin;

import com.tacz.guns.api.item.builder.GunItemBuilder;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = GunItemBuilder.class, remap = false)
public class GunItemBuilderMixin {

    @ModifyVariable(method = "setId(Lnet/minecraft/resources/ResourceLocation;)Lcom/tacz/guns/api/item/builder/GunItemBuilder;", at = @At("HEAD"), argsOnly = true)
    private ResourceLocation sbwWtAim$remapRemovedTabIcons(ResourceLocation id) {
        if (id == null || !"tacz".equals(id.getNamespace())) {
            return id;
        }
        return switch (id.getPath()) {
            case "m249" -> new ResourceLocation("rfp", "m249_t");
            case "hk_mp5a5" -> new ResourceLocation("eft", "mp5");
            case "ak47" -> new ResourceLocation("daffas_arsenal", "ak47");
            case "ai_awp" -> new ResourceLocation("maxstuff", "ai_awp");
            case "glock_17" -> new ResourceLocation("eft", "mp443");
            case "db_short" -> new ResourceLocation("suffuse", "spas12");
            default -> id;
        };
    }
}
