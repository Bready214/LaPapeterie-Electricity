package com.electricity.registry;

import com.electricity.ElectricityMod;
import com.electricity.item.MultimeterItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import com.electricity.menu.MachineMenu;

import java.util.List;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ElectricityMod.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ElectricityMod.MODID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, ElectricityMod.MODID);

    public static final RegistryObject<Item> LOW_VOLTAGE_CABLE = ITEMS.register("low_voltage_cable", () -> new BlockItem(ModBlocks.LOW_VOLTAGE_CABLE.get(), new Item.Properties()));
    public static final RegistryObject<Item> MEDIUM_VOLTAGE_CABLE = ITEMS.register("medium_voltage_cable", () -> new BlockItem(ModBlocks.MEDIUM_VOLTAGE_CABLE.get(), new Item.Properties()));
    public static final RegistryObject<Item> THIN_LOW_VOLTAGE_CABLE = ITEMS.register("thin_low_voltage_cable", () -> new BlockItem(ModBlocks.THIN_LOW_VOLTAGE_CABLE.get(), new Item.Properties()));
    public static final RegistryObject<Item> THIN_MEDIUM_VOLTAGE_CABLE = ITEMS.register("thin_medium_voltage_cable", () -> new BlockItem(ModBlocks.THIN_MEDIUM_VOLTAGE_CABLE.get(), new Item.Properties()));
    public static final RegistryObject<Item> DYNAMO_50V = ITEMS.register("dynamo_50v", () -> new BlockItem(ModBlocks.DYNAMO_50V.get(), new Item.Properties()));
    public static final RegistryObject<Item> DYNAMO_200V = ITEMS.register("dynamo_200v", () -> new BlockItem(ModBlocks.DYNAMO_200V.get(), new Item.Properties()));
    public static final RegistryObject<Item> FUEL_GENERATOR_50V = ITEMS.register("fuel_generator_50v", () -> new BlockItem(ModBlocks.FUEL_GENERATOR_50V.get(), new Item.Properties()));
    public static final RegistryObject<Item> FUEL_GENERATOR_200V = ITEMS.register("fuel_generator_200v", () -> new BlockItem(ModBlocks.FUEL_GENERATOR_200V.get(), new Item.Properties()));
    public static final RegistryObject<Item> BATTERY = ITEMS.register("battery", () -> new BlockItem(ModBlocks.BATTERY.get(), new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> SOLAR_PANEL = ITEMS.register("solar_panel", () -> new BlockItem(ModBlocks.SOLAR_PANEL.get(), new Item.Properties()));
    public static final RegistryObject<Item> ELECTRIC_FURNACE = ITEMS.register("electric_furnace", () -> new BlockItem(ModBlocks.ELECTRIC_FURNACE.get(), new Item.Properties()));
    public static final RegistryObject<Item> MULTIMETER = ITEMS.register("multimeter", () -> new MultimeterItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<MenuType<MachineMenu>> MACHINE_MENU = MENUS.register("machine",
            () -> IForgeMenuType.create(MachineMenu::new));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.electricity"))
            .icon(() -> new ItemStack(FUEL_GENERATOR_50V.get()))
            .displayItems((params, out) -> {
                for (RegistryObject<Item> i : List.of(THIN_LOW_VOLTAGE_CABLE, THIN_MEDIUM_VOLTAGE_CABLE, LOW_VOLTAGE_CABLE, MEDIUM_VOLTAGE_CABLE, DYNAMO_50V, DYNAMO_200V, FUEL_GENERATOR_50V, FUEL_GENERATOR_200V,
                        SOLAR_PANEL, BATTERY, ELECTRIC_FURNACE, MULTIMETER)) out.accept(i.get());
            }).build());

    private ModItems() { }
}
