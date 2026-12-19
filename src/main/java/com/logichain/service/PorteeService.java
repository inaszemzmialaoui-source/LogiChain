package com.logichain.service;

import com.logichain.common.Journal;
import com.logichain.dao.PorteeRepository;
import com.logichain.entity.Acteur;
import com.logichain.securite.PolitiqueAcces;
import com.logichain.securite.Portee;
import com.logichain.securite.Roles;
import com.logichain.securite.SessionActeur;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Autorisations et restriction des données selon le rôle.
 * <ul>
 *   <li>ADMIN, GESTIONNAIRE, ENTREPOT, FOURNISSEUR : tous les lots (le modèle de données ne relie pas un lot
 *       à un fournisseur ou à un entrepôt précis).</li>
 *   <li>TRANSPORTEUR : lots qu'il a pris en charge (+ lots FABRIQUE à prendre en charge, désactivable).</li>
 *   <li>CLIENT : lots qui lui ont été livrés.</li>
 *   <li>Rôles cumulés : union des portées. Aucun rôle reconnu : aucun lot.</li>
 * </ul>
 */
@ApplicationScoped
public class PorteeService {

    /** Propriété système : false = un transporteur ne voit que les lots qu'il a déjà pris en charge. */
    public static final String PROP_LOTS_A_PRENDRE = "logichain.portee.transporteur.fabriques";

    private static final Journal LOG = Journal.de(PorteeService.class);
    private static final Set<String> ROLES_VOYANT_TOUT =
            Set.of(Roles.ADMIN, Roles.GESTIONNAIRE, Roles.ENTREPOT, Roles.FOURNISSEUR);

    @Inject
    private PorteeRepository repository;

    private PolitiqueAcces politique = PolitiqueAcces.parDefaut();

    public PorteeService() { }

    public PorteeService(PorteeRepository repository, PolitiqueAcces politique) {
        this.repository = repository;
        this.politique = politique;
    }

    // ---------- autorisation par chemin ----------

    public boolean peutAcceder(Collection<String> rolesActeur, String chemin) {
        return politique.autorise(rolesActeur, chemin);
    }

    public boolean estPublic(String chemin) { return politique.estPublic(chemin); }

    public List<com.logichain.securite.ItemMenu> menuPour(Collection<String> rolesActeur) {
        return politique.menuPour(rolesActeur);
    }

    // ---------- portée des données ----------

    public Portee porteeLots(Acteur acteur) {
        if (acteur == null) return Portee.limitee(Set.of());
        return porteeLots(SessionActeur.codesRoles(acteur), acteur.getId());
    }

    public Portee porteeLots(Set<String> roles, Long acteurId) {
        for (String r : roles) {
            if (ROLES_VOYANT_TOUT.contains(r)) return Portee.toutes();
        }
        Set<Long> ids = new HashSet<>();
        try {
            if (roles.contains(Roles.TRANSPORTEUR)) {
                ids.addAll(repository.lotsDuTransporteur(acteurId, lotsAPrendreInclus()));
            }
            if (roles.contains(Roles.CLIENT)) {
                ids.addAll(repository.lotsDuClient(acteurId));
            }
        } catch (RuntimeException e) {
            // Échec fermé : en cas d'erreur de lecture, l'acteur ne voit rien plutôt que tout.
            LOG.erreur("Calcul de la portée impossible pour l'acteur " + acteurId, e);
            return Portee.limitee(Set.of());
        }
        return Portee.limitee(ids);
    }

    public boolean peutVoirLot(Acteur acteur, Long lotId) { return porteeLots(acteur).contient(lotId); }

    /** Statistiques par état (clés : FABRIQUE, EN_TRANSIT...) pour une portée restreinte. */
    public Map<String, Long> compterParEtat(Portee portee) {
        return repository.compterParEtat(portee.getIds());
    }

    private static boolean lotsAPrendreInclus() {
        return !"false".equalsIgnoreCase(System.getProperty(PROP_LOTS_A_PRENDRE, "true"));
    }
}
