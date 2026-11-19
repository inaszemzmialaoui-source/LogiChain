package com.logichain.service;

import com.logichain.dto.LivraisonClientDto;
import com.logichain.entity.StatutIncident;
import com.logichain.dto.ClientChoixDto;
import com.logichain.dto.LotEnStockDto;
import com.logichain.entity.Livraison;
import com.logichain.port.ActeurCourant;
import com.logichain.port.EtapeLot;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class LivraisonService {

    // Décisions à valider avec A et C : un seul endroit à modifier
    static final String ETAT_EN_STOCK = "EN_STOCK";
    static final String ROLE_CLIENT = "CLIENT";
    private static final int MAX_CHIFFRES_ENTIERS = 11;   // NUMERIC(14,3)

    /** Verrouille la ligne du lot jusqu'à la fin de la transaction : deux livraisons simultanées ne dépassent pas le stock. */
    static final String SQL_VERROU_LOT =
            "SELECT quantite, etat_courant FROM lot WHERE id = ?1 FOR UPDATE";

    static final String SQL_TOTAL_LIVRE =
            "SELECT COALESCE(SUM(quantite), 0) FROM livraison WHERE lot_id = ?1";

    private static final String FROM_CLIENTS =
            " FROM acteur a JOIN acteur_role ar ON ar.acteur_id = a.id JOIN role r ON r.id = ar.role_id"
                    + " WHERE UPPER(r.nom) = '" + ROLE_CLIENT + "' AND a.actif";

    static final String SQL_CLIENT_VALIDE = "SELECT 1" + FROM_CLIENTS + " AND a.id = ?1";

    static final String SQL_CLIENTS = "SELECT DISTINCT a.id, a.nom, a.email" + FROM_CLIENTS + " ORDER BY a.nom";

    static final String SQL_LOTS_EN_STOCK = """
            SELECT id, numero_lot, produit_nom, disponible FROM (
                SELECT lo.id, lo.numero_lot, p.nom AS produit_nom,
                       lo.quantite - COALESCE((SELECT SUM(l.quantite) FROM livraison l WHERE l.lot_id = lo.id), 0) AS disponible
                FROM lot lo JOIN produit p ON p.id = lo.produit_id
                WHERE lo.etat_courant = '%s') t
            WHERE disponible > 0
            ORDER BY numero_lot
            """.formatted(ETAT_EN_STOCK);

    /**
     * ?1 et ?2 = identifiant du client connecté (la même valeur ; chaque occurrence a son numéro).
     * "sources" associe chaque lot livré à lui-même puis à tous ses composants, directement ou non.
     * Un lot est en rappel si un de ces lots porte un incident ouvert.
     */
    static final String SQL_MES_LIVRAISONS = """
            WITH RECURSIVE sources(livraison_lot, lot_id) AS (
                SELECT DISTINCT l.lot_id, l.lot_id FROM livraison l WHERE l.client_id = ?1
                UNION
                SELECT s.livraison_lot, c.lot_composant_id
                FROM composition_lot c
                JOIN sources s ON c.lot_parent_id = s.lot_id
            )
            SELECT lo.numero_lot, p.nom, l.quantite,
                   to_char(l.date_livraison, 'DD/MM/YYYY'),
                   EXISTS (SELECT 1 FROM sources s
                           JOIN incident i ON i.lot_id = s.lot_id
                           WHERE s.livraison_lot = l.lot_id AND i.statut = '%s') AS en_rappel
            FROM livraison l
            JOIN lot lo    ON lo.id = l.lot_id
            JOIN produit p ON p.id = lo.produit_id
            WHERE l.client_id = ?2
            ORDER BY l.date_livraison DESC NULLS LAST, l.id DESC
            """.formatted(StatutIncident.OUVERT.name());

    @PersistenceContext
    private EntityManager em;

    @Inject
    private ActeurCourant acteurCourant;

    @Inject
    private EtapeLot etapeLot;

    /**
     * Une seule transaction : la ligne de livraison et, si le lot est soldé, le changement d'état.
     * Toute exception non contrôlée annule l'ensemble.
     */
    @Transactional
    @SuppressWarnings("unchecked")
    public Livraison enregistrer(Long lotId, Long clientId, BigDecimal quantite, LocalDate dateLivraison) {
        validerSaisie(lotId, clientId, quantite, dateLivraison);

        List<Object[]> lot = em.createNativeQuery(SQL_VERROU_LOT).setParameter(1, lotId).getResultList();
        if (lot.isEmpty()) {
            throw new IllegalArgumentException("Le lot sélectionné n'existe pas.");
        }
        BigDecimal quantiteLot = enDecimal(lot.get(0)[0]);
        String etat = (String) lot.get(0)[1];
        if (!ETAT_EN_STOCK.equals(etat)) {
            throw new IllegalStateException("Seul un lot en stock peut être livré (état actuel : " + etat + ").");
        }

        boolean clientValide = !em.createNativeQuery(SQL_CLIENT_VALIDE)
                .setParameter(1, clientId).setMaxResults(1).getResultList().isEmpty();
        if (!clientValide) {
            throw new IllegalArgumentException("Le client sélectionné est inconnu ou inactif.");
        }

        BigDecimal dejaLivre = enDecimal(em.createNativeQuery(SQL_TOTAL_LIVRE).setParameter(1, lotId).getSingleResult());
        verifierDisponible(quantite, quantiteLot.subtract(dejaLivre));

        Livraison livraison = new Livraison(lotId, clientId, quantite,
                dateLivraison.atStartOfDay(ZoneId.systemDefault()).toOffsetDateTime());
        em.persist(livraison);

        if (toutEstLivre(dejaLivre, quantite, quantiteLot)) {
            etapeLot.marquerLivre(lotId, acteurCourant.id());   // l'acteur de l'événement est l'utilisateur connecté
        }
        return livraison;
    }

    @SuppressWarnings("unchecked")
    public List<LotEnStockDto> lotsEnStock() {
        List<Object[]> lignes = em.createNativeQuery(SQL_LOTS_EN_STOCK).getResultList();
        List<LotEnStockDto> lots = new ArrayList<>(lignes.size());
        for (Object[] l : lignes) {
            lots.add(new LotEnStockDto(((Number) l[0]).longValue(), (String) l[1], (String) l[2], enDecimal(l[3])));
        }
        return lots;
    }

    @SuppressWarnings("unchecked")
    public List<ClientChoixDto> clients() {
        List<Object[]> lignes = em.createNativeQuery(SQL_CLIENTS).getResultList();
        List<ClientChoixDto> clients = new ArrayList<>(lignes.size());
        for (Object[] l : lignes) {
            clients.add(new ClientChoixDto(((Number) l[0]).longValue(), (String) l[1], (String) l[2]));
        }
        return clients;
    }

    /**
     * Livraisons du client connecté, et seulement les siennes.
     * L'identifiant vient du contexte serveur : cette méthode n'accepte volontairement aucun paramètre.
     *
     * @throws SecurityException si l'utilisateur connecté n'a pas le rôle client
     */
    @SuppressWarnings("unchecked")
    public List<LivraisonClientDto> mesLivraisons() {
        exigerClient(acteurCourant.role());
        long clientId = acteurCourant.id();

        List<Object[]> lignes = em.createNativeQuery(SQL_MES_LIVRAISONS)
                .setParameter(1, clientId)
                .setParameter(2, clientId)
                .getResultList();

        List<LivraisonClientDto> livraisons = new ArrayList<>(lignes.size());
        for (Object[] l : lignes) {
            livraisons.add(new LivraisonClientDto((String) l[0], (String) l[1], enDecimal(l[2]),
                    (String) l[3], Boolean.TRUE.equals(l[4])));
        }
        return livraisons;
    }

    // ---------- règles pures (testées sans base) ----------
    static void exigerClient(String role) {
        if (role == null || !ROLE_CLIENT.equalsIgnoreCase(role)) {
            throw new SecurityException("Accès réservé aux clients.");
        }
    }

    static void validerSaisie(Long lotId, Long clientId, BigDecimal quantite, LocalDate date) {
        if (lotId == null) throw new IllegalArgumentException("Veuillez choisir un lot.");
        if (clientId == null) throw new IllegalArgumentException("Veuillez choisir un client.");
        if (quantite == null || quantite.signum() <= 0) {
            throw new IllegalArgumentException("La quantité doit être strictement positive.");
        }
        BigDecimal q = quantite.stripTrailingZeros();
        if (q.scale() > 3) throw new IllegalArgumentException("La quantité accepte au plus 3 décimales.");
        if (q.precision() - q.scale() > MAX_CHIFFRES_ENTIERS) throw new IllegalArgumentException("La quantité est trop grande.");
        if (date == null) throw new IllegalArgumentException("La date de livraison est obligatoire.");
    }

    static void verifierDisponible(BigDecimal quantite, BigDecimal disponible) {
        if (quantite.compareTo(disponible) > 0) {
            throw new IllegalArgumentException(
                    "Quantité indisponible : " + disponible.stripTrailingZeros().toPlainString() + " restante(s).");
        }
    }

    static boolean toutEstLivre(BigDecimal dejaLivre, BigDecimal quantite, BigDecimal quantiteLot) {
        return dejaLivre.add(quantite).compareTo(quantiteLot) >= 0;
    }

    private static BigDecimal enDecimal(Object valeur) {
        return valeur instanceof BigDecimal b ? b : new BigDecimal(valeur.toString());
    }
}