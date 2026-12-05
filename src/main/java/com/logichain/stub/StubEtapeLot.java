package com.logichain.stub;

import com.logichain.port.EtapeLot;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Vetoed;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

/**
 * TEMPORAIRE : à supprimer quand TracabiliteService (partie A) est disponible.
 * Ce bouchon NE crée PAS d'événement dans l'historique.
 * Intégration future avec A : remplacer StubEtapeLot par un adaptateur de quelques lignes :
 *
 * java
 * @ApplicationScoped
 * public class EtapeLotAdaptateur implements EtapeLot {
 *     @Inject private TracabiliteService tracabiliteService;   // partie A
 *     public void marquerLivre(long lotId, long acteurId) {
 *         tracabiliteService.enregistrerEtape(lotId, TypeEvenement.LIVRAISON, acteurId);
 *     }
 * }
 */
@Vetoed
@ApplicationScoped
public class StubEtapeLot implements EtapeLot {

    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional(Transactional.TxType.MANDATORY)   // refuse de s'exécuter hors de la transaction de la livraison
    public void marquerLivre(long lotId, long acteurId) {
        em.createNativeQuery("UPDATE lot SET etat_courant = 'LIVRE' WHERE id = ?1")
                .setParameter(1, lotId)
                .executeUpdate();
    }
}