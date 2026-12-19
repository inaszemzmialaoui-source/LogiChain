<%-- Accueil après connexion : raccourcis selon les rôles (attributs : nomActeur, roleLibelle, menu). --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Accueil"/>
<%@ include file="/WEB-INF/partiec/header-c.jspf" %>

<div class="lc-page-head">
  <h1 class="h3 mb-1">Bonjour, <c:out value="${nomActeur}"/></h1>
  <p class="text-muted mb-0">Connecté en tant que <strong><c:out value="${roleLibelle}"/></strong>. Voici les fonctionnalités qui vous sont accessibles.</p>
</div>

<div class="row g-3 mt-2">
  <c:forEach var="item" items="${menu}">
    <div class="col-12 col-md-6 col-lg-4">
      <a class="lc-tile" href="${base}${item.url}">
        <i class="bi ${item.icone} lc-tile-icon"></i>
        <span class="lc-tile-label"><c:out value="${item.libelle}"/></span>
      </a>
    </div>
  </c:forEach>
  <c:if test="${empty menu}">
    <div class="col-12"><div class="alert alert-info">Aucune fonctionnalité n'est associée à votre compte. Contactez un administrateur.</div></div>
  </c:if>
</div>

<%@ include file="/WEB-INF/partiec/footer-c.jspf" %>
