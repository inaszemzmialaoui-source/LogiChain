package com.logichain.service;

import com.logichain.dto.LotChoixDto;
import com.logichain.entity.Incident;
import com.logichain.port.ActeurCourant;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import com.logichain.entity.StatutIncident;

@ApplicationScoped
public class IncidentService {

    private static final int LONGUEUR_MAX_DESCRIPTION = 2000;
    static final String ROLE_GESTIONNAIRE = "GESTIONNAIRE";

    /**
     * ?1 = identifiant de l'incident.
     * La condition "statut = OUVERT" fait partie de l'UPDATE : le contrôle et la modification forment
     * une seule opération atomique. Deux clôtures simultanées ne passent donc jamais toutes les deux.
     */
    static final String SQL_CLOTURER =
            "UPDATE incident SET statut = '%s' WHERE id = ?1 AND statut = '%s'"
                    .formatted(StatutIncident.CLOS.name(), StatutIncident.OUVERT.name());

    @PersistenceContext
    private EntityManager em;

    @Inject
    private ActeurCourant acteurCourant;

    @Transactional
    public Incident declarer(Long lotId, String description) {
        if (lotId == null) {
            throw new IllegalArgumentException("Veuillez choisir un lot.");
        }
        String texte = description == null ? "" : description.strip();
        if (texte.isEmpty()) {
            throw new IllegalArgumentException("La description du problème est obligatoire.");
        }
        if (texte.length() > LONGUEUR_MAX_DESCRIPTION) {
            throw new IllegalArgumentException("La description dépasse " + LONGUEUR_MAX_DESCRIPTION + " caractères.");
        }
        if (!lotExiste(lotId)) {
            throw new IllegalArgumentException("Le lot sélectionné n'existe pas.");
        }
        Incident incident = new Incident(lotId, acteurCourant.id(), texte);
        em.persist(incident);
        return incident;
    }

    public Incident trouver(long incidentId) {
        Incident incident = em.find(Incident.class, incidentId);
        if (incident == null) {
            throw new NoSuchElementException("Incident introuvable : " + incidentId);
        }
        return incident;
    }

    public String numeroLot(long lotId) {
        return (String) em.createNativeQuery("SELECT numero_lot FROM lot WHERE id = ?1")
                .setParameter(1, lotId)
                .getSingleResult();
    }

    /** TEMPORAIRE : lecture directe de la table lot ; à remplacer par le service de la partie A. */
    @SuppressWarnings("unchecked")
    public List<LotChoixDto> lotsPourSelection() {
        List<Object[]> lignes = em.createNativeQuery(
                "SELECT lo.id, lo.numero_lot, p.nom FROM lot lo "
                        + "JOIN produit p ON p.id = lo.produit_id ORDER BY lo.numero_lot").getResultList();
        List<LotChoixDto> lots = new ArrayList<>(lignes.size());
        for (Object[] l : lignes) {
            lots.add(new LotChoixDto(((Number) l[0]).longValue(), (String) l[1], (String) l[2]));
        }
        return lots;
    }

    /**
     * Passe un incident de OUVERT à CLOS.
     *
     * @throws SecurityException      si l'utilisateur connecté n'est pas gestionnaire
     * @throws NoSuchElementException si l'incident n'existe pas
     * @throws IllegalStateException  si l'incident est déjà clos
     */
    @Transactional
    public void cloturer(long incidentId) {
        exigerGestionnaire(acteurCourant.role());

        int modifies = em.createNativeQuery(SQL_CLOTURER).setParameter(1, incidentId).executeUpdate();
        if (modifies == 0) {
            boolean existe = !em.createNativeQuery("SELECT 1 FROM incident WHERE id = ?1")
                    .setParameter(1, incidentId).setMaxResults(1).getResultList().isEmpty();
            if (!existe) {
                throw new NoSuchElementException("Incident introuvable : " + incidentId);
            }
            throw new IllegalStateException("Cet incident est déjà clos.");
        }
    }

    /** Sert uniquement à afficher ou masquer le bouton ; la vraie protection est dans cloturer(). */
    public boolean peutCloturer() {
        return ROLE_GESTIONNAIRE.equalsIgnoreCase(acteurCourant.role());
    }

    static void exigerGestionnaire(String role) {
        if (role == null || !ROLE_GESTIONNAIRE.equalsIgnoreCase(role)) {
            throw new SecurityException("Clôture réservée aux gestionnaires.");
        }
    }

    private boolean lotExiste(long lotId) {
        return !em.createNativeQuery("SELECT 1 FROM lot WHERE id = ?1")
                .setParameter(1, lotId)
                .setMaxResults(1)
                .getResultList()
                .isEmpty();
    }


}