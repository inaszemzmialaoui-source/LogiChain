package com.logichain.dao;

import com.logichain.entity.Acteur;
import com.logichain.entity.Role;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Accès aux données des acteurs et rôles (implémentation JPA : {@link ActeurRepositoryJpa}). */
public interface ActeurRepository {

    List<Acteur> tous();

    Optional<Acteur> parId(Long id);

    /** Recherche insensible à la casse. */
    Optional<Acteur> parEmail(String email);

    List<Role> tousLesRoles();

    Optional<Role> roleParCode(String code);

    /** Insère (id null) ou met à jour, et force l'écriture (contraintes vérifiées immédiatement). */
    Acteur enregistrer(Acteur acteur);

    /** @throws com.logichain.common.ValidationException si l'acteur est référencé ailleurs. */
    void supprimer(Acteur acteur);

    /** Colonne acteur.actif (NULL traité comme actif). Un acteur absent est inactif. */
    boolean estActif(Long id);

    void definirActif(Long id, boolean actif);

    Set<Long> idsInactifs();

    long compterAdminsActifs();

    /** Nombre d'événements de traçabilité (partie A) enregistrés par cet acteur. */
    long compterEvenements(Long acteurId);
}
