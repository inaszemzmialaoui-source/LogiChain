package com.logichain.testutil;

import com.logichain.dao.PorteeRepository;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Modèle en mémoire de la base : événements (acteur -> lots qu'il a manipulés), état de chaque lot
 * et livraisons (client -> lots). Reproduit la sémantique des requêtes SQL de PorteeRepositoryJpa.
 */
public class PorteeRepositoryMemoire implements PorteeRepository {

    public final Map<Long, String> etatDesLots = new HashMap<>();
    public final Map<Long, Set<Long>> lotsParTransporteur = new HashMap<>();
    public final Map<Long, Set<Long>> lotsParClient = new HashMap<>();
    public boolean echecLecture;

    public PorteeRepositoryMemoire lot(long id, String etat) { etatDesLots.put(id, etat); return this; }

    public PorteeRepositoryMemoire evenement(long transporteurId, long lotId) {
        lotsParTransporteur.computeIfAbsent(transporteurId, k -> new HashSet<>()).add(lotId);
        return this;
    }

    public PorteeRepositoryMemoire livraison(long clientId, long lotId) {
        lotsParClient.computeIfAbsent(clientId, k -> new HashSet<>()).add(lotId);
        return this;
    }

    @Override
    public Set<Long> lotsDuTransporteur(Long acteurId, boolean inclureLotsAPrendreEnCharge) {
        if (echecLecture) throw new IllegalStateException("base indisponible");
        Set<Long> res = new HashSet<>(lotsParTransporteur.getOrDefault(acteurId, Set.of()));
        if (inclureLotsAPrendreEnCharge) {
            etatDesLots.forEach((id, etat) -> { if ("FABRIQUE".equals(etat)) res.add(id); });
        }
        return res;
    }

    @Override
    public Set<Long> lotsDuClient(Long acteurId) {
        if (echecLecture) throw new IllegalStateException("base indisponible");
        return new HashSet<>(lotsParClient.getOrDefault(acteurId, Set.of()));
    }

    @Override
    public Map<String, Long> compterParEtat(Set<Long> ids) {
        Map<String, Long> res = new HashMap<>();
        for (Long id : ids) {
            String etat = etatDesLots.get(id);
            if (etat != null) res.merge(etat, 1L, Long::sum);
        }
        return res;
    }
}
