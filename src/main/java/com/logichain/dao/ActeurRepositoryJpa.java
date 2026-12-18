package com.logichain.dao;

import com.logichain.common.ValidationException;
import com.logichain.entity.Acteur;
import com.logichain.entity.Role;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Implémentation JPA. Les colonnes absentes des entités de la partie A (acteur.actif) sont lues et écrites
 * en SQL natif : aucune modification des entités Acteur / Role n'est nécessaire.
 */
@ApplicationScoped
public class ActeurRepositoryJpa implements ActeurRepository {

    @PersistenceContext(unitName = "logichainPU")
    private EntityManager em;

    @Override
    public List<Acteur> tous() {
        return em.createQuery("SELECT DISTINCT a FROM Acteur a LEFT JOIN FETCH a.roles ORDER BY a.nom", Acteur.class)
                .getResultList();
    }

    @Override
    public Optional<Acteur> parId(Long id) {
        return id == null ? Optional.empty() : Optional.ofNullable(em.find(Acteur.class, id));
    }

    @Override
    public Optional<Acteur> parEmail(String email) {
        if (email == null) return Optional.empty();
        List<Acteur> res = em.createQuery("SELECT a FROM Acteur a WHERE LOWER(a.email) = LOWER(:email)", Acteur.class)
                .setParameter("email", email.trim())
                .getResultList();
        return res.isEmpty() ? Optional.empty() : Optional.of(res.get(0));
    }

    @Override
    public List<Role> tousLesRoles() {
        return em.createQuery("SELECT r FROM Role r ORDER BY r.code", Role.class).getResultList();
    }

    @Override
    public Optional<Role> roleParCode(String code) {
        List<Role> res = em.createQuery("SELECT r FROM Role r WHERE r.code = :code", Role.class)
                .setParameter("code", code)
                .getResultList();
        return res.isEmpty() ? Optional.empty() : Optional.of(res.get(0));
    }

    @Override
    public Acteur enregistrer(Acteur acteur) {
        Acteur resultat;
        if (acteur.getId() == null) {
            em.persist(acteur);
            resultat = acteur;
        } else {
            resultat = em.merge(acteur);
        }
        em.flush();
        return resultat;
    }

    @Override
    public void supprimer(Acteur acteur) {
        try {
            em.remove(em.contains(acteur) ? acteur : em.merge(acteur));
            em.flush();
        } catch (PersistenceException e) {
            throw new ValidationException(
                    "Cet acteur est référencé par d'autres données (traçabilité, incidents, livraisons) : désactivez-le au lieu de le supprimer.");
        }
    }

    @Override
    public boolean estActif(Long id) {
        if (id == null) return false;
        List<?> res = em.createNativeQuery(RequetesSql.ACTEUR_EST_ACTIF)
                .setParameter("id", id)
                .getResultList();
        return !res.isEmpty() && Boolean.TRUE.equals(res.get(0));
    }

    @Override
    public void definirActif(Long id, boolean actif) {
        em.createNativeQuery(RequetesSql.ACTEUR_DEFINIR_ACTIF)
                .setParameter("actif", actif)
                .setParameter("id", id)
                .executeUpdate();
    }

    @Override
    public Set<Long> idsInactifs() {
        Set<Long> ids = new HashSet<>();
        for (Object o : em.createNativeQuery(RequetesSql.ACTEURS_INACTIFS).getResultList()) {
            ids.add(((Number) o).longValue());
        }
        return ids;
    }

    @Override
    public long compterAdminsActifs() {
        Object n = em.createNativeQuery(RequetesSql.ADMINS_ACTIFS)
                .getSingleResult();
        return ((Number) n).longValue();
    }

    @Override
    public long compterEvenements(Long acteurId) {
        Object n = em.createNativeQuery(RequetesSql.EVENEMENTS_DE_L_ACTEUR)
                .setParameter("id", acteurId)
                .getSingleResult();
        return ((Number) n).longValue();
    }
}
