package com.electricity;

import com.electricity.client.MachineScreen;
import com.electricity.registry.ModBlockEntities;
import com.electricity.registry.ModBlocks;
import com.electricity.registry.ModItems;
import com.electricity.sim.NetworkManager;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(ElectricityMod.MODID)
public class ElectricityMod {
    public static final String MODID = "electricity";

    public ElectricityMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModItems.TABS.register(bus);
        ModItems.MENUS.register(bus);
        ModBlockEntities.BLOCK_ENTITIES.register(bus);
        bus.addListener((net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent e) -> e.enqueueWork(com.electricity.create.CreateCompat::commonSetup));
        if (FMLEnvironment.dist == Dist.CLIENT) {
            bus.addListener(this::clientSetup);
            bus.addListener(com.electricity.create.CreateCompat::registerRenderers);
        }

        MinecraftForge.EVENT_BUS.addListener(this::onLevelTick);
        MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> NetworkManager.clearAll());
    }

    private void clientSetup(FMLClientSetupEvent e) {
        e.enqueueWork(() -> MenuScreens.register(ModItems.MACHINE_MENU.get(), MachineScreen::new));
        com.electricity.create.CreateCompat.clientSetup();
    }

    private void onLevelTick(TickEvent.LevelTickEvent e) {
        if (e.phase == TickEvent.Phase.END && e.level instanceof ServerLevel sl) NetworkManager.tickLevel(sl);
    }
}
