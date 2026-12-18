package com.logichain.dao;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RequetesSqlTest {

    @Test
    void parametreSimpleDevientUnPointDInterrogation() {
        RequetesSql.Convertie c = RequetesSql.convertir(RequetesSql.ACTEUR_EST_ACTIF, Map.of("id", 7L));
        assertEquals("SELECT COALESCE(actif, TRUE) FROM acteur WHERE id = ?", c.getSql());
        assertEquals(List.of(7L), c.getValeurs());
    }

    @Test
    void ordreDesParametresRespecte() {
        RequetesSql.Convertie c = RequetesSql.convertir(RequetesSql.ACTEUR_DEFINIR_ACTIF, Map.of("actif", false, "id", 3L));
        assertEquals("UPDATE acteur SET actif = ? WHERE id = ?", c.getSql());
        assertEquals(List.of(false, 3L), c.getValeurs());
    }

    @Test
    void collectionDevientUneListeDePlaceholders() {
        RequetesSql.Convertie c = RequetesSql.convertir(RequetesSql.LOTS_PAR_ETAT, Map.of("ids", List.of(1L, 2L, 3L)));
        assertEquals("SELECT etat_courant, COUNT(*) FROM lot WHERE id IN (?, ?, ?) GROUP BY etat_courant", c.getSql());
        assertEquals(List.of(1L, 2L, 3L), c.getValeurs());
    }

    @Test
    void requeteSansParametreInchangee() {
        assertEquals(RequetesSql.ACTEURS_INACTIFS, RequetesSql.convertir(RequetesSql.ACTEURS_INACTIFS, Map.of()).getSql());
        assertEquals(RequetesSql.ADMINS_ACTIFS, RequetesSql.convertir(RequetesSql.ADMINS_ACTIFS, Map.of()).getSql());
    }

    @Test
    void parametreManquantOuCollectionVideRefuses() {
        assertThrows(IllegalArgumentException.class, () -> RequetesSql.convertir(RequetesSql.ACTEUR_EST_ACTIF, Map.of()));
        assertThrows(IllegalArgumentException.class, () -> RequetesSql.convertir(RequetesSql.LOTS_PAR_ETAT, Map.of("ids", List.of())));
    }

    @Test
    void toutesLesRequetesSontConvertiblesEtSansConcatenationDeValeurs() throws Exception {
        int n = 0;
        for (Field f : RequetesSql.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && f.getType() == String.class) {
                String sql = (String) f.get(null);
                String converti = RequetesSql.convertir(sql, Map.of("id", 1L, "actif", true, "ids", List.of(1L))).getSql();
                assertFalse(converti.contains(":"), f.getName() + " : paramètre nommé restant");
                n++;
            }
        }
        assertEquals(9, n, "nombre de requêtes déclarées");
    }
}
