<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Attributs attendus : lot (LotResumeDto), composants (ComposantDto), lotsDisponibles (LotChoixDto),
     erreur, message, lotComposantIdSaisi, quantiteSaisie --%>
<jsp:include page="/WEB-INF/header.jspf"/>
<div class="container my-4">
    <h1 class="h3 mb-4">Composition du lot <c:out value="${lot.numeroLot}"/></h1>

    <div class="card mb-4">
        <div class="card-body">
            <span class="me-4"><strong>Produit :</strong> <c:out value="${lot.produitNom}"/></span>
            <span><strong>Quantité :</strong> <c:out value="${lot.quantite}"/></span>
        </div>
    </div>

    <c:if test="${not empty message}">
        <div class="alert alert-success" role="alert"><c:out value="${message}"/></div>
    </c:if>

    <h2 class="h5">Composants enregistrés</h2>
    <c:choose>
        <c:when test="${empty composants}">
            <p class="text-muted">Aucun composant enregistré.</p>
        </c:when>
        <c:otherwise>
            <div class="table-responsive mb-4">
                <table class="table table-bordered bg-white">
                    <caption class="caption-top">Lots utilisés pour fabriquer ce lot</caption>
                    <thead>
                    <tr><th scope="col">Lot composant</th><th scope="col">Produit</th><th scope="col">Quantité utilisée</th></tr>
                    </thead>
                    <tbody>
                    <c:forEach var="composant" items="${composants}">
                        <tr>
                            <td><c:out value="${composant.numeroLot}"/></td>
                            <td><c:out value="${composant.produitNom}"/></td>
                            <td><c:out value="${composant.quantiteUtilisee}"/></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>

    <%-- Pas de bouton de suppression : une composition sert au calcul des rappels --%>

    <c:if test="${not empty erreur}">
        <div class="alert alert-danger" role="alert"><c:out value="${erreur}"/></div>
    </c:if>

    <h2 class="h5">Ajouter un composant</h2>
    <c:choose>
        <c:when test="${empty lotsDisponibles}">
            <p class="text-muted">Aucun lot disponible comme composant.</p>
        </c:when>
        <c:otherwise>
            <form method="post" action="${pageContext.request.contextPath}/lots/composition" class="card card-body col-lg-7">
                <input type="hidden" name="lotId" value="${lot.id}">
                <div class="mb-3">
                    <label for="lotComposantId" class="form-label">Lot composant</label>
                    <select id="lotComposantId" name="lotComposantId" class="form-select" required>
                        <option value="">-- Choisir un lot --</option>
                        <c:forEach var="candidat" items="${lotsDisponibles}">
                            <option value="${candidat.id}" ${candidat.id == lotComposantIdSaisi ? 'selected' : ''}>
                                <c:out value="${candidat.numeroLot}"/> - <c:out value="${candidat.produitNom}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="mb-3">
                    <label for="quantiteUtilisee" class="form-label">Quantité utilisée</label>
                    <input id="quantiteUtilisee" name="quantiteUtilisee" type="number" step="0.001" min="0.001"
                           class="form-control" value="<c:out value='${quantiteSaisie}'/>" required>
                </div>
                <button type="submit" class="btn btn-primary">Ajouter</button>
            </form>
        </c:otherwise>
    </c:choose>
</div>
<jsp:include page="/WEB-INF/footer.jspf"/>