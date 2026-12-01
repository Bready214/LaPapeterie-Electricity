package com.electricity.block;

/** Calibres de câble, inspirés d'Electrical Age. Plus la tension est haute, plus le câble est épais. */
public enum CableTier {
    LOW_VOLTAGE("low_voltage_cable", 50, 20, 3),
    MEDIUM_VOLTAGE("medium_voltage_cable", 200, 20, 4),
    /** Câbles fins à poser sur sols, murs et plafonds. */
    THIN_LOW_VOLTAGE("thin_low_voltage_cable", 50, 15, 1),
    THIN_MEDIUM_VOLTAGE("thin_medium_voltage_cable", 200, 15, 1.5);

    public final String id;
    /** Tension nominale de l'isolant (V). Au-delà de 130 %, l'isolant claque. */
    public final double nominalVoltage;
    /** Courant maximal (A) avant échauffement. */
    public final double maxCurrent;
    /** Demi-épaisseur en pixels. */
    public final double radius;

    CableTier(String id, double nominalVoltage, double maxCurrent, double radius) {
        this.id = id;
        this.nominalVoltage = nominalVoltage;
        this.maxCurrent = maxCurrent;
        this.radius = radius;
    }

    /** Implémenté par les blocs de câble. */
    public interface Holder {
        CableTier tier();
    }
}
