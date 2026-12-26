
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/partiec/header-c.jspf" />

<div class="history-page">

    <div class="history-heading">
        <div>
            <span class="history-eyebrow">TRAÇABILITÉ</span>
            <h1>Historique général</h1>
            <p>
                Consultez les lots enregistrés et accédez
                à leur parcours de traçabilité.
            </p>
        </div>

        <a href="${pageContext.request.contextPath}/lots"
           class="history-back">
            <i class="bi bi-arrow-left"></i>
            Retour aux lots
        </a>
    </div>

    <div class="history-lot-card">
        <div class="history-lot-icon">
            <i class="bi bi-clock-history"></i>
        </div>

        <div class="history-lot-info">
            <span>TRAÇABILITÉ</span>
            <strong>Tous les lots</strong>
        </div>

        <div class="history-count">
            <i class="bi bi-box-seam"></i>
            <strong>${lots.size()}</strong>
            <span>lot(s) enregistré(s)</span>
        </div>
    </div>

    <div class="history-content">

        <div class="history-section-title">
            <div>
                <h2>Liste des lots</h2>
                <p>Sélectionnez un lot pour consulter sa timeline.</p>
            </div>
        </div>

        <c:choose>

            <c:when test="${empty lots}">
                <div class="history-empty">
                    <i class="bi bi-inbox"></i>
                    <h3>Aucun lot enregistré</h3>
                    <p>
                        Les lots apparaîtront ici dès leur création.
                    </p>
                </div>
            </c:when>

            <c:otherwise>

                <div class="table-responsive">
                    <table class="table align-middle">

                        <thead>
                        <tr>
                            <th>Numéro du lot</th>
                            <th>Produit</th>
                            <th>Quantité</th>
                            <th>Date fabrication</th>
                            <th>État actuel</th>
                            <th>Historique</th>
                        </tr>
                        </thead>

                        <tbody>

                        <c:forEach var="lot" items="${lots}">

                            <tr>

                                <td>
                                    <strong>
                                        <c:out value="${lot.numero}"/>
                                    </strong>
                                </td>

                                <td>
                                    <c:out value="${lot.produit.nom}"/>
                                </td>

                                <td>
                                    <c:out value="${lot.quantite}"/>
                                </td>

                                <td>
                                    <c:out value="${lot.dateFabrication}"/>
                                </td>

                                <td>
                                        <span class="status-badge">
                                            <c:out value="${lot.etatCourant}"/>
                                        </span>
                                </td>

                                <td>
                                    <a class="btn btn-sm btn-primary"
                                       href="${pageContext.request.contextPath}/lots/historique?lotId=${lot.id}">
                                        <i class="bi bi-clock-history"></i>
                                        Consulter
                                    </a>
                                </td>

                            </tr>

                        </c:forEach>

                        </tbody>

                    </table>
                </div>

            </c:otherwise>

        </c:choose>

    </div>

</div>

<jsp:include page="/WEB-INF/footer.jspf" />
