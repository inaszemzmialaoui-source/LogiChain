package com.logichain.dao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@ApplicationScoped
public class PorteeRepositoryJpa implements PorteeRepository {

    @PersistenceContext(unitName = "logichainPU")
    private EntityManager em;

    @Override
    public Set<Long> lotsDuTransporteur(Long acteurId, boolean inclureLotsAPrendreEnCharge) {
        return ids(em.createNativeQuery(inclureLotsAPrendreEnCharge ? RequetesSql.LOTS_TRANSPORTEUR_AVEC_FABRIQUES : RequetesSql.LOTS_TRANSPORTEUR)
                .setParameter("id", acteurId).getResultList());
    }

    @Override
    public Set<Long> lotsDuClient(Long acteurId) {
        return ids(em.createNativeQuery(RequetesSql.LOTS_CLIENT).setParameter("id", acteurId).getResultList());
    }

    @Override
    public Map<String, Long> compterParEtat(Set<Long> idsLots) {
        Map<String, Long> res = new HashMap<>();
        if (idsLots == null || idsLots.isEmpty()) return res;
        for (Object o : em.createNativeQuery(
                        RequetesSql.LOTS_PAR_ETAT)
                .setParameter("ids", idsLots).getResultList()) {
            Object[] ligne = (Object[]) o;
            res.put(String.valueOf(ligne[0]), ((Number) ligne[1]).longValue());
        }
        return res;
    }

    private static Set<Long> ids(java.util.List<?> lignes) {
        Set<Long> ids = new HashSet<>();
        for (Object o : lignes) ids.add(((Number) o).longValue());
        return ids;
    }
}
