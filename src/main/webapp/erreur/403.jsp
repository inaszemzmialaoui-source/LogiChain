<%-- Accès interdit (code 403). Déclarée dans web.xml : <error-page><error-code>403</error-code>. --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% response.setStatus(403); %>
<c:set var="titrePage" value="Accès interdit"/>
<%@ include file="/WEB-INF/partiec/header-c.jspf" %>
<div class="lc-error text-center">
  <div class="lc-error-code">403</div>
  <h1 class="h3">Accès interdit</h1>
  <p class="text-muted">Vous n'avez pas les droits nécessaires pour accéder à cette page.<br>
     Si vous pensez qu'il s'agit d'une erreur, contactez un administrateur.</p>
  <a class="btn lc-btn-primary" href="${base}/accueil"><i class="bi bi-house"></i> Retour à l'accueil</a>
</div>
<%@ include file="/WEB-INF/partiec/footer-c.jspf" %>
