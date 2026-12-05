package com.logichain.adapter;

import com.logichain.entity.EtatLot;
import com.logichain.port.EtapeLot;
import com.logichain.service.LotService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

/** Remplace StubEtapeLot : le passage à LIVRE passe par la machine à états de la partie A. */
@ApplicationScoped
public class EtapeLotViaLotService implements EtapeLot {

    @Inject
    private LotService lotService;

    @Override
    @Transactional(Transactional.TxType.MANDATORY)   // même transaction que la ligne de livraison
    public void marquerLivre(long lotId, long acteurId) {
        try {
            lotService.transitionner(lotId, EtatLot.LIVRE, acteurId, "ENTREPOT");
        } catch (Exception e) {
            // Exception non contrôlée : annule la transaction, donc la ligne de livraison aussi,
            // et le formulaire affiche le message de A (par exemple « transition interdite »).
            throw new IllegalStateException(e.getMessage(), e);
        }
    }
}