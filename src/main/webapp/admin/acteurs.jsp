<%-- Gestion des acteurs et de leurs rôles (ADMIN). Alimentée par ActeurServlet (/admin/acteurs).
     Attributs : acteurs, rolesDisponibles, edition, flashMessage, flashErreur. --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Accès direct à la JSP (sans passer par la servlet) : on revient sur la servlet. --%>
<c:if test="${empty rolesDisponibles}"><c:redirect url="/admin/acteurs"/></c:if>
<c:set var="titrePage" value="Gestion des acteurs"/>
<%@ include file="/WEB-INF/partiec/header-c.jspf" %>

<div class="lc-page-head d-flex flex-wrap justify-content-between align-items-center gap-2">
  <div>
    <h1 class="h3 mb-1"><i class="bi bi-people"></i> Gestion des acteurs</h1>
    <p class="text-muted mb-0">Créer des comptes, attribuer des rôles, activer ou désactiver l'accès.</p>
  </div>
  <button class="btn lc-btn-primary" type="button" data-bs-toggle="collapse" data-bs-target="#formCreation">
    <i class="bi bi-person-plus"></i> Nouvel acteur
  </button>
</div>

<c:if test="${not empty flashMessage}"><div class="alert alert-success mt-3" role="status"><c:out value="${flashMessage}"/></div></c:if>
<c:if test="${not empty flashErreur}"><div class="alert alert-danger mt-3" role="alert"><c:out value="${flashErreur}"/></div></c:if>

<%-- ===== Création ===== --%>
<div class="collapse ${empty edition and not empty flashErreur ? 'show' : ''} mt-3" id="formCreation">
  <div class="card lc-card"><div class="card-body">
    <h2 class="h5 mb-3">Nouvel acteur</h2>
    <form action="${base}/admin/acteurs" method="post" class="row g-3">
      <input type="hidden" name="_csrf" value="<c:out value='${ctxCsrf}'/>">
      <input type="hidden" name="action" value="creer">
      <div class="col-md-6"><label class="form-label" for="c-nom">Nom</label>
        <input class="form-control" id="c-nom" name="nom" required maxlength="120"></div>
      <div class="col-md-6"><label class="form-label" for="c-email">Email</label>
        <input class="form-control" id="c-email" type="email" name="email" required maxlength="150"></div>
      <div class="col-md-6"><label class="form-label" for="c-org">Organisation</label>
        <input class="form-control" id="c-org" name="organisation" maxlength="120"></div>
      <div class="col-md-6"><label class="form-label" for="c-mdp">Mot de passe initial</label>
        <input class="form-control" id="c-mdp" type="password" name="motDePasse" required minlength="8" maxlength="128" autocomplete="new-password">
        <div class="form-text">8 caractères minimum, avec au moins une lettre et un chiffre.</div></div>
      <div class="col-12"><span class="form-label d-block">Rôles</span>
        <c:forEach var="r" items="${rolesDisponibles}">
          <div class="form-check form-check-inline">
            <input class="form-check-input" type="checkbox" name="roles" id="c-r-${r.code}" value="<c:out value='${r.code}'/>">
            <label class="form-check-label" for="c-r-${r.code}"><c:out value="${r.libelle}"/></label>
          </div>
        </c:forEach></div>
      <div class="col-12"><button class="btn lc-btn-primary" type="submit"><i class="bi bi-check2"></i> Créer</button></div>
    </form>
  </div></div>
</div>

<%-- ===== Édition d'un acteur ===== --%>
<c:if test="${not empty edition}">
  <div class="card lc-card mt-3 lc-edition"><div class="card-body">
    <div class="d-flex justify-content-between align-items-center mb-3">
      <h2 class="h5 mb-0">Modifier : <c:out value="${edition.nom}"/></h2>
      <a class="btn btn-sm btn-outline-secondary" href="${base}/admin/acteurs">Fermer</a>
    </div>
    <div class="row g-4">
      <div class="col-lg-6">
        <form action="${base}/admin/acteurs" method="post" class="row g-3">
          <input type="hidden" name="_csrf" value="<c:out value='${ctxCsrf}'/>">
          <input type="hidden" name="action" value="modifier">
          <input type="hidden" name="id" value="${edition.id}">
          <div class="col-12"><label class="form-label" for="e-nom">Nom</label>
            <input class="form-control" id="e-nom" name="nom" required maxlength="120" value="<c:out value='${edition.nom}'/>"></div>
          <div class="col-12"><label class="form-label" for="e-email">Email</label>
            <input class="form-control" id="e-email" type="email" name="email" required maxlength="150" value="<c:out value='${edition.email}'/>"></div>
          <div class="col-12"><label class="form-label" for="e-org">Organisation</label>
            <input class="form-control" id="e-org" name="organisation" maxlength="120" value="<c:out value='${edition.organisation}'/>"></div>
          <div class="col-12"><button class="btn lc-btn-primary" type="submit">Enregistrer</button></div>
        </form>
      </div>
      <div class="col-lg-6">
        <form action="${base}/admin/acteurs" method="post" class="mb-4">
          <input type="hidden" name="_csrf" value="<c:out value='${ctxCsrf}'/>">
          <input type="hidden" name="action" value="roles">
          <input type="hidden" name="id" value="${edition.id}">
          <span class="form-label d-block">Rôles</span>
          <c:forEach var="r" items="${rolesDisponibles}">
            <div class="form-check form-check-inline">
              <input class="form-check-input" type="checkbox" name="roles" id="e-r-${r.code}" value="<c:out value='${r.code}'/>"
                     ${edition.possede(r.code) ? 'checked' : ''}>
              <label class="form-check-label" for="e-r-${r.code}"><c:out value="${r.libelle}"/></label>
            </div>
          </c:forEach>
          <div class="mt-2"><button class="btn btn-outline-primary btn-sm" type="submit">Mettre à jour les rôles</button></div>
        </form>
        <form action="${base}/admin/acteurs" method="post">
          <input type="hidden" name="_csrf" value="<c:out value='${ctxCsrf}'/>">
          <input type="hidden" name="action" value="motdepasse">
          <input type="hidden" name="id" value="${edition.id}">
          <label class="form-label" for="e-mdp">Nouveau mot de passe</label>
          <div class="input-group">
            <input class="form-control" id="e-mdp" type="password" name="motDePasse" required minlength="8" maxlength="128" autocomplete="new-password">
            <button class="btn btn-outline-warning" type="submit">Réinitialiser</button>
          </div>
        </form>
      </div>
    </div>
  </div></div>
</c:if>

<%-- ===== Liste ===== --%>
<div class="card lc-card mt-3"><div class="table-responsive">
  <table class="table lc-table align-middle mb-0">
    <thead><tr><th>Nom</th><th>Email</th><th>Organisation</th><th>Rôles</th><th>Statut</th><th class="text-end">Actions</th></tr></thead>
    <tbody>
    <c:forEach var="a" items="${acteurs}">
      <tr class="${a.actif ? '' : 'lc-inactif'}">
        <td><strong><c:out value="${a.nom}"/></strong></td>
        <td><c:out value="${a.email}"/></td>
        <td><c:out value="${a.organisation}"/></td>
        <td>
          <c:forEach var="r" items="${a.roles}"><span class="badge lc-badge-role me-1"><c:out value="${r.libelle}"/></span></c:forEach>
        </td>
        <td><c:choose>
          <c:when test="${a.actif}"><span class="badge text-bg-success">Actif</span></c:when>
          <c:otherwise><span class="badge text-bg-secondary">Désactivé</span></c:otherwise>
        </c:choose></td>
        <td class="text-end text-nowrap">
          <a class="btn btn-sm btn-outline-primary" href="${base}/admin/acteurs?id=${a.id}"><i class="bi bi-pencil"></i> Modifier</a>
          <form class="d-inline" action="${base}/admin/acteurs" method="post">
            <input type="hidden" name="_csrf" value="<c:out value='${ctxCsrf}'/>">
            <input type="hidden" name="id" value="${a.id}">
            <c:choose>
              <c:when test="${a.actif}">
                <input type="hidden" name="action" value="desactiver">
                <button class="btn btn-sm btn-outline-warning" type="submit"><i class="bi bi-slash-circle"></i> Désactiver</button>
              </c:when>
              <c:otherwise>
                <input type="hidden" name="action" value="activer">
                <button class="btn btn-sm btn-outline-success" type="submit"><i class="bi bi-check-circle"></i> Activer</button>
              </c:otherwise>
            </c:choose>
          </form>
          <form class="d-inline" action="${base}/admin/acteurs" method="post" onsubmit="return confirm('Supprimer définitivement cet acteur ?');">
            <input type="hidden" name="_csrf" value="<c:out value='${ctxCsrf}'/>">
            <input type="hidden" name="action" value="supprimer">
            <input type="hidden" name="id" value="${a.id}">
            <button class="btn btn-sm btn-outline-danger" type="submit"><i class="bi bi-trash"></i></button>
          </form>
        </td>
      </tr>
    </c:forEach>
    <c:if test="${empty acteurs}"><tr><td colspan="6" class="text-center text-muted py-4">Aucun acteur.</td></tr></c:if>
    </tbody>
  </table>
</div></div>

<%@ include file="/WEB-INF/partiec/footer-c.jspf" %>
