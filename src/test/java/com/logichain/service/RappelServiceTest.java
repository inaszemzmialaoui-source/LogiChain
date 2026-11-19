package com.logichain.service;

import com.logichain.dto.LigneRappelDto;
import com.logichain.dto.ResultatRappelDto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RappelServiceTest {

    private static LigneRappelDto ligne(long clientId, String client, long lotId, String lot) {
        return new LigneRappelDto(clientId, client, client.toLowerCase() + "@test.local",
                lotId, lot, "Produit", new BigDecimal("100"), "01/01/2026");
    }

    @Test
    void regroupeLesLignesParClient() {
        ResultatRappelDto r = RappelService.construire(List.of(
                ligne(1, "Atlas", 10, "L3"),
                ligne(1, "Atlas", 11, "L5"),
                ligne(2, "Nord", 12, "L6")), 5);

        assertEquals(2, r.getNombreClients());
        assertEquals(2, r.getClients().get(0).getLivraisons().size());
    }

    @Test
    void compteLesLotsDistinctsEtNonLesLignes() {
        // Le même lot 11 livré à deux clients : 3 lignes, 2 lots, 2 clients
        ResultatRappelDto r = RappelService.construire(List.of(
                ligne(1, "Atlas", 10, "L3"),
                ligne(1, "Atlas", 11, "L5"),
                ligne(2, "Nord", 11, "L5")), 5);

        assertEquals(2, r.getNombreLots());
        assertEquals(2, r.getNombreClients());
    }

    @Test
    void listeVide_donneUnResultatVide() {
        ResultatRappelDto r = RappelService.construire(List.of(), 0);

        assertEquals(0, r.getNombreClients());
        assertEquals(0, r.getNombreLots());
        assertTrue(r.getClients().isEmpty());
    }
}