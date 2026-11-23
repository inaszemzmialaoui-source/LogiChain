<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Attributs attendus : lots (LotChoixDto), erreur, lotIdSaisi, descriptionSaisie --%>
<jsp:include page="/WEB-INF/header.jspf"/>
<div class="container page-container">
    <h1 class="h3 mb-4">Déclarer un incident</h1>

    <c:if test="${not empty erreur}">
        <div class="alert alert-danger" role="alert"><c:out value="${erreur}"/></div>
    </c:if>

    <div class="row g-4">
        <div class="col-lg-7">
            <form method="post" action="${pageContext.request.contextPath}/rappel/declarer"
                  class="card-custom" onsubmit="return confirm('Déclarer cet incident ?');">
                <div class="form-select form-select-lg mb-3">
                    <label for="lotId" class="form-label">Lot concerné</label>
                    <select id="lotId" name="lotId" class="form-select" required>
                        <option value="">-- Choisir un lot --</option>
                        <c:forEach var="lot" items="${lots}">
                            <option value="${lot.id}" ${lot.id == lotIdSaisi ? 'selected' : ''}>
                                <c:out value="${lot.numeroLot}"/> - <c:out value="${lot.produitNom}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="mb-3">
                    <label for="description" class="form-label">Description du problème</label>
                    <textarea id="description" name="description" class="form-control mb-3" rows="5"
                              maxlength="2000" required><c:out value="${descriptionSaisie}"/></textarea>
                </div>
                <button type="submit" class="btn btn-danger btn-lg rounded-pill px-4">Déclarer l'incident et lancer le rappel</button>
            </form>
        </div>
        <div class="col-lg-5">
            <div class="card-custom bg-light border-0">
                Le système recherchera automatiquement le lot concerné, les lots finis qui en dépendent,
                puis les clients livrés.
            </div>
        </div>
    </div>
</div>
<jsp:include page="/WEB-INF/footer.jspf"/>