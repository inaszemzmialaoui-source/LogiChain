<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.logichain.entity.Produit" %>
<%@ page import="java.util.List" %>

<jsp:include page="/WEB-INF/partiec/header-c.jspf" />

<div class="container-fluid py-4">

    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h2 class="fw-bold">Créer un nouveau lot</h2>
            <p class="text-muted">
                Ajouter un lot au système de traçabilité LogiChain
            </p>
        </div>

        <a href="${pageContext.request.contextPath}/lots"
           class="btn btn-outline-secondary">
            Retour aux lots
        </a>
    </div>

    <%-- Message d'erreur --%>
    <% if (request.getAttribute("erreur") != null) { %>
        <div class="alert alert-danger">
            <%= request.getAttribute("erreur") %>
        </div>
    <% } %>

    <div class="card shadow-sm border-0">
        <div class="card-body p-4">

            <form method="post"
                  action="${pageContext.request.contextPath}/lots/creer">

                <div class="row g-3">

                    <%-- Numéro du lot --%>
                    <div class="col-md-6">
                        <label for="numero" class="form-label fw-semibold">
                            Numéro du lot *
                        </label>

                        <input type="text"
                               class="form-control"
                               id="numero"
                               name="numero"
                               maxlength="50"
                               placeholder="Ex : LOT-2026-001"
                               required>
                    </div>

                    <%-- Produit --%>
                    <div class="col-md-6">
                        <label for="produitId" class="form-label fw-semibold">
                            Produit *
                        </label>

                        <select class="form-select"
                                id="produitId"
                                name="produitId"
                                required>

                            <option value="">-- Sélectionner un produit --</option>

                            <%
                                List<Produit> produits =
                                    (List<Produit>) request.getAttribute("produits");

                                if (produits != null) {
                                    for (Produit produit : produits) {
                            %>

                                <option value="<%= produit.getId() %>">
                                    <%= produit.getReference() %>
                                    - <%= produit.getNom() %>
                                </option>

                            <%
                                    }
                                }
                            %>
                        </select>

                        <% if (produits == null || produits.isEmpty()) { %>
                            <small class="text-danger">
                                Aucun produit disponible dans la base.
                            </small>
                        <% } %>
                    </div>

                    <%-- Quantité --%>
                    <div class="col-md-6">
                        <label for="quantite" class="form-label fw-semibold">
                            Quantité *
                        </label>

                        <input type="number"
                               class="form-control"
                               id="quantite"
                               name="quantite"
                               min="1"
                               placeholder="Ex : 1000"
                               required>
                    </div>

                    <%-- Date de fabrication --%>
                    <div class="col-md-6">
                        <label for="dateFabrication"
                               class="form-label fw-semibold">
                            Date de fabrication *
                        </label>

                        <input type="date"
                               class="form-control"
                               id="dateFabrication"
                               name="dateFabrication"
                               max="<%= java.time.LocalDate.now() %>"
                               required>
                    </div>

                </div>

                <hr class="my-4">

                <div class="d-flex justify-content-end gap-2">

                    <a href="${pageContext.request.contextPath}/lots"
                       class="btn btn-light border">
                        Annuler
                    </a>

                    <button type="submit" class="btn btn-primary">
                        Créer le lot
                    </button>

                </div>

            </form>

        </div>
    </div>

</div>
<jsp:include page="/WEB-INF/footer.jspf" />
