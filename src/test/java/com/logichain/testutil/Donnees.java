package com.logichain.testutil;

import com.logichain.entity.Acteur;
import com.logichain.entity.Role;
import com.logichain.service.PasswordUtil;

import java.lang.reflect.Field;
import java.util.LinkedHashSet;
import java.util.Set;

/** Fabrique d'acteurs et de rôles pour les tests (les identifiants sont posés par réflexion : pas de setter en A). */
public final class Donnees {

    /** Hachage 600 000 itérations ≈ 0,2 s : calculé une seule fois pour tous les tests. */
    public static final String HASH_DEMO = PasswordUtil.hash("demo".toCharArray());

    private Donnees() { }

    public static Role role(long id, String code) {
        Role r = new Role();
        r.setCode(code);
        poserId(r, id);
        return r;
    }

    public static Acteur acteur(long id, String nom, String email, String... codesRoles) {
        Acteur a = new Acteur(nom, email, HASH_DEMO, "Org " + nom);
        Set<Role> roles = new LinkedHashSet<>();
        long n = 100;
        for (String c : codesRoles) roles.add(role(n++, c));
        a.setRoles(roles);
        poserId(a, id);
        return a;
    }

    static void poserId(Object entite, long id) {
        try {
            Field f = entite.getClass().getDeclaredField("id");
            f.setAccessible(true);
            f.set(entite, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    public static void changerId(Object entite, long id) { poserId(entite, id); }
}
