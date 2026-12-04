
package com.logichain.service;

import com.logichain.dao.AuthentificationDao;
import com.logichain.entity.Acteur;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class AuthentificationService {

    @Inject
    private AuthentificationDao authentificationDao;

    public Acteur connecter(String email, String motDePasse) {

        if (email == null || motDePasse == null
                || email.isBlank() || motDePasse.isBlank()) {
            return null;
        }

        Acteur acteur =
                authentificationDao.trouverParEmail(email);

        if (acteur == null) {
            return null;
        }

        boolean valide = PasswordUtil.verify(
                motDePasse.toCharArray(),
                acteur.getMotDePasse()
        );

        return valide ? acteur : null;
    }
}
