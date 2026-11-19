<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Attributs attendus : incident (Incident), numeroLotOrigine, dateIncident, resultat (ResultatRappelDto),
     peutCloturer (boolean), message, erreur --%>
<jsp:include page="/WEB-INF/header.jspf"/>
<div class="container my-4">
    <h1 class="h3 mb-4">Résultat du rappel</h1>

    <c:if test="${not empty message}">
        <div class="alert alert-success" role="alert"><c:out value="${message}"/></div>
    </c:if>
    <c:if test="${not empty erreur}">
        <div class="alert alert-danger" role="alert"><c:out value="${erreur}"/></div>
    </c:if>

    <div class="card mb-4">
        <div class="card-body">
            <p class="mb-1">
                <strong>Lot d'origine :</strong> <c:out value="${numeroLotOrigine}"/>
                <span class="badge ${incident.statut == 'OUVERT' ? 'text-bg-danger' : 'text-bg-secondary'} ms-2">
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
            <button type="submit" class="btn btn-outline-danger">Clôturer l'incident</button>
        </form>
    </c:if>

    <c:choose>
        <c:when test="${empty resultat.clients}">
            <p class="text-muted">Aucun client n'a reçu de lot concerné par cet incident.</p>
        </c:when>
        <c:otherwise>
            <p class="fw-bold mb-1">
                <c:out value="${resultat.nombreClients}"/> client(s) concerné(s) pour
                <c:out value="${resultat.nombreLots}"/> lot(s)
            </p>
            <p class="text-muted small">Recherche effectuée en <c:out value="${resultat.tempsRechercheMs}"/> ms</p>

            <c:forEach var="client" items="${resultat.clients}">
                <div class="table-responsive mb-4">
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