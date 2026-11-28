<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%-- Attributs attendus : lotsEnStock (LotEnStockDto), clients (ClientChoixDto), erreur, message,
     lotIdSaisi, clientIdSaisi, quantiteSaisie, dateSaisie --%>
<jsp:include page="/WEB-INF/header.jspf"/>
<div class="container page-container">
    <h1 class="h3 mb-2">Enregistrer une livraison</h1>
    <p class="text-muted">
        La livraison est ajoutée au registre ; le lot passe à l'état LIVRÉ lorsque toute sa quantité a été livrée.
    </p>

    <c:if test="${not empty message}">
        <div class="alert alert-success" role="alert"><c:out value="${message}"/></div>
    </c:if>
    <c:if test="${not empty erreur}">
        <div class="alert alert-danger" role="alert"><c:out value="${erreur}"/></div>
    </c:if>

    <c:choose>
        <c:when test="${empty lotsEnStock}">
            <div class="text-center my-5 py-5">
                <div class="mb-3">
                    <!-- Vous pouvez insérer une icône SVG ici ou une image -->
                    <svg xmlns="http://www.w3.org/2000/svg" width="64" height="64" fill="#ccc" class="bi bi-box-seam" viewBox="0 0 16 16"><path d="M8.186 1.113a.5.5 0 0 0-.372 0L1.846 3.5l2.404.961L10.404 2l-2.218-.887zm3.564 1.426L5.596 5 8 5.961 14.154 3.5l-2.404-.961zm3.25 1.7-6.5 2.6v7.922l6.5-2.6V4.24zM7.5 14.762V6.838L1 4.239v7.923l6.5 2.6zM7.443.184a1.5 1.5 0 0 1 1.114 0l7.129 2.852A.5.5 0 0 1 16 .5v10.5a.5.5 0 0 1-.308.462l-7.5 3a.5.5 0 0 1-.384 0l-7.5-3A.5.5 0 0 1 0 11V.5a.5.5 0 0 1 .308-.462l7.135-2.854z"/></svg>
                </div>
                <h5 class="fw-bold">Aucune donnée pour le moment</h5>
                <p class="text-muted">Aucun lot en stock à livrer. Seuls les lots stockés peuvent être livrés.</p>
            </div>
<%--            <p class="text-muted">Aucun lot en stock à livrer. Seuls les lots stockés peuvent être livrés.</p>--%>
        </c:when>
        <c:otherwise>
            <form method="post" action="${pageContext.request.contextPath}/entrepot/livraison"
                  class="card-custom col-lg-8">
                <div class="mb-3">
                    <label for="lotId" class="form-label">Lot en stock</label>
                    <select id="lotId" name="lotId" class="form-select form-select-lg mb-3" required>
                        <option value="">-- Choisir un lot --</option>
                        <c:forEach var="lot" items="${lotsEnStock}">
                            <option value="${lot.id}" ${lot.id == lotIdSaisi ? 'selected' : ''}>
                                <c:out value="${lot.numeroLot}"/> - <c:out value="${lot.produitNom}"/>
                                (<c:out value="${lot.quantiteDisponible}"/> disponible)
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="mb-3">
                    <label for="clientId" class="form-label">Client</label>
                    <select id="clientId" name="clientId" class="form-select form-select-lg mb-3" required>
                        <option value="">-- Choisir un client --</option>
                        <c:forEach var="client" items="${clients}">
                            <option value="${client.id}" ${client.id == clientIdSaisi ? 'selected' : ''}>
                                <c:out value="${client.nom}"/> (<c:out value="${client.email}"/>)
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="mb-3">
                    <label for="quantite" class="form-label">Quantité</label>
                    <input id="quantite" name="quantite" type="number" step="0.001" min="0.001"
                           class="form-control form-control-lg mb-3" value="${fn:escapeXml(quantiteSaisie)}'/>" required>
                </div>
                <div class="mb-3">
                    <label for="dateLivraison" class="form-label">Date de livraison</label>
                    <input id="dateLivraison" name="dateLivraison" type="date"
                           class="form-control form-control-lg mb-3" value="<c:out value='${dateSaisie}'/>" required>
                </div>
                <button type="submit" class="btn btn-primary-custom mt-3">Enregistrer la livraison</button>
            </form>
        </c:otherwise>
    </c:choose>
</div>
<jsp:include page="/WEB-INF/footer.jspf"/>