package com.logichain.securite;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;

/**
 * Politique d'accès par chemin, chargée depuis {@code logichain-acces.properties}.
 * Règle la plus spécifique (préfixe le plus long) gagne. Un chemin sans règle est accessible à tout acteur connecté.
 * Une règle {@code /produits} couvre {@code /produits}, {@code /produits/...} et {@code /produits.jsp}.
 */
public final class PolitiqueAcces {

    public static final String RESSOURCE = "logichain-acces.properties";

    private final Set<String> publicsExacts = new LinkedHashSet<>();
    private final List<String> publicsPrefixes = new ArrayList<>();
    private final List<String[]> regles = new ArrayList<>();       // {chemin, rôles séparés par ,}
    private final List<ItemMenu> menu = new ArrayList<>();

    private PolitiqueAcces() { }

    public static PolitiqueAcces parDefaut() {
        try (InputStream in = PolitiqueAcces.class.getClassLoader().getResourceAsStream(RESSOURCE)) {
            if (in == null) throw new IllegalStateException("Ressource introuvable : " + RESSOURCE);
            Properties p = new Properties();
            try (Reader r = new InputStreamReader(in, StandardCharsets.UTF_8)) { p.load(r); }
            return depuis(p);
        } catch (IOException e) {
            throw new IllegalStateException("Lecture impossible : " + RESSOURCE, e);
        }
    }

    public static PolitiqueAcces depuis(Properties p) {
        PolitiqueAcces pol = new PolitiqueAcces();
        for (String s : liste(p.getProperty("public.exacts"))) pol.publicsExacts.add(normaliser(s));
        for (String s : liste(p.getProperty("public.prefixes"))) {
            String n = normaliser(s);
            pol.publicsPrefixes.add(n.endsWith("/") ? n : n + "/");
        }
        TreeMap<String, String> triees = new TreeMap<>();
        for (String cle : p.stringPropertyNames()) {
            if (cle.startsWith("regle.")) triees.put(cle, p.getProperty(cle));
        }
        for (String valeur : triees.values()) {
            String[] morceaux = valeur.split("\\|", -1);
            if (morceaux.length != 2) throw new IllegalArgumentException("Règle invalide : " + valeur);
            pol.regles.add(new String[]{normaliser(morceaux[0].trim()), morceaux[1].trim()});
        }
        pol.regles.sort(Comparator.comparingInt((String[] r) -> r[0].length()).reversed());
        TreeMap<String, String> menus = new TreeMap<>(Comparator.comparingInt(PolitiqueAcces::numero));
        for (String cle : p.stringPropertyNames()) {
            if (cle.startsWith("menu.")) menus.put(cle, p.getProperty(cle));
        }
        for (String valeur : menus.values()) {
            String[] m = valeur.split("\\|", -1);
            if (m.length < 3) throw new IllegalArgumentException("Entrée de menu invalide : " + valeur);
            Set<String> roles = new LinkedHashSet<>();
            if (!m[2].trim().equals("*")) {
                for (String r : liste(m[2])) roles.add(Roles.normaliser(r));
            }
            pol.menu.add(new ItemMenu(m[0].trim(), m[1].trim(), roles, m.length > 3 ? m[3].trim() : ""));
        }
        return pol;
    }

    public boolean estPublic(String chemin) {
        String n = normaliser(chemin);
        if (publicsExacts.contains(n)) return true;
        for (String pre : publicsPrefixes) {
            if (n.startsWith(pre)) return true;
        }
        return false;
    }

    /** Rôles autorisés pour ce chemin ; vide si aucune restriction particulière. */
    public Optional<Set<String>> rolesRequis(String chemin) {
        String n = normaliser(chemin);
        for (String[] r : regles) {
            if (correspond(r[0], n)) {
                Set<String> roles = new LinkedHashSet<>();
                for (String c : liste(r[1])) roles.add(Roles.normaliser(c));
                return Optional.of(roles);
            }
        }
        return Optional.empty();
    }

    /** true si l'un des rôles fournis ouvre l'accès au chemin (les chemins publics sont toujours ouverts). */
    public boolean autorise(Collection<String> rolesActeur, String chemin) {
        if (estPublic(chemin)) return true;
        Optional<Set<String>> requis = rolesRequis(chemin);
        if (requis.isEmpty()) return true;
        if (rolesActeur == null) return false;
        for (String role : rolesActeur) {
            if (requis.get().contains(Roles.normaliser(role))) return true;
        }
        return false;
    }

    public List<ItemMenu> menuPour(Collection<String> rolesActeur) {
        List<ItemMenu> visibles = new ArrayList<>();
        for (ItemMenu item : menu) {
            if (item.getRoles().isEmpty() || (rolesActeur != null && rolesActeur.stream()
                    .anyMatch(r -> item.getRoles().contains(Roles.normaliser(r))))) {
                visibles.add(item);
            }
        }
        return visibles;
    }

    private static boolean correspond(String regle, String chemin) {
        return chemin.equals(regle) || chemin.startsWith(regle + "/") || chemin.startsWith(regle + ".");
    }

    private static int numero(String cle) {
        try { return Integer.parseInt(cle.substring(cle.indexOf('.') + 1)); }
        catch (NumberFormatException e) { return Integer.MAX_VALUE; }
    }

    private static List<String> liste(String valeur) {
        List<String> res = new ArrayList<>();
        if (valeur == null) return res;
        for (String s : valeur.split(",")) {
            if (!s.isBlank()) res.add(s.trim());
        }
        return res;
    }

    public static String normaliser(String chemin) { return Chemins.normaliser(chemin); }
}
