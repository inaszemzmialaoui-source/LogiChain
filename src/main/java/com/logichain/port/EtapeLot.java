package com.logichain.port;

public interface EtapeLot {
    /** Passe le lot à l'état LIVRE et l'inscrit dans l'historique (partie A). */
    void marquerLivre(long lotId, long acteurId);
}