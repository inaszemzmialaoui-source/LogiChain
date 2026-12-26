<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Attributs attendus : lot (LotResumeDto), composants (ComposantDto), lotsDisponibles (LotChoixDto),
     erreur, message, lotComposantIdSaisi, quantiteSaisie --%>
<jsp:include page="/WEB-INF/partiec/header-c.jspf"/>
<div class="container page-container">
    <h1 class="h3 mb-4 fw-bold">Composition du lot <c:out value="${lot.numeroLot}"/></h1>

    <div class="card-custom mb-4 d-flex flex-row gap-4">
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
            <div class="text-center my-5 py-5">
                <div class="mb-3">
                    <!-- Vous pouvez insérer une icône SVG ici ou une image -->
                    <svg xmlns="http://www.w3.org/2000/svg" width="64" height="64" fill="#ccc" class="bi bi-box-seam" viewBox="0 0 16 16"><path d="M8.186 1.113a.5.5 0 0 0-.372 0L1.846 3.5l2.404.961L10.404 2l-2.218-.887zm3.564 1.426L5.596 5 8 5.961 14.154 3.5l-2.404-.961zm3.25 1.7-6.5 2.6v7.922l6.5-2.6V4.24zM7.5 14.762V6.838L1 4.239v7.923l6.5 2.6zM7.443.184a1.5 1.5 0 0 1 1.114 0l7.129 2.852A.5.5 0 0 1 16 .5v10.5a.5.5 0 0 1-.308.462l-7.5 3a.5.5 0 0 1-.384 0l-7.5-3A.5.5 0 0 1 0 11V.5a.5.5 0 0 1 .308-.462l7.135-2.854z"/></svg>
                </div>
                <h5 class="fw-bold">Aucune donnée pour le moment</h5>
                <p class="text-muted">Aucun composant enregistré.</p>
            </div>
<%--            <p class="text-muted">Aucun composant enregistré.</p>--%>
        </c:when>
        <c:otherwise>
            <div class="table-responsive mb-4">
                <table class="table table-custom align-middle">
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
            <form method="post" action="${pageContext.request.contextPath}/lots/composition" class="card-custom col-lg-8 mt-4">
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
                <button type="submit" class="btn btn-primary-custom mt-3">Ajouter</button>
            </form>
        </c:otherwise>
    </c:choose>
</div>
<jsp:include page="/WEB-INF/footer.jspf"/>