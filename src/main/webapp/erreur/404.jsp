<%-- Page introuvable (code 404). Déclarée dans web.xml : <error-page><error-code>404</error-code>. --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% response.setStatus(404); %>
<c:set var="titrePage" value="Page introuvable"/>
<%@ include file="/WEB-INF/partiec/header-c.jspf" %>
<div class="lc-error text-center">
  <div class="lc-error-code">404</div>
  <h1 class="h3">Page introuvable</h1>
  <p class="text-muted">La page demandée n'existe pas ou a été déplacée.</p>
  <a class="btn lc-btn-primary" href="${base}/accueil"><i class="bi bi-house"></i> Retour à l'accueil</a>
</div>
<%@ include file="/WEB-INF/partiec/footer-c.jspf" %>
