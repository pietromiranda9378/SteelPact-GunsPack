package dev.steelpact.tweaks.armor;

import dev.steelpact.tweaks.SteelPactTweaksMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class SteelPactItems {
    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, SteelPactTweaksMod.MOD_ID);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SteelPactTweaksMod.MOD_ID);

    public static final RegistryObject<BallisticPlateItem> PLATE_NIJ_1 =
        ITEMS.register(BallisticPlateTier.NIJ_1.itemId, () -> new BallisticPlateItem(BallisticPlateTier.NIJ_1));
    public static final RegistryObject<BallisticPlateItem> PLATE_NIJ_2A =
        ITEMS.register(BallisticPlateTier.NIJ_2A.itemId, () -> new BallisticPlateItem(BallisticPlateTier.NIJ_2A));
    public static final RegistryObject<BallisticPlateItem> PLATE_NIJ_2 =
        ITEMS.register(BallisticPlateTier.NIJ_2.itemId, () -> new BallisticPlateItem(BallisticPlateTier.NIJ_2));
    public static final RegistryObject<BallisticPlateItem> PLATE_NIJ_3A =
        ITEMS.register(BallisticPlateTier.NIJ_3A.itemId, () -> new BallisticPlateItem(BallisticPlateTier.NIJ_3A));
    public static final RegistryObject<BallisticPlateItem> PLATE_NIJ_3 =
        ITEMS.register(BallisticPlateTier.NIJ_3.itemId, () -> new BallisticPlateItem(BallisticPlateTier.NIJ_3));
    public static final RegistryObject<BallisticPlateItem> PLATE_NIJ_4 =
        ITEMS.register(BallisticPlateTier.NIJ_4.itemId, () -> new BallisticPlateItem(BallisticPlateTier.NIJ_4));

    public static final RegistryObject<dev.steelpact.tweaks.armorer.PresetBlueprintItem> PRESET_BLUEPRINT =
        ITEMS.register("preset_blueprint", dev.steelpact.tweaks.armorer.PresetBlueprintItem::new);

    public static final RegistryObject<dev.steelpact.tweaks.manual.FieldManualItem> FIELD_MANUAL =
        ITEMS.register("field_manual", dev.steelpact.tweaks.manual.FieldManualItem::new);

    public static final RegistryObject<CreativeModeTab> BALLISTIC_PLATES_TAB =
        CREATIVE_TABS.register("ballistic_plates", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.steelpact_tweaks.ballistic_plates"))
            .icon(() -> new ItemStack(PLATE_NIJ_4.get()))
            .displayItems((params, output) -> {
                output.accept(FIELD_MANUAL.get());
                output.accept(PLATE_NIJ_1.get());
                output.accept(PLATE_NIJ_2A.get());
                output.accept(PLATE_NIJ_2.get());
                output.accept(PLATE_NIJ_3A.get());
                output.accept(PLATE_NIJ_3.get());
                output.accept(PLATE_NIJ_4.get());
                output.accept(PRESET_BLUEPRINT.get());
            })
            .build());

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        CREATIVE_TABS.register(modBus);
    }

    private SteelPactItems() {}
}
