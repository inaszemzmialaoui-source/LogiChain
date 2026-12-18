package com.logichain.dao;

import java.util.Map;
import java.util.Set;

/** Requêtes de portée des données (tables lot, evenement_trace de la partie A ; livraison de la partie B). */
public interface PorteeRepository {

    /**
     * Lots pris en charge par ce transporteur (il a enregistré au moins un événement dessus),
     * plus, si demandé, les lots à l'état FABRIQUE qu'il peut prendre en charge.
     */
    Set<Long> lotsDuTransporteur(Long acteurId, boolean inclureLotsAPrendreEnCharge);

    /** Lots livrés à ce client (table livraison de la partie B). */
    Set<Long> lotsDuClient(Long acteurId);

    /** Nombre de lots par état courant, pour l'ensemble d'identifiants fourni. */
    Map<String, Long> compterParEtat(Set<Long> idsLots);
}
