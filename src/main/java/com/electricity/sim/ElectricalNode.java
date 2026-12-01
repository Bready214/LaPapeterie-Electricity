package com.electricity.sim;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * Un élément du réseau électrique (câble, générateur, batterie, machine).
 * Chaque appareil est un dipôle de Thévenin : une source de tension {@link #sourceVoltage()}
 * en série avec une résistance interne 1/{@link #conductance()}. Une charge pure a une source de 0 V.
 */
public interface ElectricalNode {
    BlockPos nodePos();

    boolean isNodeRemoved();

    /** Ce côté accepte-t-il une connexion électrique ? */
    default boolean connects(Direction side) { return true; }

    /** Tension de la source interne (V). */
    double sourceVoltage();

    /** Conductance interne (S = 1/ohm). 0 = hors circuit (câbles, appareils à l'arrêt). */
    double conductance();

    /** Peut fournir du courant au réseau. */
    default boolean canSource() { return true; }

    /** Peut absorber du courant du réseau. */
    default boolean canSink() { return true; }

    /**
     * Appelé à chaque tick après la résolution du circuit.
     * @param voltage tension du réseau (V)
     * @param current courant fourni par cet appareil au réseau (A), négatif s'il consomme
     * @param networkCurrent courant total circulant dans le réseau (A)
     */
    void onSolved(double voltage, double current, double networkCurrent, double dt, NetworkManager manager);
}
