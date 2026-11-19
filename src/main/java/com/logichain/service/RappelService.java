package com.logichain.service;

import com.logichain.dto.ClientImpacteDto;
import com.logichain.dto.LigneRappelDto;
import com.logichain.dto.ResultatRappelDto;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.*;

@ApplicationScoped
public class RappelService {

    @Inject
    private GenealogieService genealogieService;

    public ResultatRappelDto calculer(long lotSourceId) {
        long debut = System.nanoTime();
        List<LigneRappelDto> lignes = genealogieService.livraisonsImpactees(lotSourceId);
        long ms = (System.nanoTime() - debut) / 1_000_000;
        return construire(lignes, ms);
    }

    /** Regroupe les lignes par client ; accessible au test sans base ni serveur. */
    static ResultatRappelDto construire(List<LigneRappelDto> lignes, long tempsMs) {
        Map<Long, ClientImpacteDto> parClient = new LinkedHashMap<>();   // garde l'ordre du SQL
        Set<Long> lots = new HashSet<>();
        for (LigneRappelDto ligne : lignes) {
            parClient.computeIfAbsent(ligne.getClientId(),
                            id -> new ClientImpacteDto(id, ligne.getNomClient(), ligne.getEmailClient()))
                    .ajouter(ligne);
            lots.add(ligne.getLotId());
        }
        return new ResultatRappelDto(new ArrayList<>(parClient.values()), lots.size(), tempsMs);
    }
}