
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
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
    List<Produit> produits =
            (List<Produit>) request.getAttribute("produits");

    String message = request.getParameter("message");
%>

<div class="container-fluid py-4">

    <!-- TITRE -->
    <div class="d-flex justify-content-between align-items-center mb-4 flex-wrap gap-3">

        <div>
            <h2 class="fw-bold mb-1">Gestion des produits</h2>
            <p class="text-muted mb-0">
                Gérez le catalogue des produits de LogiChain.
            </p>
        </div>

        <a href="${pageContext.request.contextPath}/produits?action=ajouter"
           class="btn btn-primary">
            <i class="bi bi-plus-circle me-2"></i>
            Ajouter un produit
        </a>

    </div>

    <!-- MESSAGES -->
    <% if ("creation_ok".equals(message)) { %>
    <div class="alert alert-success alert-dismissible fade show">
        Produit créé avec succès.
        <button type="button" class="btn-close"
                data-bs-dismiss="alert"></button>
    </div>
    <% } %>

    <% if ("modification_ok".equals(message)) { %>
    <div class="alert alert-success alert-dismissible fade show">
        Produit modifié avec succès.
        <button type="button" class="btn-close"
                data-bs-dismiss="alert"></button>
    </div>
    <% } %>

    <% if ("suppression_ok".equals(message)) { %>
    <div class="alert alert-success alert-dismissible fade show">
        Produit supprimé avec succès.
        <button type="button" class="btn-close"
                data-bs-dismiss="alert"></button>
    </div>
    <% } %>

    <% if ("suppression_erreur".equals(message)) { %>
    <div class="alert alert-danger alert-dismissible fade show">
        Suppression impossible. Ce produit est peut-être associé à un lot.
        <button type="button" class="btn-close"
                data-bs-dismiss="alert"></button>
    </div>
    <% } %>

    <% if ("introuvable".equals(message)) { %>
    <div class="alert alert-warning">
        Le produit demandé est introuvable.
    </div>
    <% } %>

    <% if ("id_invalide".equals(message)) { %>
    <div class="alert alert-warning">
        Identifiant de produit invalide.
    </div>
    <% } %>

    <!-- CARTE TABLEAU -->
    <div class="card shadow-sm border-0">

        <div class="card-header bg-white py-3">
            <div class="d-flex justify-content-between align-items-center">

                <h5 class="mb-0 fw-bold">
                    Catalogue des produits
                </h5>

                <span class="badge bg-primary">
                    <%= produits != null ? produits.size() : 0 %> produit(s)
                </span>

            </div>
        </div>

        <div class="card-body p-0">

            <% if (produits == null || produits.isEmpty()) { %>

            <div class="text-center py-5">

                <i class="bi bi-box-seam fs-1 text-muted"></i>

                <h5 class="mt-3">Aucun produit enregistré</h5>

                <p class="text-muted">
                    Commencez par ajouter votre premier produit.
                </p>

                <a href="${pageContext.request.contextPath}/produits?action=ajouter"
                   class="btn btn-primary">
                    Ajouter un produit
                </a>

            </div>

            <% } else { %>

            <div class="table-responsive">

                <table class="table table-hover align-middle mb-0">

                    <thead class="table-light">
                    <tr>
                        <th class="ps-4">ID</th>
                        <th>Référence</th>
                        <th>Nom du produit</th>
                        <th>Description</th>
                        <th class="text-center">Actions</th>
                    </tr>
                    </thead>

                    <tbody>

                    <% for (Produit produit : produits) { %>

                    <tr>

                        <td class="ps-4">
                                    <span class="text-muted">
                                        #<%= produit.getId() %>
                                    </span>
                        </td>

                        <td>
                                    <span class="badge bg-light text-dark border">
                                        <%= escapeHtml(produit.getReference()) %>
                                    </span>
                        </td>

                        <td class="fw-semibold">
                            <%= escapeHtml(produit.getNom()) %>
                        </td>

                        <td>
                                    <span class="text-muted">
                                        <%= escapeHtml(produit.getDescription()) %>
                                    </span>
                        </td>

                        <td class="text-center">

                            <div class="d-flex justify-content-center gap-2">

                                <!-- MODIFIER -->
                                <a href="${pageContext.request.contextPath}/produits?action=modifier&id=<%= produit.getId() %>"
                                   class="btn btn-sm btn-outline-primary"
                                   title="Modifier">
                                    <i class="bi bi-pencil"></i>
                                    Modifier
                                </a>

                                <!-- SUPPRIMER -->
                                <form method="post"
                                      action="${pageContext.request.contextPath}/produits"
                                      onsubmit="return confirm('Êtes-vous sûr de vouloir supprimer ce produit ?');">

                                    <input type="hidden"
                                           name="action"
                                           value="supprimer">

                                    <input type="hidden"
                                           name="id"
                                           value="<%= produit.getId() %>">

                                    <button type="submit"
                                            class="btn btn-sm btn-outline-danger"
                                            title="Supprimer">
                                        <i class="bi bi-trash"></i>
                                        Supprimer
                                    </button>

                                </form>

                            </div>

                        </td>

                    </tr>

                    <% } %>

                    </tbody>

                </table>

            </div>

            <% } %>

        </div>
    </div>

</div>

<jsp:include page="/WEB-INF/footer.jspf" />
