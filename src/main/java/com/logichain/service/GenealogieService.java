package com.logichain.service;

import com.logichain.dto.ComposantDto;
import com.logichain.dto.LigneRappelDto;
import com.logichain.dto.LotChoixDto;
import com.logichain.dto.LotResumeDto;
import com.logichain.entity.CompositionLot;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@ApplicationScoped
public class GenealogieService {

    private static final int MAX_CHIFFRES_ENTIERS = 11;   // NUMERIC(14,3)

    // ===== Rappel (inchangé depuis la fonctionnalité 1) =====

    /** ?1 = identifiant du lot source (paramètre positionnel JPA). */
    public static final String SQL_LIVRAISONS_IMPACTEES = """
            WITH RECURSIVE lots_impactes(id) AS (
                SELECT CAST(?1 AS BIGINT)
                UNION
                SELECT c.lot_parent_id
                FROM composition_lot c
                JOIN lots_impactes i ON c.lot_composant_id = i.id
            )
            SELECT a.id, a.nom, a.email,
                   lo.id, lo.numero_lot, p.nom,
                   l.quantite, to_char(l.date_livraison, 'DD/MM/YYYY')
            FROM lots_impactes i
            JOIN livraison l ON l.lot_id = i.id
            JOIN acteur a    ON a.id = l.client_id
            JOIN lot lo      ON lo.id = l.lot_id
            JOIN produit p   ON p.id = lo.produit_id
            ORDER BY a.nom, lo.numero_lot, l.id
            """;

    // ===== Composition =====

    /** Un seul ajout de composition à la fois : deux ajouts simultanés ne peuvent pas former un cycle à eux deux. */
    static final String SQL_VERROU_COMPOSITION =
            "SELECT 1 FROM (SELECT pg_advisory_xact_lock(4242)) AS verrou";

    static final String SQL_LOT_EXISTE = "SELECT 1 FROM lot WHERE id = ?1";

    static final String SQL_LOT = """
            SELECT lo.id, lo.numero_lot, p.nom, lo.quantite
            FROM lot lo JOIN produit p ON p.id = lo.produit_id
            WHERE lo.id = ?1
            """;

    static final String SQL_COMPOSANTS = """
            SELECT lo.id, lo.numero_lot, p.nom, c.quantite_utilisee
            FROM composition_lot c
            JOIN lot lo    ON lo.id = c.lot_composant_id
            JOIN produit p ON p.id = lo.produit_id
            WHERE c.lot_parent_id = ?1
            ORDER BY lo.numero_lot
            """;

    /** ?1 = lot parent, ?2 = lot composant. */
    static final String SQL_DEJA_COMPOSANT =
            "SELECT 1 FROM composition_lot WHERE lot_parent_id = ?1 AND lot_composant_id = ?2";

    /**
     * ?1 = lot parent (celui qu'on compose), ?2 = lot composant à ajouter.
     * "utilisateurs" = le lot parent et tous les lots qui l'utilisent, directement ou non.
     * Si le futur composant en fait partie, il utilise déjà le parent : l'ajout fermerait une boucle.
     */
    static final String SQL_CREE_UN_CYCLE = """
            WITH RECURSIVE utilisateurs(id) AS (
                SELECT CAST(?1 AS BIGINT)
                UNION
                SELECT c.lot_parent_id
                FROM composition_lot c
                JOIN utilisateurs u ON c.lot_composant_id = u.id
            )
            SELECT 1 FROM utilisateurs WHERE id = ?2
            """;

    /** ?1 et ?2 = le même lot parent (chaque occurrence a son propre numéro). */
    static final String SQL_CANDIDATS = """
            WITH RECURSIVE utilisateurs(id) AS (
                SELECT CAST(?1 AS BIGINT)
                UNION
                SELECT c.lot_parent_id
                FROM composition_lot c
                JOIN utilisateurs u ON c.lot_composant_id = u.id
            )
            SELECT lo.id, lo.numero_lot, p.nom
            FROM lot lo JOIN produit p ON p.id = lo.produit_id
            WHERE lo.id NOT IN (SELECT id FROM utilisateurs)
              AND lo.id NOT IN (SELECT lot_composant_id FROM composition_lot WHERE lot_parent_id = ?2)
            ORDER BY lo.numero_lot
            """;

    @PersistenceContext
    private EntityManager em;

    @SuppressWarnings("unchecked")
    public List<LigneRappelDto> livraisonsImpactees(long lotSourceId) {
        List<Object[]> lignes = em.createNativeQuery(SQL_LIVRAISONS_IMPACTEES)
                .setParameter(1, lotSourceId)
                .getResultList();

        List<LigneRappelDto> resultat = new ArrayList<>(lignes.size());
        for (Object[] l : lignes) {
            resultat.add(new LigneRappelDto(
                    ((Number) l[0]).longValue(), (String) l[1], (String) l[2],
                    ((Number) l[3]).longValue(), (String) l[4], (String) l[5],
                    (BigDecimal) l[6], (String) l[7]));
        }
        return resultat;
    }

    /**
     * Ajoute « lotParent utilise lotComposant ». Une seule transaction : le verrou, les contrôles
     * et l'insertion se suivent sans qu'une autre composition puisse s'intercaler.
     */
    @Transactional
    public void ajouterComposant(Long lotParentId, Long lotComposantId, BigDecimal quantite) {
        validerSaisie(lotParentId, lotComposantId, quantite);

        em.createNativeQuery(SQL_VERROU_COMPOSITION).getResultList();   // libéré à la fin de la transaction

        if (!existe(SQL_LOT_EXISTE, lotParentId)) {
            throw new IllegalArgumentException("Le lot à composer n'existe pas.");
        }
        if (!existe(SQL_LOT_EXISTE, lotComposantId)) {
            throw new IllegalArgumentException("Le lot composant n'existe pas.");
        }
        if (existe(SQL_DEJA_COMPOSANT, lotParentId, lotComposantId)) {
            throw new IllegalArgumentException("Ce lot est déjà un composant de ce lot.");
        }
        if (existe(SQL_CREE_UN_CYCLE, lotParentId, lotComposantId)) {
            throw new IllegalArgumentException(
                    "Composition refusée : ce lot utilise déjà, directement ou non, le lot à composer (cycle).");
        }
        em.persist(new CompositionLot(lotParentId, lotComposantId, quantite));
    }

    public LotResumeDto infoLot(long lotId) {
        @SuppressWarnings("unchecked")
        List<Object[]> lignes = em.createNativeQuery(SQL_LOT).setParameter(1, lotId).getResultList();
        if (lignes.isEmpty()) {
            throw new NoSuchElementException("Lot introuvable : " + lotId);
        }
        Object[] l = lignes.get(0);
        return new LotResumeDto(((Number) l[0]).longValue(), (String) l[1], (String) l[2], enDecimal(l[3]));
    }

    @SuppressWarnings("unchecked")
    public List<ComposantDto> composants(long lotParentId) {
        List<Object[]> lignes = em.createNativeQuery(SQL_COMPOSANTS).setParameter(1, lotParentId).getResultList();
        List<ComposantDto> composants = new ArrayList<>(lignes.size());
        for (Object[] l : lignes) {
            composants.add(new ComposantDto(((Number) l[0]).longValue(), (String) l[1], (String) l[2], enDecimal(l[3])));
        }
        return composants;
    }

    /** Lots proposables : ni le lot lui-même, ni ses composants actuels, ni les lots qui l'utilisent. */
    @SuppressWarnings("unchecked")
    public List<LotChoixDto> lotsDisponiblesCommeComposant(long lotParentId) {
        List<Object[]> lignes = em.createNativeQuery(SQL_CANDIDATS)
                .setParameter(1, lotParentId)
                .setParameter(2, lotParentId)
                .getResultList();
        List<LotChoixDto> lots = new ArrayList<>(lignes.size());
        for (Object[] l : lignes) {
            lots.add(new LotChoixDto(((Number) l[0]).longValue(), (String) l[1], (String) l[2]));
        }
        return lots;
    }

    // ---------- règle pure (testée sans base) ----------

    static void validerSaisie(Long lotParentId, Long lotComposantId, BigDecimal quantite) {
        if (lotParentId == null) throw new IllegalArgumentException("Lot à composer manquant.");
        if (lotComposantId == null) throw new IllegalArgumentException("Veuillez choisir un lot composant.");
        if (lotParentId.equals(lotComposantId)) {
            throw new IllegalArgumentException("Un lot ne peut pas être son propre composant.");
        }
        if (quantite == null || quantite.signum() <= 0) {
            throw new IllegalArgumentException("La quantité utilisée doit être strictement positive.");
        }
        BigDecimal q = quantite.stripTrailingZeros();
        if (q.scale() > 3) throw new IllegalArgumentException("La quantité accepte au plus 3 décimales.");
        if (q.precision() - q.scale() > MAX_CHIFFRES_ENTIERS) throw new IllegalArgumentException("La quantité est trop grande.");
    }

    // ---------- utilitaires ----------

    private boolean existe(String sql, Object... parametres) {
        var requete = em.createNativeQuery(sql);
        for (int i = 0; i < parametres.length; i++) {
            requete.setParameter(i + 1, parametres[i]);
        }
        return !requete.setMaxResults(1).getResultList().isEmpty();
    }

    private static BigDecimal enDecimal(Object valeur) {
        return valeur instanceof BigDecimal b ? b : new BigDecimal(valeur.toString());
    }
}