package com.logichain.service;

import com.logichain.common.AccesInterditException;
import com.logichain.common.Journal;
import com.logichain.common.RessourceIntrouvableException;
import com.logichain.common.ValidationException;
import com.logichain.dao.ActeurRepository;
import com.logichain.entity.Acteur;
import com.logichain.entity.Role;
import com.logichain.securite.PolitiqueMotDePasse;
import com.logichain.securite.Roles;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Gestion des acteurs et des rôles (la connexion elle-même est assurée par LoginServlet et AuthentificationService).
 * Les opérations d'administration exigent le rôle ADMIN (vérifié ici, en plus des filtres : défense en profondeur).
 */
@ApplicationScoped
@Transactional
public class ActeurService {

    private static final Journal LOG = Journal.de(ActeurService.class);
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    @Inject
    private ActeurRepository repository;

    @Inject
    private ContexteUtilisateur contexte;

    public ActeurService() { }

    public ActeurService(ActeurRepository repository, ContexteUtilisateur contexte) {
        this.repository = repository;
        this.contexte = contexte;
    }

    /** Utilisé par AuthFilter à chaque requête : un compte désactivé perd immédiatement l'accès. */
    public boolean estActif(Long id) { return repository.estActif(id); }

    // =====================================================================
    // Consultation (ADMIN)
    // =====================================================================

    public List<Acteur> lister() {
        exigerAdmin();
        return repository.tous();
    }

    public Acteur trouver(Long id) {
        exigerAdmin();
        return charger(id);
    }

    public List<Role> rolesDisponibles() {
        exigerAdmin();
        return repository.tousLesRoles();
    }

    public Set<Long> idsInactifs() {
        exigerAdmin();
        return repository.idsInactifs();
    }

    // =====================================================================
    // Gestion des acteurs (ADMIN)
    // =====================================================================

    public Acteur creer(String nom, String email, String motDePasse, String organisation, Set<String> codesRoles) {
        exigerAdmin();
        String n = validerNom(nom);
        String e = validerEmail(email);
        String o = validerOrganisation(organisation);
        PolitiqueMotDePasse.valider(motDePasse);
        if (repository.parEmail(e).isPresent()) {
            throw new ValidationException("Un acteur avec cet email existe déjà.");
        }
        Set<Role> roles = resoudreRoles(codesRoles);
        Acteur acteur = new Acteur(n, e, PasswordUtil.hash(motDePasse.toCharArray()), o);
        acteur.setRoles(roles);
        Acteur cree = repository.enregistrer(acteur);
        Journal.audit("ACTEUR_CREE", auteur(), "id=" + cree.getId() + " email=" + e + " roles=" + codes(roles));
        return cree;
    }

    public Acteur modifier(Long id, String nom, String email, String organisation) {
        exigerAdmin();
        Acteur acteur = charger(id);
        String n = validerNom(nom);
        String e = validerEmail(email);
        String o = validerOrganisation(organisation);
        repository.parEmail(e).filter(autre -> !autre.getId().equals(id)).ifPresent(autre -> {
            throw new ValidationException("Un autre acteur utilise déjà cet email.");
        });
        acteur.setNom(n);
        acteur.setEmail(e);
        acteur.setOrganisation(o);
        Acteur maj = repository.enregistrer(acteur);
        Journal.audit("ACTEUR_MODIFIE", auteur(), "id=" + id);
        return maj;
    }

    public Acteur definirRoles(Long id, Set<String> codesRoles) {
        exigerAdmin();
        Acteur acteur = charger(id);
        Set<Role> nouveaux = resoudreRoles(codesRoles);
        boolean etaitAdmin = acteur.possedeRole(Roles.ADMIN);
        boolean resteAdmin = nouveaux.stream().anyMatch(r -> Roles.ADMIN.equals(r.getCode()));
        if (etaitAdmin && !resteAdmin) {
            if (estMoi(id)) {
                throw new ValidationException("Vous ne pouvez pas vous retirer vous-même le rôle ADMIN.");
            }
            if (repository.estActif(id) && repository.compterAdminsActifs() <= 1) {
                throw new ValidationException("Impossible : ce compte est le dernier administrateur actif.");
            }
        }
        acteur.setRoles(nouveaux);
        Acteur maj = repository.enregistrer(acteur);
        Journal.audit("ACTEUR_ROLES", auteur(), "id=" + id + " roles=" + codes(nouveaux));
        return maj;
    }

    public void reinitialiserMotDePasse(Long id, String nouveauMotDePasse) {
        exigerAdmin();
        Acteur acteur = charger(id);
        PolitiqueMotDePasse.valider(nouveauMotDePasse);
        acteur.setMotDePasse(PasswordUtil.hash(nouveauMotDePasse.toCharArray()));
        repository.enregistrer(acteur);
        Journal.audit("ACTEUR_MOTDEPASSE", auteur(), "id=" + id);
    }

    public void definirActif(Long id, boolean actif) {
        exigerAdmin();
        Acteur acteur = charger(id);
        if (!actif) {
            if (estMoi(id)) throw new ValidationException("Vous ne pouvez pas désactiver votre propre compte.");
            if (acteur.possedeRole(Roles.ADMIN) && repository.estActif(id) && repository.compterAdminsActifs() <= 1) {
                throw new ValidationException("Impossible : ce compte est le dernier administrateur actif.");
            }
        }
        repository.definirActif(id, actif);
        Journal.audit(actif ? "ACTEUR_ACTIVE" : "ACTEUR_DESACTIVE", auteur(), "id=" + id);
    }

    public void supprimer(Long id) {
        exigerAdmin();
        Acteur acteur = charger(id);
        if (estMoi(id)) throw new ValidationException("Vous ne pouvez pas supprimer votre propre compte.");
        if (acteur.possedeRole(Roles.ADMIN) && repository.estActif(id) && repository.compterAdminsActifs() <= 1) {
            throw new ValidationException("Impossible : ce compte est le dernier administrateur actif.");
        }
        if (repository.compterEvenements(id) > 0) {
            throw new ValidationException(
                    "Cet acteur apparaît dans l'historique de traçabilité (immuable) : désactivez-le au lieu de le supprimer.");
        }
        repository.supprimer(acteur);
        Journal.audit("ACTEUR_SUPPRIME", auteur(), "id=" + id);
    }

    // =====================================================================
    // Utilitaires
    // =====================================================================

    private void exigerAdmin() {
        if (contexte == null || !contexte.estAdmin()) {
            Journal.audit("ACCES_REFUSE", auteur(), "opération d'administration des acteurs");
            throw new AccesInterditException("Opération réservée aux administrateurs.");
        }
    }

    private Acteur charger(Long id) {
        if (id == null) throw new ValidationException("Identifiant d'acteur manquant.");
        return repository.parId(id).orElseThrow(() -> new RessourceIntrouvableException("Acteur introuvable : " + id));
    }

    private boolean estMoi(Long id) { return id != null && id.equals(contexte.id()); }

    private String auteur() {
        Long id = contexte == null ? null : contexte.id();
        return id == null ? "anonyme" : "id=" + id;
    }

    private Set<Role> resoudreRoles(Set<String> codes) {
        if (codes == null || codes.isEmpty()) {
            throw new ValidationException("Au moins un rôle est obligatoire.");
        }
        Set<Role> roles = new LinkedHashSet<>();
        for (String brut : codes) {
            String code = Roles.normaliser(brut);
            if (!Roles.estValide(code)) throw new ValidationException("Rôle inconnu : " + brut);
            roles.add(repository.roleParCode(code)
                    .orElseThrow(() -> new ValidationException("Rôle absent de la base : " + code)));
        }
        return roles;
    }

    private static String validerNom(String nom) {
        String n = nom == null ? "" : nom.trim();
        if (n.isEmpty()) throw new ValidationException("Le nom est obligatoire.");
        if (n.length() > 120) throw new ValidationException("Le nom ne doit pas dépasser 120 caractères.");
        return n;
    }

    private static String validerEmail(String email) {
        String e = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (e.isEmpty()) throw new ValidationException("L'email est obligatoire.");
        if (e.length() > 150 || !EMAIL.matcher(e).matches()) throw new ValidationException("Email invalide.");
        return e;
    }

    private static String validerOrganisation(String organisation) {
        String o = organisation == null ? "" : organisation.trim();
        if (o.length() > 120) throw new ValidationException("L'organisation ne doit pas dépasser 120 caractères.");
        return o.isEmpty() ? null : o;
    }

    private static String codes(Set<Role> roles) {
        return roles.stream().map(Role::getCode).sorted().toList().toString();
    }
}
