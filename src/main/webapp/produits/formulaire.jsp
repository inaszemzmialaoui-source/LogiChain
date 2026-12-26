
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.logichain.entity.Produit" %>

<%!
    private String escapeHtml(String value) {
        if (value == null) return "";

        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
%>

<jsp:include page="/WEB-INF/partiec/header-c.jspf" />

<%
    String mode = (String) request.getAttribute("mode");

    boolean modification = "modifier".equals(mode);

    Produit produit = (Produit) request.getAttribute("produit");

    String id = request.getAttribute("id") != null
            ? String.valueOf(request.getAttribute("id"))
            : (produit != null ? String.valueOf(produit.getId()) : "");

    String reference = request.getAttribute("reference") != null
            ? (String) request.getAttribute("reference")
            : (produit != null ? produit.getReference() : "");

    String nom = request.getAttribute("nom") != null
            ? (String) request.getAttribute("nom")
            : (produit != null ? produit.getNom() : "");

    String description = request.getAttribute("description") != null
            ? (String) request.getAttribute("description")
            : (produit != null ? produit.getDescription() : "");

    String erreur = (String) request.getAttribute("erreur");
%>

<div class="container-fluid py-4">

    <!-- HEADER -->
    <div class="mb-4">

        <a href="${pageContext.request.contextPath}/produits"
           class="text-decoration-none text-muted">
            <i class="bi bi-arrow-left me-1"></i>
            Retour aux produits
        </a>

        <h2 class="fw-bold mt-3 mb-1">
            <%= modification ? "Modifier le produit" : "Ajouter un produit" %>
        </h2>

        <p class="text-muted mb-0">
            <%= modification
                    ? "Mettez à jour les informations du produit."
                    : "Remplissez les informations pour enregistrer un nouveau produit." %>
        </p>

    </div>

    <!-- ERREUR -->
    <% if (erreur != null && !erreur.isBlank()) { %>

    <div class="alert alert-danger">
        <i class="bi bi-exclamation-triangle me-2"></i>
        <%= escapeHtml(erreur) %>
    </div>

    <% } %>

    <!-- FORMULAIRE -->
    <div class="card border-0 shadow-sm">

        <div class="card-header bg-white py-3">

            <h5 class="mb-0 fw-bold">
                Informations du produit
            </h5>

        </div>

        <div class="card-body p-4">

            <form method="post"
                  action="${pageContext.request.contextPath}/produits">

                <!-- ACTION -->
                <input type="hidden"
                       name="action"
                       value="<%= modification ? "modifier" : "creer" %>">

                <!-- ID POUR MODIFICATION -->
                <% if (modification) { %>

                <input type="hidden"
                       name="id"
                       value="<%= escapeHtml(id) %>">

                <% } %>

                <!-- REFERENCE -->
                <div class="mb-3">

                    <label for="reference" class="form-label fw-semibold">
                        Référence <span class="text-danger">*</span>
                    </label>

                    <input type="text"
                           class="form-control"
                           id="reference"
                           name="reference"
                           maxlength="50"
                           placeholder="Ex : MED-001"
                           value="<%= escapeHtml(reference) %>"
                           required>

                    <div class="form-text">
                        La référence doit être unique.
                    </div>

                </div>

                <!-- NOM -->
                <div class="mb-3">

                    <label for="nom" class="form-label fw-semibold">
                        Nom du produit <span class="text-danger">*</span>
                    </label>

                    <input type="text"
                           class="form-control"
                           id="nom"
                           name="nom"
                           maxlength="150"
                           placeholder="Ex : Paracétamol 500 mg"
                           value="<%= escapeHtml(nom) %>"
                           required>

                </div>

                <!-- DESCRIPTION -->
                <div class="mb-4">

                    <label for="description" class="form-label fw-semibold">
                        Description
                    </label>

                    <textarea class="form-control"
                              id="description"
                              name="description"
                              rows="5"
                              placeholder="Décrivez le produit..."><%= escapeHtml(description) %></textarea>

                </div>

                <!-- ACTIONS -->
                <div class="d-flex gap-2 flex-wrap">

                    <button type="submit"
                            class="btn btn-primary">

                        <i class="bi bi-check-circle me-2"></i>

                        <%= modification
                                ? "Enregistrer les modifications"
                                : "Créer le produit" %>

                    </button>

                    <a href="${pageContext.request.contextPath}/produits"
                       class="btn btn-outline-secondary">

                        Annuler

                    </a>

                </div>

            </form>

        </div>

    </div>

</div>

<jsp:include page="/WEB-INF/footer.jspf" />
