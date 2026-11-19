<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Attributs attendus : livraisons (LivraisonClientDto), rappelEnCours (boolean).
     Cette page n'utilise ni ne lit aucun identifiant de client venant de l'URL ou d'un formulaire. --%>
<jsp:include page="/WEB-INF/header.jspf"/>
<div class="container my-4">
    <h1 class="h3 mb-4">Mes livraisons</h1>

    <c:if test="${rappelEnCours}">
        <div class="alert alert-danger" role="alert">
            Un ou plusieurs lots que vous avez reçus font l'objet d'un rappel. Contactez votre fournisseur.
        </div>
    </c:if>

    <c:choose>
        <c:when test="${empty livraisons}">
            <p class="text-muted">Aucune livraison enregistrée.</p>
        </c:when>
        <c:otherwise>
            <div class="table-responsive">
                <table class="table table-bordered bg-white">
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
                                    <c:when test="${livraison.enRappel}"><span class="badge text-bg-danger">Rappel</span></c:when>
                                    <c:otherwise>Conforme</c:otherwise>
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