<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/partiec/header-c.jspf"/>
<c:if test="${not empty message}">
    <input type="hidden" id="hiddenSuccessMsg" value="<c:out value='${message}'/>">
</c:if>
<c:if test="${not empty erreur}">
    <input type="hidden" id="hiddenErrorMsg" value="<c:out value='${erreur}'/>">
</c:if>

<div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
    <h1 class="h3 fw-bold mb-0">Résultat du rappel</h1>
    <a href="${pageContext.request.contextPath}/rappel/declarer" class="btn btn-outline-secondary rounded-pill px-4">
        Déclarer un autre incident
    </a>
</div>

<div class="card-custom mb-4">
    <div class="d-flex flex-wrap justify-content-between align-items-start gap-3">
        <div>
            <p class="mb-2">
                <strong>Lot d'origine :</strong> <c:out value="${numeroLotOrigine}"/>
                <span class="badge ${incident.statut == 'OUVERT' ? 'bg-danger' : 'bg-secondary'} ms-2">
                    <c:out value="${incident.statut}"/>
                </span>
            </p>
            <p class="mb-2 text-muted small">Déclaré le <c:out value="${dateIncident}"/></p>
            <p class="mb-0"><c:out value="${incident.description}"/></p>
        </div>

        <c:if test="${incident.statut == 'OUVERT' && peutCloturer}">
            <form id="formCloture" method="post" action="${pageContext.request.contextPath}/rappel/cloturer" class="m-0">
                <input type="hidden" name="incidentId" value="${incident.id}">
                <button type="submit" class="btn btn-danger mt-0">Clôturer l'incident</button>
            </form>
        </c:if>
    </div>
</div>

<c:choose>
    <c:when test="${empty resultat.clients}">
        <div class="card-custom text-center py-5">
            <h5 class="fw-bold mb-2">Aucune donnée pour le moment</h5>
            <p class="text-muted mb-0">Aucun client n'a reçu de lot concerné par cet incident.</p>
        </div>
    </c:when>
    <c:otherwise>
        <div class="d-flex flex-wrap justify-content-between align-items-center mb-3">
            <p class="fw-bold mb-0">
                <c:out value="${resultat.nombreClients}"/> client(s) concerné(s) pour
                <c:out value="${resultat.nombreLots}"/> lot(s)
            </p>
            <p class="text-muted small mb-0">
                Recherche effectuée en <c:out value="${resultat.tempsRechercheMs}"/> ms
            </p>
        </div>

        <c:forEach var="client" items="${resultat.clients}">
            <div class="table-responsive mb-4">
                <div class="d-flex flex-wrap justify-content-between align-items-center px-2 pt-1 pb-3 border-bottom mb-2">
                    <span class="fw-bold fs-6"><c:out value="${client.nom}"/></span>
                    <span class="text-muted small"><c:out value="${client.email}"/></span>
                </div>

                <table class="table table-custom align-middle mb-0">
                    <thead>
                    <tr>
                        <th scope="col">Lot livré</th>
                        <th scope="col">Produit</th>
                        <th scope="col">Quantité</th>
                        <th scope="col">Date</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="ligne" items="${client.livraisons}">
                        <tr>
                            <td class="fw-semibold"><c:out value="${ligne.numeroLot}"/></td>
                            <td><c:out value="${ligne.produitNom}"/></td>
                            <td><c:out value="${ligne.quantite}"/></td>
                            <td class="text-muted"><c:out value="${ligne.dateLivraison}" default="-"/></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:forEach>
    </c:otherwise>
</c:choose>

<script>
    document.addEventListener("DOMContentLoaded", function() {
        const form = document.getElementById('formCloture');
        if (form) {
            form.addEventListener('submit', function(e) {
                e.preventDefault();
                Swal.fire({
                    title: 'Clôturer cet incident ?',
                    text: "Le badge Rappel disparaîtra de la page des clients concernés.",
                    icon: 'warning',
                    showCancelButton: true,
                    confirmButtonColor: '#0F5C4A',
                    cancelButtonColor: '#C2461F',
                    confirmButtonText: 'Oui, clôturer',
                    cancelButtonText: 'Annuler'
                }).then((result) => {
                    if (result.isConfirmed) {
                        form.submit();
                    }
                });
            });
        }
    });
</script>
<jsp:include page="/WEB-INF/footer.jspf"/>