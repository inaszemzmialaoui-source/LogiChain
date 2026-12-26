<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Attributs attendus : livraisons (LivraisonClientDto), rappelEnCours (boolean).
     Cette page n'utilise ni ne lit aucun identifiant de client venant de l'URL ou d'un formulaire. --%>
<jsp:include page="/WEB-INF/partiec/header-c.jspf"/>
<div class="container page-container">
    <h1 class="h3 mb-4 fw-bold text-dark">Mes livraisons</h1>

    <c:if test="${rappelEnCours}">
        <div class="alert alert-danger" role="alert">
            Un ou plusieurs lots que vous avez reçus font l'objet d'un rappel. Contactez votre fournisseur.
        </div>
    </c:if>

    <c:choose>
        <c:when test="${empty livraisons}">
            <div class="text-center my-5 py-5">
                <div class="mb-3">
                    <!-- Vous pouvez insérer une icône SVG ici ou une image -->
                    <svg xmlns="http://www.w3.org/2000/svg" width="64" height="64" fill="#ccc" class="bi bi-box-seam" viewBox="0 0 16 16"><path d="M8.186 1.113a.5.5 0 0 0-.372 0L1.846 3.5l2.404.961L10.404 2l-2.218-.887zm3.564 1.426L5.596 5 8 5.961 14.154 3.5l-2.404-.961zm3.25 1.7-6.5 2.6v7.922l6.5-2.6V4.24zM7.5 14.762V6.838L1 4.239v7.923l6.5 2.6zM7.443.184a1.5 1.5 0 0 1 1.114 0l7.129 2.852A.5.5 0 0 1 16 .5v10.5a.5.5 0 0 1-.308.462l-7.5 3a.5.5 0 0 1-.384 0l-7.5-3A.5.5 0 0 1 0 11V.5a.5.5 0 0 1 .308-.462l7.135-2.854z"/></svg>
                </div>
                <h5 class="fw-bold">Aucune donnée pour le moment</h5>
                <p class="text-muted">Aucune livraison enregistrée.</p>
            </div>
<%--            <p class="text-muted">Aucune livraison enregistrée.</p>--%>
        </c:when>
        <c:otherwise>
            <div class="table-responsive">
                <table class="table table-custom align-middle">
                    <caption class="caption-top">Livraisons enregistrées à votre nom</caption>
                    <thead>
                    <tr>
                        <th scope="col">Lot</th><th scope="col">Produit</th><th scope="col">Quantité</th>
                        <th scope="col">Date de livraison</th><th scope="col">Statut</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="livraison" items="${livraisons}">
                        <tr>
                            <td><c:out value="${livraison.numeroLot}"/></td>
                            <td><c:out value="${livraison.produitNom}"/></td>
                            <td><c:out value="${livraison.quantite}"/></td>
                            <td><c:out value="${livraison.dateLivraison}" default="-"/></td>
                            <td>
                                <c:choose>
                                    <c:when test="${livraison.enRappel}"><span class="badge rounded-pill bg-danger">Rappel</span></c:when>
                                    <c:otherwise><span class="badge rounded-pill bg-success">Conforme</span></c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>
<jsp:include page="/WEB-INF/footer.jspf"/>