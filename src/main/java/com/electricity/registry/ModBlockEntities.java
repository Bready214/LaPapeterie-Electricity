package com.electricity.registry;

import com.electricity.ElectricityMod;
import com.electricity.block.*;
import com.electricity.create.DynamoBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ElectricityMod.MODID);

    @SuppressWarnings("DataFlowIssue")
    public static final RegistryObject<BlockEntityType<CableBlockEntity>> CABLE = BLOCK_ENTITIES.register("cable",
            () -> BlockEntityType.Builder.of(CableBlockEntity::new,
                    ModBlocks.LOW_VOLTAGE_CABLE.get(), ModBlocks.MEDIUM_VOLTAGE_CABLE.get(),
                    ModBlocks.THIN_LOW_VOLTAGE_CABLE.get(), ModBlocks.THIN_MEDIUM_VOLTAGE_CABLE.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final RegistryObject<BlockEntityType<FuelGeneratorBlockEntity>> FUEL_GENERATOR_50V = BLOCK_ENTITIES.register("fuel_generator_50v",
            () -> BlockEntityType.Builder.of((p, s) -> new FuelGeneratorBlockEntity(p, s, false), ModBlocks.FUEL_GENERATOR_50V.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final RegistryObject<BlockEntityType<FuelGeneratorBlockEntity>> FUEL_GENERATOR_200V = BLOCK_ENTITIES.register("fuel_generator_200v",
            () -> BlockEntityType.Builder.of((p, s) -> new FuelGeneratorBlockEntity(p, s, true), ModBlocks.FUEL_GENERATOR_200V.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final RegistryObject<BlockEntityType<BatteryBlockEntity>> BATTERY = BLOCK_ENTITIES.register("battery",
            () -> BlockEntityType.Builder.of(BatteryBlockEntity::new, ModBlocks.BATTERY.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final RegistryObject<BlockEntityType<SolarPanelBlockEntity>> SOLAR_PANEL = BLOCK_ENTITIES.register("solar_panel",
            () -> BlockEntityType.Builder.of(SolarPanelBlockEntity::new, ModBlocks.SOLAR_PANEL.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final RegistryObject<BlockEntityType<ElectricFurnaceBlockEntity>> ELECTRIC_FURNACE = BLOCK_ENTITIES.register("electric_furnace",
            () -> BlockEntityType.Builder.of(ElectricFurnaceBlockEntity::new, ModBlocks.ELECTRIC_FURNACE.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final RegistryObject<BlockEntityType<DynamoBlockEntity>> DYNAMO = BLOCK_ENTITIES.register("dynamo",
            () -> BlockEntityType.Builder.<DynamoBlockEntity>of((p, s) -> new DynamoBlockEntity(ModBlockEntities.DYNAMO.get(), p, s),
                    ModBlocks.DYNAMO_50V.get(), ModBlocks.DYNAMO_200V.get()).build(null));

    private ModBlockEntities() { }
}
