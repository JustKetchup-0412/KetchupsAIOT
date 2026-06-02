package com.justketchup.ketchupsaiot;

import com.justketchup.ketchupsaiot.item.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(KetchupsAIOT.MOD_ID)
public class KetchupsAIOT {
    public static final String MOD_ID = "ketchupsaiot";

    public KetchupsAIOT() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModItems.registerToBus(modEventBus);
        ModCreativeTabs.registerToBus(modEventBus);
    }
}
