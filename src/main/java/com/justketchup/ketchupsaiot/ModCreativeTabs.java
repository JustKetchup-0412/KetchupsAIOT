package com.justketchup.ketchupsaiot;

import com.justketchup.ketchupsaiot.item.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, KetchupsAIOT.MOD_ID);

    public static final RegistryObject<CreativeModeTab> AIOT_TAB = CREATIVE_MODE_TABS.register("aiot_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.ketchupsaiot.aiot_tab"))
                    .icon(() -> ModItems.DIAMOND_AIOT.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.WOODEN_AIOT.get());
                        output.accept(ModItems.STONE_AIOT.get());
                        output.accept(ModItems.IRON_AIOT.get());
                        output.accept(ModItems.GOLDEN_AIOT.get());
                        output.accept(ModItems.DIAMOND_AIOT.get());
                        output.accept(ModItems.NETHERITE_AIOT.get());
                    })
                    .build());

    public static void registerToBus(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
