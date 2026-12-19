package com.logichain.common;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Paramètres de connexion à la base PostgreSQL (Neon), lus UNIQUEMENT dans les variables d'environnement
 * DB_HOST, DB_PORT, DB_NAME, DB_USERNAME, DB_PASSWORD, DB_SSL_MODE. Aucun identifiant n'est écrit dans le code.
 *
 * <p>Dans l'application déployée, la connexion est portée par le datasource WildFly {@code LogiChainDS}
 * (voir wildfly/add-datasource-neon.cli, qui lit les mêmes variables). Cette classe sert aux outils et aux tests
 * de base de données exécutés depuis l'IDE ou Maven ; elle n'a besoin que du JDK (le pilote PostgreSQL est
 * chargé à l'exécution par {@link DriverManager}).
 *
 * <p>Le mot de passe n'apparaît jamais dans {@link #toString()}, dans l'URL JDBC ni dans les messages d'erreur.
 */
public final class ConfigurationBase {

    public static final String DB_HOST = "DB_HOST";
    public static final String DB_PORT = "DB_PORT";
    public static final String DB_NAME = "DB_NAME";
    public static final String DB_USERNAME = "DB_USERNAME";
    public static final String DB_PASSWORD = "DB_PASSWORD";
    public static final String DB_SSL_MODE = "DB_SSL_MODE";

    public static final int PORT_PAR_DEFAUT = 5432;
    public static final String SSL_PAR_DEFAUT = "require";

    /** Neon n'accepte que les connexions TLS : les modes sans chiffrement (disable, allow, prefer) sont refusés. */
    private static final Set<String> MODES_SSL_ACCEPTES = Set.of("require", "verify-ca", "verify-full");
    private static final Pattern HOTE = Pattern.compile("^[A-Za-z0-9]([A-Za-z0-9.-]{0,251}[A-Za-z0-9])?$");
    private static final Pattern NOM_BASE = Pattern.compile("^[A-Za-z0-9_$-]{1,63}$");

    private final String hote;
    private final int port;
    private final String nomBase;
    private final String utilisateur;
    private final String motDePasse;
    private final String modeSsl;

    private ConfigurationBase(String hote, int port, String nomBase, String utilisateur, String motDePasse, String modeSsl) {
        this.hote = hote;
        this.port = port;
        this.nomBase = nomBase;
        this.utilisateur = utilisateur;
        this.motDePasse = motDePasse;
        this.modeSsl = modeSsl;
    }

    /** true si les quatre variables obligatoires (hôte, base, utilisateur, mot de passe) sont renseignées. */
    public static boolean estDefinie(Map<String, String> environnement) {
        return manquantes(environnement).isEmpty();
    }

    /** Noms (jamais les valeurs) des variables obligatoires absentes ou vides. */
    public static List<String> manquantes(Map<String, String> environnement) {
        List<String> absentes = new ArrayList<>();
        for (String nom : new String[]{DB_HOST, DB_NAME, DB_USERNAME, DB_PASSWORD}) {
            String v = environnement.get(nom);
            if (v == null || v.isBlank()) absentes.add(nom);
        }
        return absentes;
    }

    public static ConfigurationBase depuisEnvironnement() { return depuis(System.getenv()); }

    /**
     * @throws ValidationException variable manquante ou valeur invalide (le message ne contient jamais le mot de passe)
     */
    public static ConfigurationBase depuis(Map<String, String> env) {
        List<String> absentes = manquantes(env);
        if (!absentes.isEmpty()) {
            throw new ValidationException("Variables d'environnement manquantes : " + String.join(", ", absentes)
                    + ". Copiez .env.example vers .env et renseignez les valeurs de votre projet Neon.");
        }
        String hote = env.get(DB_HOST).trim();
        if (!HOTE.matcher(hote).matches()) {
            throw new ValidationException(DB_HOST + " invalide : indiquez uniquement le nom d'hôte (sans https://, sans port, sans chemin).");
        }
        int port = PORT_PAR_DEFAUT;
        String portBrut = env.get(DB_PORT);
        if (portBrut != null && !portBrut.isBlank()) {
            try {
                port = Integer.parseInt(portBrut.trim());
            } catch (NumberFormatException e) {
                throw new ValidationException(DB_PORT + " invalide : un nombre est attendu.");
            }
            if (port < 1 || port > 65535) throw new ValidationException(DB_PORT + " hors limites (1 à 65535).");
        }
        String nomBase = env.get(DB_NAME).trim();
        if (!NOM_BASE.matcher(nomBase).matches()) {
            throw new ValidationException(DB_NAME + " invalide (63 caractères maximum : lettres, chiffres, _ - $).");
        }
        String utilisateur = env.get(DB_USERNAME).trim();
        String motDePasse = env.get(DB_PASSWORD);
        if (utilisateur.chars().anyMatch(Character::isISOControl) || motDePasse.chars().anyMatch(Character::isISOControl)) {
            throw new ValidationException(DB_USERNAME + " ou " + DB_PASSWORD + " contient un caractère de contrôle.");
        }
        String mode = env.get(DB_SSL_MODE);
        mode = (mode == null || mode.isBlank()) ? SSL_PAR_DEFAUT : mode.trim().toLowerCase(java.util.Locale.ROOT);
        if (!MODES_SSL_ACCEPTES.contains(mode)) {
            throw new ValidationException(DB_SSL_MODE + " doit valoir require, verify-ca ou verify-full (Neon impose TLS).");
        }
        return new ConfigurationBase(hote, port, nomBase, utilisateur, motDePasse, mode);
    }

    public String getHote() { return hote; }
    public int getPort() { return port; }
    public String getNomBase() { return nomBase; }
    public String getUtilisateur() { return utilisateur; }
    public String getModeSsl() { return modeSsl; }

    /** URL JDBC SANS identifiants : jdbc:postgresql://hôte:port/base?sslmode=...&connectTimeout=15&ApplicationName=... */
    public String urlJdbc() {
        return "jdbc:postgresql://" + hote + ":" + port + "/" + nomBase
                + "?sslmode=" + modeSsl + "&connectTimeout=15&ApplicationName=LogiChain";
    }

    /**
     * Ouvre une connexion (le pilote org.postgresql doit être dans le classpath).
     * Le premier appel après une période d'inactivité peut durer quelques secondes : Neon réveille son calcul.
     */
    public Connection connecter() throws SQLException {
        return DriverManager.getConnection(urlJdbc(), utilisateur, motDePasse);
    }

    @Override
    public String toString() {
        return "ConfigurationBase{hote=" + hote + ", port=" + port + ", base=" + nomBase
                + ", utilisateur=" + utilisateur + ", motDePasse=********, sslmode=" + modeSsl + "}";
    }
}
