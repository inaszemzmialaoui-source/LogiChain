package com.logichain.filter;

import com.logichain.common.Journal;
import com.logichain.entity.Acteur;
import com.logichain.securite.Chemins;
import com.logichain.securite.Portee;
import com.logichain.securite.SessionActeur;
import com.logichain.service.PorteeService;
import jakarta.inject.Inject;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Restreint les lots visibles selon la portée de l'acteur (ex. un transporteur ne voit que ses lots),
 * SANS modifier le code de la partie A :
 * <ul>
 *   <li>requêtes directes avec un paramètre lotId / lotComposantId hors portée : 403 ;</li>
 *   <li>forward des servlets de A vers les JSP de liste : l'attribut « lots » est filtré et les compteurs du
 *       tableau de bord (totalLots, lotsFabriques, lotsEnTransit, lotsEnStock, lotsLivres) sont recalculés.</li>
 * </ul>
 * Cette technique dépend des noms d'attributs posés par LotServlet. Une solution plus directe consiste à appliquer
 * PorteeService dans LotServlet et HistoriqueServlet ; les deux approches donnent le même résultat.
 */
@WebFilter(filterName = "PorteeFilter",
        urlPatterns = {"/lots", "/lots/*", "/transport/*", "/entrepot/*"},
        dispatcherTypes = {DispatcherType.REQUEST, DispatcherType.FORWARD})
public class PorteeFilter implements Filter {

    private static final Journal LOG = Journal.de(PorteeFilter.class);
    private static final Set<String> JSP_LISTES = Set.of("/lots/liste.jsp", "/lots/historique-general.jsp");
    private static final List<String> PARAMETRES_LOT = List.of("lotId", "lotComposantId");

    @Inject
    private PorteeService porteeService;

    public PorteeFilter() { }

    public PorteeFilter(PorteeService porteeService) { this.porteeService = porteeService; }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        Acteur acteur = SessionActeur.lire(req.getSession(false));
        if (acteur == null) {                       // AuthFilter est censé l'avoir déjà redirigé : on échoue fermé
            ReponsesSecurite.versConnexion(req, res);
            return;
        }
        Portee portee = porteeService.porteeLots(acteur);
        if (portee.isTous()) {
            chain.doFilter(request, response);
            return;
        }
        if (req.getDispatcherType() == DispatcherType.FORWARD) {
            if (JSP_LISTES.contains(Chemins.chemin(req))) restreindreListe(req, portee);
            chain.doFilter(request, response);
            return;
        }
        for (String nom : PARAMETRES_LOT) {
            Long lotId = lireLong(req.getParameter(nom));
            if (lotId != null && !portee.contient(lotId)) {
                Journal.audit("PORTEE_REFUSEE", "id=" + acteur.getId(), Chemins.chemin(req) + " " + nom + "=" + lotId);
                ReponsesSecurite.interdit(res);
                return;
            }
        }
        chain.doFilter(request, response);
    }

    private void restreindreListe(HttpServletRequest req, Portee portee) {
        Object brut = req.getAttribute("lots");
        if (brut instanceof Collection<?> lots) {
            List<Object> visibles = new ArrayList<>();
            for (Object lot : lots) {
                if (portee.contient(idDe(lot))) visibles.add(lot);
            }
            req.setAttribute("lots", visibles);
        }
        if (req.getAttribute("totalLots") != null) {
            Map<String, Long> parEtat = porteeService.compterParEtat(portee);
            req.setAttribute("totalLots", parEtat.values().stream().mapToLong(Long::longValue).sum());
            req.setAttribute("lotsFabriques", parEtat.getOrDefault("FABRIQUE", 0L));
            req.setAttribute("lotsEnTransit", parEtat.getOrDefault("EN_TRANSIT", 0L));
            req.setAttribute("lotsEnStock", parEtat.getOrDefault("EN_STOCK", 0L));
            req.setAttribute("lotsLivres", parEtat.getOrDefault("LIVRE", 0L));
        }
    }

    /** Lecture de getId() par réflexion : le filtre ne dépend pas de la classe Lot de la partie A. */
    private static Long idDe(Object lot) {
        try {
            Object id = lot.getClass().getMethod("getId").invoke(lot);
            return id instanceof Number n ? n.longValue() : null;
        } catch (ReflectiveOperationException e) {
            LOG.avertissement("Élément de liste sans getId() : exclu par précaution");
            return null;
        }
    }

    private static Long lireLong(String brut) {
        if (brut == null || brut.isBlank()) return null;
        try { return Long.valueOf(brut.trim()); } catch (NumberFormatException e) { return null; }
    }
}
