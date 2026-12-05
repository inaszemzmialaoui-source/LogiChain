
package com.logichain.dao;

import com.logichain.entity.Acteur;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;

@ApplicationScoped
public class AuthentificationDao {

    @PersistenceContext(unitName = "logichainPU")
    private EntityManager em;

    public Acteur trouverParEmail(String email) {

        try {
            return em.createQuery(
                            "SELECT a FROM Acteur a WHERE LOWER(a.email) = LOWER(:email)",
                            Acteur.class
                    )
                    .setParameter("email", email.trim())
                    .getSingleResult();

        } catch (NoResultException e) {
            return null;
        }
    }
}
