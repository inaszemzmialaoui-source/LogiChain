<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Attributs attendus : lotsEnStock (LotEnStockDto), clients (ClientChoixDto), erreur, message,
     lotIdSaisi, clientIdSaisi, quantiteSaisie, dateSaisie --%>
<jsp:include page="/WEB-INF/header.jspf"/>
<div class="container my-4">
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
            <p class="text-muted">Aucun lot en stock à livrer. Seuls les lots stockés peuvent être livrés.</p>
        </c:when>
        <c:otherwise>
            <form method="post" action="${pageContext.request.contextPath}/entrepot/livraison"
                  class="card card-body col-lg-7">
                <div class="mb-3">
                    <label for="lotId" class="form-label">Lot en stock</label>
                    <select id="lotId" name="lotId" class="form-select" required>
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
                    <select id="clientId" name="clientId" class="form-select" required>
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
                           class="form-control" value="<c:out value='${quantiteSaisie}'/>" required>
                </div>
                <div class="mb-3">
                    <label for="dateLivraison" class="form-label">Date de livraison</label>
                    <input id="dateLivraison" name="dateLivraison" type="date"
                           class="form-control" value="<c:out value='${dateSaisie}'/>" required>
                </div>
                <button type="submit" class="btn btn-primary">Enregistrer la livraison</button>
            </form>
        </c:otherwise>
    </c:choose>
</div>
<jsp:include page="/WEB-INF/footer.jspf"/>