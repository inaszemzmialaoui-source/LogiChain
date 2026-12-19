package com.logichain.testutil;

import com.logichain.common.ValidationException;
import com.logichain.dao.ActeurRepository;
import com.logichain.entity.Acteur;
import com.logichain.entity.Role;
import com.logichain.securite.Roles;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Dépôt en mémoire : permet de tester ActeurService sans base de données. */
public class ActeurRepositoryMemoire implements ActeurRepository {

    public final Map<Long, Acteur> acteurs = new LinkedHashMap<>();
    public final Map<String, Role> roles = new LinkedHashMap<>();
    public final Set<Long> inactifs = new HashSet<>();
    public final Set<Long> avecEvenements = new HashSet<>();
    private long prochainId = 1;

    public ActeurRepositoryMemoire() {
        long id = 1;
        for (String code : Roles.TOUS) roles.put(code, Donnees.role(id++, code));
    }

    /** Ajoute un acteur déjà prêt (mot de passe « demo ») avec ces rôles. */
    public Acteur ajouter(String nom, String email, String... codes) {
        Acteur a = new Acteur(nom, email, Donnees.HASH_DEMO, "Org");
        Set<Role> rs = new java.util.LinkedHashSet<>();
        for (String c : codes) rs.add(roles.get(c));
        a.setRoles(rs);
        return enregistrer(a);
    }

    @Override public List<Acteur> tous() { return new ArrayList<>(acteurs.values()); }
    @Override public Optional<Acteur> parId(Long id) { return Optional.ofNullable(acteurs.get(id)); }
    @Override public Optional<Acteur> parEmail(String email) {
        return acteurs.values().stream().filter(a -> a.getEmail().equalsIgnoreCase(email.trim())).findFirst();
    }
    @Override public List<Role> tousLesRoles() { return new ArrayList<>(roles.values()); }
    @Override public Optional<Role> roleParCode(String code) { return Optional.ofNullable(roles.get(code)); }

    @Override public Acteur enregistrer(Acteur a) {
        if (a.getId() == null) Donnees.changerId(a, prochainId++);
        acteurs.put(a.getId(), a);
        return a;
    }

    @Override public void supprimer(Acteur a) { acteurs.remove(a.getId()); }
    @Override public boolean estActif(Long id) { return acteurs.containsKey(id) && !inactifs.contains(id); }
    @Override public void definirActif(Long id, boolean actif) { if (actif) inactifs.remove(id); else inactifs.add(id); }
    @Override public Set<Long> idsInactifs() { return new HashSet<>(inactifs); }

    @Override public long compterAdminsActifs() {
        return acteurs.values().stream().filter(a -> a.possedeRole(Roles.ADMIN) && estActif(a.getId())).count();
    }

    @Override public long compterEvenements(Long acteurId) { return avecEvenements.contains(acteurId) ? 3 : 0; }
}
