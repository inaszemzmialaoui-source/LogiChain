
package com.logichain.service;

import com.logichain.entity.Acteur;
import com.logichain.entity.EtatLot;
import com.logichain.entity.EvenementTrace;
import com.logichain.entity.Lot;
import com.logichain.entity.Produit;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
@Transactional
public class LotService {

    @PersistenceContext(unitName = "logichainPU")
    private EntityManager em;

    @Inject
    private TransitionService transitionService;

    // ==============================
    // CREATION D'UN LOT
    // ==============================

    public Lot creer(Lot lot) {
        em.persist(lot);
        em.flush();
        return lot;
    }

    // ==============================
    // RECHERCHE D'UN LOT
    // ==============================

    public Lot trouverParId(Long id) {
        return em.find(Lot.class, id);
    }

    public Lot trouverParNumero(String numero) {
        List<Lot> resultats = em.createQuery(
                        "SELECT l FROM Lot l WHERE l.numero = :numero",
                        Lot.class)
                .setParameter("numero", numero)
                .getResultList();

        return resultats.isEmpty() ? null : resultats.get(0);
    }

    // ==============================
    // RECUPERATION DE TOUS LES LOTS
    // ==============================

    public List<Lot> trouverTous() {
        return em.createQuery(
                        "SELECT l FROM Lot l JOIN FETCH l.produit ORDER BY l.id DESC",
                        Lot.class)
                .getResultList();
    }

    // ==============================
    // RECHERCHE ET FILTRAGE DES LOTS
    // ==============================

    public List<Lot> trouverAvecFiltres(String numero, EtatLot etat) {

        StringBuilder jpql = new StringBuilder(
                "SELECT l FROM Lot l JOIN FETCH l.produit WHERE 1=1");

        if (numero != null && !numero.trim().isEmpty()) {
            jpql.append(" AND LOWER(l.numero) LIKE :numero");
        }

        if (etat != null) {
            jpql.append(" AND l.etatCourant = :etat");
        }

        jpql.append(" ORDER BY l.id DESC");

        var query = em.createQuery(jpql.toString(), Lot.class);

        if (numero != null && !numero.trim().isEmpty()) {
            query.setParameter(
                    "numero",
                    "%" + numero.trim().toLowerCase() + "%"
            );
        }

        if (etat != null) {
            query.setParameter("etat", etat);
        }

        return query.getResultList();
    }

    // ==============================
    // STATISTIQUES DES LOTS
    // ==============================

    public long compterTous() {
        return em.createQuery(
                        "SELECT COUNT(l) FROM Lot l",
                        Long.class)
                .getSingleResult();
    }

    public long compterParEtat(EtatLot etat) {
        return em.createQuery(
                        "SELECT COUNT(l) FROM Lot l WHERE l.etatCourant = :etat",
                        Long.class)
                .setParameter("etat", etat)
                .getSingleResult();
    }

    // ==============================
    // CRUD PRODUIT
    // ==============================

    // READ : récupérer tous les produits
    public List<Produit> trouverTousProduits() {
        return em.createQuery(
                        "SELECT p FROM Produit p ORDER BY p.nom",
                        Produit.class)
                .getResultList();
    }

    // READ : récupérer un produit par ID
    public Produit trouverProduitParId(Long id) {
        if (id == null) {
            return null;
        }

        return em.find(Produit.class, id);
    }

    // Vérifier si une référence existe déjà
    public boolean referenceExiste(String reference) {

        if (reference == null || reference.trim().isEmpty()) {
            return false;
        }

        Long nombre = em.createQuery(
                        "SELECT COUNT(p) FROM Produit p " +
                                "WHERE LOWER(p.reference) = LOWER(:reference)",
                        Long.class)
                .setParameter("reference", reference.trim())
                .getSingleResult();

        return nombre > 0;
    }

    // Vérifier une référence sauf pour le produit en cours de modification
    public boolean referenceExistePourAutreProduit(
            String reference,
            Long produitId) {

        if (reference == null || reference.trim().isEmpty()) {
            return false;
        }

        Long nombre = em.createQuery(
                        "SELECT COUNT(p) FROM Produit p " +
                                "WHERE LOWER(p.reference) = LOWER(:reference) " +
                                "AND p.id <> :id",
                        Long.class)
                .setParameter("reference", reference.trim())
                .setParameter("id", produitId)
                .getSingleResult();

        return nombre > 0;
    }

    // CREATE : créer un produit
    public Produit creerProduit(Produit produit) {

        if (produit == null) {
            throw new IllegalArgumentException("Produit invalide.");
        }

        String reference = nettoyer(produit.getReference());
        String nom = nettoyer(produit.getNom());
        String description = nettoyer(produit.getDescription());

        if (reference == null) {
            throw new IllegalArgumentException(
                    "La référence est obligatoire.");
        }

        if (nom == null) {
            throw new IllegalArgumentException(
                    "Le nom du produit est obligatoire.");
        }

        if (referenceExiste(reference)) {
            throw new IllegalArgumentException(
                    "Cette référence existe déjà.");
        }

        produit.setReference(reference);
        produit.setNom(nom);
        produit.setDescription(description);

        em.persist(produit);
        em.flush();

        return produit;
    }

    // UPDATE : modifier un produit
    public Produit modifierProduit(
            Long id,
            String reference,
            String nom,
            String description) {

        Produit produit = trouverProduitParId(id);

        if (produit == null) {
            throw new IllegalArgumentException(
                    "Produit introuvable.");
        }

        reference = nettoyer(reference);
        nom = nettoyer(nom);
        description = nettoyer(description);

        if (reference == null) {
            throw new IllegalArgumentException(
                    "La référence est obligatoire.");
        }

        if (nom == null) {
            throw new IllegalArgumentException(
                    "Le nom du produit est obligatoire.");
        }

        if (referenceExistePourAutreProduit(reference, id)) {
            throw new IllegalArgumentException(
                    "Cette référence est déjà utilisée par un autre produit.");
        }

        produit.setReference(reference);
        produit.setNom(nom);
        produit.setDescription(description);

        em.flush();

        return produit;
    }

    // Vérifier combien de lots utilisent un produit
    public long compterLotsPourProduit(Long produitId) {

        return em.createQuery(
                        "SELECT COUNT(l) FROM Lot l " +
                                "WHERE l.produit.id = :produitId",
                        Long.class)
                .setParameter("produitId", produitId)
                .getSingleResult();
    }

    // DELETE : supprimer un produit
    public void supprimerProduit(Long id) {

        Produit produit = trouverProduitParId(id);

        if (produit == null) {
            throw new IllegalArgumentException(
                    "Produit introuvable.");
        }

        long nombreLots = compterLotsPourProduit(id);

        if (nombreLots > 0) {
            throw new IllegalStateException(
                    "Impossible de supprimer ce produit : " +
                            nombreLots +
                            " lot(s) sont associés à ce produit.");
        }

        em.remove(produit);
        em.flush();
    }

    // ==============================
    // UTILITAIRE DE NETTOYAGE
    // ==============================

    private String nettoyer(String valeur) {

        if (valeur == null || valeur.trim().isEmpty()) {
            return null;
        }

        return valeur.trim();
    }

    // ==============================
    // TRANSITION D'ETAT D'UN LOT
    // ==============================

    public void transitionner(
            Long lotId,
            EtatLot nouvelEtat,
            Long acteurId,
            String role) {

        Lot lot = em.find(Lot.class, lotId);

        if (lot == null) {
            throw new IllegalArgumentException(
                    "Lot introuvable : " + lotId);
        }

        Acteur acteur = em.find(Acteur.class, acteurId);

        if (acteur == null) {
            throw new IllegalArgumentException(
                    "Acteur introuvable : " + acteurId);
        }

        EtatLot ancienEtat = lot.getEtatCourant();

        // Vérification de la transition et du rôle
        transitionService.verifier(
                ancienEtat,
                nouvelEtat,
                role
        );

        // Modification de l'état du lot
        lot.setEtatCourant(nouvelEtat);

        // Création de l'événement de traçabilité
        EvenementTrace evenement = new EvenementTrace();

        evenement.setLot(lot);
        evenement.setActeur(acteur);
        evenement.setAncienEtat(ancienEtat);
        evenement.setNouvelEtat(nouvelEtat);
        evenement.setDateEvenement(LocalDateTime.now());
        evenement.setDetails(
                "{\"action\":\"TRANSITION\",\"source\":\"LotService\"}");

        em.persist(evenement);
        em.flush();
    }

    public Long idParNumero(String numero) {
        if (numero == null || numero.isBlank()) {
            return null;
        }
        try {
            return em.createQuery("SELECT l.id FROM Lot l WHERE l.numero = :numero", Long.class)
                    .setParameter("numero", numero.trim())
                    .getSingleResult();
        } catch (jakarta.persistence.NoResultException e) {
            return null;
        }
    }
}
