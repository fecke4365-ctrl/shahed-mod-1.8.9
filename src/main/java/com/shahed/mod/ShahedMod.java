package com.shahed.mod;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = ShahedMod.MODID, name = ShahedMod.NAME, version = ShahedMod.VERSION)
public class ShahedMod {
    public static final String MODID = "shahed";
    public static final String NAME = "Shahed BedWars";
    public static final String VERSION = "1.0";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new ShahedEventHandler());
    }
}
