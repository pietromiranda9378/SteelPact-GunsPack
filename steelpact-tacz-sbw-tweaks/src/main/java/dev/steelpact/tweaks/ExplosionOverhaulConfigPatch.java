package dev.steelpact.tweaks;

import com.electronwill.nightconfig.core.Config;
import net.minecraftforge.common.ForgeConfigSpec;

import java.lang.reflect.Field;
import java.util.function.Supplier;

public final class ExplosionOverhaulConfigPatch {
    private static final Field BUILDER_STORAGE_FIELD;
    private static final Field VALUE_SPEC_DEFAULT_FIELD;
    private static final Field CONFIG_VALUE_DEFAULT_FIELD;

    static {
        try {
            BUILDER_STORAGE_FIELD = ForgeConfigSpec.Builder.class.getDeclaredField("storage");
            BUILDER_STORAGE_FIELD.setAccessible(true);

            VALUE_SPEC_DEFAULT_FIELD = ForgeConfigSpec.ValueSpec.class.getDeclaredField("supplier");
            VALUE_SPEC_DEFAULT_FIELD.setAccessible(true);

            CONFIG_VALUE_DEFAULT_FIELD = ForgeConfigSpec.ConfigValue.class.getDeclaredField("defaultSupplier");
            CONFIG_VALUE_DEFAULT_FIELD.setAccessible(true);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to initialize ExplosionOverhaulConfigPatch reflection", e);
        }
    }

    public static <T> void overrideDefault(ForgeConfigSpec.Builder builder, ForgeConfigSpec.ConfigValue<T> value, T newDefault) {
        if (builder == null || value == null) return;
        try {
            Supplier<T> supplier = () -> newDefault;
            CONFIG_VALUE_DEFAULT_FIELD.set(value, supplier);

            Config storage = (Config) BUILDER_STORAGE_FIELD.get(builder);
            Object spec = storage.get(value.getPath());
            if (spec instanceof ForgeConfigSpec.ValueSpec valueSpec) {
                VALUE_SPEC_DEFAULT_FIELD.set(valueSpec, supplier);
            }
        } catch (Exception ignored) {
        }
    }

    private ExplosionOverhaulConfigPatch() {}
}
