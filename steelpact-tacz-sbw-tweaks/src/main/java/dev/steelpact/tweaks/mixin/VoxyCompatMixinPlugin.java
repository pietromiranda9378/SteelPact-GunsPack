package dev.steelpact.tweaks.mixin;

import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Only applies Neo-Voxy compatibility mixins when Neo-Voxy ("voxy") is installed.
 */
public final class VoxyCompatMixinPlugin implements IMixinConfigPlugin {

    private boolean voxyLoaded;

    @Override
    public void onLoad(String mixinPackage) {
        try {
            voxyLoaded = LoadingModList.get() != null
                && LoadingModList.get().getModFileById("voxy") != null;
        } catch (Throwable t) {
            voxyLoaded = false;
        }
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return voxyLoaded;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
