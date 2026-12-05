
package com.logichain.service;

import com.logichain.entity.EvenementTrace;
import com.logichain.entity.Lot;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
@Transactional
public class TracabiliteService {

    @PersistenceContext(unitName = "logichainPU")
    private EntityManager em;

    // Historique complet d'un lot
    public List<EvenementTrace> trouverHistorique(Long lotId) {

        return em.createQuery(
                        "SELECT e FROM EvenementTrace e " +
                                "JOIN FETCH e.acteur " +
                                "WHERE e.lot.id = :lotId " +
                                "ORDER BY e.dateEvenement ASC, e.id ASC",
                        EvenementTrace.class)
                .setParameter("lotId", lotId)
                .getResultList();
    }

    // Historique de tous les lots
    public List<EvenementTrace> trouverTousLesEvenements() {

        return em.createQuery(
                        "SELECT e FROM EvenementTrace e " +
                                "JOIN FETCH e.acteur " +
                                "JOIN FETCH e.lot l " +
                                "JOIN FETCH l.produit " +
                                "ORDER BY e.dateEvenement DESC, e.id DESC",
                        EvenementTrace.class)
                .getResultList();
    }

    // Récupérer tous les lots avec leurs produits
    public List<Lot> trouverTousLesLots() {

        return em.createQuery(
                        "SELECT l FROM Lot l " +
                                "JOIN FETCH l.produit " +
                                "ORDER BY l.id DESC",
                        Lot.class)
                .getResultList();
    }

    // Récupérer un événement par son identifiant
    public EvenementTrace trouverParId(Long id) {
        return em.find(EvenementTrace.class, id);
    }
}
