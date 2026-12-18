package com.logichain.securite;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

/** Ensemble des lots qu'un acteur a le droit de voir : « tous » ou une liste fermée d'identifiants. */
public final class Portee {

    private static final Portee TOUTES = new Portee(true, Collections.emptySet());

    private final boolean tous;
    private final Set<Long> ids;

    private Portee(boolean tous, Set<Long> ids) {
        this.tous = tous;
        this.ids = ids;
    }

    public static Portee toutes() { return TOUTES; }

    public static Portee limitee(Collection<Long> ids) {
        return new Portee(false, Collections.unmodifiableSet(new HashSet<>(ids)));
    }

    public boolean isTous() { return tous; }

    public Set<Long> getIds() { return ids; }

    public boolean contient(Long lotId) { return tous || (lotId != null && ids.contains(lotId)); }

    public <T> List<T> filtrer(Collection<T> elements, Function<T, Long> extracteurId) {
        List<T> res = new ArrayList<>();
        if (elements == null) return res;
        for (T e : elements) {
            if (tous || contient(extracteurId.apply(e))) res.add(e);
        }
        return res;
    }
}
