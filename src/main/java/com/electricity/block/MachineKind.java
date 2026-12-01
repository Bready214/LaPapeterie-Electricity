package com.electricity.block;

public enum MachineKind {
    FUEL_GENERATOR_50V(50, 1),
    FUEL_GENERATOR_200V(200, 1),
    BATTERY(50, 0),
    SOLAR_PANEL(50, 0),
    ELECTRIC_FURNACE(50, 2);

    public final double nominalVoltage;
    public final int slots;

    MachineKind(double nominalVoltage, int slots) {
        this.nominalVoltage = nominalVoltage;
        this.slots = slots;
    }

    public boolean isGenerator() { return this == FUEL_GENERATOR_50V || this == FUEL_GENERATOR_200V; }
}
