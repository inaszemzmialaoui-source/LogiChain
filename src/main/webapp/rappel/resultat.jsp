<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Attributs attendus : incident (Incident), numeroLotOrigine, dateIncident, resultat (ResultatRappelDto),
     peutCloturer (boolean), message, erreur --%>
<jsp:include page="/WEB-INF/header.jspf"/>
<div class="container page-container">
    <h1 class="h3 mb-4">Résultat du rappel</h1>

    <c:if test="${not empty message}">
        <div class="alert alert-success" role="alert"><c:out value="${message}"/></div>
    </c:if>
    <c:if test="${not empty erreur}">
        <div class="alert alert-danger" role="alert"><c:out value="${erreur}"/></div>
    </c:if>

    <div class="card-custom mb-4">
        <div class="card-body">
            <p class="mb-1">
                <strong>Lot d'origine :</strong> <c:out value="${numeroLotOrigine}"/>
                <span class="badge ${incident.statut == 'OUVERT' ? 'badge rounded-pill bg-danger' : 'bg-secondary'} ms-2">
          <c:out value="${incident.statut}"/>
        </span>
            </p>
            <p class="mb-1 text-muted">Déclaré le <c:out value="${dateIncident}"/></p>
            <p class="mb-0"><c:out value="${incident.description}"/></p>
        </div>
    </div>

    <c:if test="${incident.statut == 'OUVERT' && peutCloturer}">
        <form method="post" action="${pageContext.request.contextPath}/rappel/cloturer" class="mb-4"
              onsubmit="return confirm('Clôturer cet incident ? Le badge Rappel disparaîtra de la page des clients concernés.');">
            <input type="hidden" name="incidentId" value="${incident.id}">
            <button type="submit" class="btn btn-outline-danger rounded-pill px-4">Clôturer l'incident</button>
        </form>
    </c:if>

    <c:choose>
        <c:when test="${empty resultat.clients}">
            <div class="text-center my-5 py-5">
                <div class="mb-3">
                    <!-- Vous pouvez insérer une icône SVG ici ou une image -->
                    <svg xmlns="http://www.w3.org/2000/svg" width="64" height="64" fill="#ccc" class="bi bi-box-seam" viewBox="0 0 16 16"><path d="M8.186 1.113a.5.5 0 0 0-.372 0L1.846 3.5l2.404.961L10.404 2l-2.218-.887zm3.564 1.426L5.596 5 8 5.961 14.154 3.5l-2.404-.961zm3.25 1.7-6.5 2.6v7.922l6.5-2.6V4.24zM7.5 14.762V6.838L1 4.239v7.923l6.5 2.6zM7.443.184a1.5 1.5 0 0 1 1.114 0l7.129 2.852A.5.5 0 0 1 16 .5v10.5a.5.5 0 0 1-.308.462l-7.5 3a.5.5 0 0 1-.384 0l-7.5-3A.5.5 0 0 1 0 11V.5a.5.5 0 0 1 .308-.462l7.135-2.854z"/></svg>
                </div>
                <h5 class="fw-bold">Aucune donnée pour le moment</h5>
                <p class="text-muted">Aucun client n'a reçu de lot concerné par cet incident.</p>
            </div>
<%--            <p class="text-muted">Aucun client n'a reçu de lot concerné par cet incident.</p>--%>
        </c:when>
        <c:otherwise>
            <p class="fw-bold mb-1">
                <c:out value="${resultat.nombreClients}"/> client(s) concerné(s) pour
                <c:out value="${resultat.nombreLots}"/> lot(s)
            </p>
            <p class="text-muted small">Recherche effectuée en <c:out value="${resultat.tempsRechercheMs}"/> ms</p>

            <c:forEach var="client" items="${resultat.clients}">
                <table class="table table-custom align-middle">
                    <table class="table table-bordered bg-white">
                        <caption class="caption-top">
                            <c:out value="${client.nom}"/> (<c:out value="${client.email}"/>)
                        </caption>
                        <thead>
                        <tr>
                            <th scope="col">Lot livré</th><th scope="col">Produit</th>
                            <th scope="col">Quantité</th><th scope="col">Date</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="ligne" items="${client.livraisons}">
                            <tr>
                                <td><c:out value="${ligne.numeroLot}"/></td>
                                <td><c:out value="${ligne.produitNom}"/></td>
                                <td><c:out value="${ligne.quantite}"/></td>
                                <td><c:out value="${ligne.dateLivraison}" default="-"/></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:forEach>
        </c:otherwise>
    </c:choose>

    <a href="${pageContext.request.contextPath}/rappel/declarer" class="btn btn-outline-secondary">Déclarer un autre incident</a>
</div>
<jsp:include page="/WEB-INF/footer.jspf"/>