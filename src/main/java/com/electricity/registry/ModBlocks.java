package com.electricity.registry;

import com.electricity.ElectricityMod;
import com.electricity.block.*;
import com.electricity.create.DynamoBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ElectricityMod.MODID);

    private static BlockBehaviour.Properties cable() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.3f).sound(SoundType.WOOL)
                .noOcclusion().pushReaction(PushReaction.DESTROY);
    }

    private static BlockBehaviour.Properties machine() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5f, 6f).sound(SoundType.METAL)
                .requiresCorrectToolForDrops().noOcclusion()
                .lightLevel(s -> s.hasProperty(MachineBlock.LIT) && s.getValue(MachineBlock.LIT) ? 7 : 0);
    }

    private static final VoxelShape FULL = Block.box(0, 0, 0, 16, 16, 16);

    public static final RegistryObject<CableBlock> LOW_VOLTAGE_CABLE = BLOCKS.register("low_voltage_cable",
            () -> new CableBlock(CableTier.LOW_VOLTAGE, cable()));
    public static final RegistryObject<CableBlock> MEDIUM_VOLTAGE_CABLE = BLOCKS.register("medium_voltage_cable",
            () -> new CableBlock(CableTier.MEDIUM_VOLTAGE, cable()));

    public static final RegistryObject<ThinCableBlock> THIN_LOW_VOLTAGE_CABLE = BLOCKS.register("thin_low_voltage_cable",
            () -> new ThinCableBlock(CableTier.THIN_LOW_VOLTAGE, cable().noCollission()));
    public static final RegistryObject<ThinCableBlock> THIN_MEDIUM_VOLTAGE_CABLE = BLOCKS.register("thin_medium_voltage_cable",
            () -> new ThinCableBlock(CableTier.THIN_MEDIUM_VOLTAGE, cable().noCollission()));

    private static BlockBehaviour.Properties dynamo() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5f, 6f).sound(SoundType.METAL)
                .requiresCorrectToolForDrops().noOcclusion();
    }
    public static final RegistryObject<DynamoBlock> DYNAMO_50V = BLOCKS.register("dynamo_50v", () -> new DynamoBlock(dynamo(), 50));
    public static final RegistryObject<DynamoBlock> DYNAMO_200V = BLOCKS.register("dynamo_200v", () -> new DynamoBlock(dynamo(), 200));

    public static final RegistryObject<MachineBlock> FUEL_GENERATOR_50V = BLOCKS.register("fuel_generator_50v",
            () -> new MachineBlock(machine(), (p, s) -> new FuelGeneratorBlockEntity(p, s, false), FULL));
    public static final RegistryObject<MachineBlock> FUEL_GENERATOR_200V = BLOCKS.register("fuel_generator_200v",
            () -> new MachineBlock(machine(), (p, s) -> new FuelGeneratorBlockEntity(p, s, true), FULL));
    public static final RegistryObject<MachineBlock> BATTERY = BLOCKS.register("battery",
            () -> new MachineBlock(machine(), BatteryBlockEntity::new, FULL));
    public static final RegistryObject<MachineBlock> SOLAR_PANEL = BLOCKS.register("solar_panel",
            () -> new MachineBlock(machine(), SolarPanelBlockEntity::new, Block.box(0, 0, 0, 16, 8, 16)));
    public static final RegistryObject<MachineBlock> ELECTRIC_FURNACE = BLOCKS.register("electric_furnace",
            () -> new MachineBlock(machine(), ElectricFurnaceBlockEntity::new, FULL));

    private ModBlocks() { }
}
