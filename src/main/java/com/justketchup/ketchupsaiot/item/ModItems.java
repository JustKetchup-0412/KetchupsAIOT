package com.justketchup.ketchupsaiot.item;

import com.justketchup.ketchupsaiot.KetchupsAIOT;
import net.minecraft.world.item.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, KetchupsAIOT.MOD_ID);

    public static final RegistryObject<Item> WOODEN_AIOT = ITEMS.register("wooden_aiot",
            () -> new AiotItem(Tiers.WOOD, 147, 4.0F, -2.0F, new Item.Properties()));

    public static final RegistryObject<Item> STONE_AIOT = ITEMS.register("stone_aiot",
            () -> new AiotItem(Tiers.STONE, 327, 5.0F, -2.0F, new Item.Properties()));

    public static final RegistryObject<Item> IRON_AIOT = ITEMS.register("iron_aiot",
            () -> new AiotItem(Tiers.IRON, 625, 6.0F, -2.0F, new Item.Properties()));

    public static final RegistryObject<Item> GOLDEN_AIOT = ITEMS.register("golden_aiot",
            () -> new AiotItem(Tiers.GOLD, 80, 4.0F, -2.0F, new Item.Properties()));

    public static final RegistryObject<Item> DIAMOND_AIOT = ITEMS.register("diamond_aiot",
            () -> new AiotItem(Tiers.DIAMOND, 3902, 7.0F, -2.0F, new Item.Properties()));

    public static final RegistryObject<Item> NETHERITE_AIOT = ITEMS.register("netherite_aiot",
            () -> new AiotItem(Tiers.NETHERITE, 5077, 8.0F, -2.0F, new Item.Properties().fireResistant()));

    public static void registerToBus(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
