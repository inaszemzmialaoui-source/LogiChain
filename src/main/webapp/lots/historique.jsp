<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<jsp:include page="/WEB-INF/partiec/header-c.jspf" />

<style>
    @media print {
        body * {
            visibility: hidden;
        }
        #etiquette-qr, #etiquette-qr * {
            visibility: visible;
        }
        #etiquette-qr {
            position: fixed;
            left: 50%;
            top: 30%;
            transform: translate(-50%, -50%);
            border: 1px solid #000 !important;
            padding: 20px !important;
            box-shadow: none !important;
        }
        .d-print-none {
            display: none !important;
        }
    }
</style>

<c:set var="numeroLotQr" value="${not empty lot ? lot.numero : (not empty historique ? historique[0].lot.numero : '')}" />

<div class="history-page">

    <!-- EN-TETE -->
    <div class="history-heading">

        <div>
            <span class="history-eyebrow">TRAÇABILITÉ</span>

            <h1>Historique du lot</h1>

            <p>
                Consultez chronologiquement les événements et
                les changements d'état de votre lot.
            </p>
        </div>

        <a href="${pageContext.request.contextPath}/lots"
           class="history-back">

            <i class="bi bi-arrow-left"></i>
            Retour aux lots

        </a>

    </div>


    <!-- INFORMATIONS DU LOT + QR CODE -->
    <div class="history-lot-card d-flex flex-wrap align-items-center justify-content-between gap-3">

        <div class="d-flex align-items-center gap-3">
            <div class="history-lot-icon">
                <i class="bi bi-box-seam"></i>
            </div>

            <div class="history-lot-info">
                <span>LOT SÉLECTIONNÉ</span>
                <strong>
                    #<c:out value="${lotId}"/>
                    <c:if test="${not empty numeroLotQr}">
                        — <c:out value="${numeroLotQr}"/>
                    </c:if>
                </strong>
            </div>
        </div>

        <div class="d-flex flex-wrap align-items-center gap-4 ms-auto">
            <div class="history-count">
                <i class="bi bi-clock-history"></i>
                <strong>
                    <c:out value="${fn:length(historique)}"/>
                </strong>
                <span>événement(s)</span>
            </div>

            <c:if test="${not empty numeroLotQr}">
                <div id="etiquette-qr" class="card-custom text-center p-2 border rounded bg-white">
                    <img src="${pageContext.request.contextPath}/lots/qr?numero=${fn:escapeXml(numeroLotQr)}&amp;taille=240"
                         alt="QR code du lot ${fn:escapeXml(numeroLotQr)}" width="110" height="110">
                    <p class="small text-muted fw-semibold mb-1"><c:out value="${numeroLotQr}"/></p>
                    <button type="button" class="btn btn-outline-secondary btn-sm d-print-none" onclick="window.print()">
                        <i class="bi bi-printer"></i> Imprimer l'étiquette
                    </button>
                </div>
            </c:if>
        </div>

    </div>


    <!-- CONTENU HISTORIQUE -->
    <div class="history-content">

        <div class="history-section-title">

            <div>
                <h2>Parcours du lot</h2>

                <p>
                    Chronologie des opérations enregistrées
                </p>
            </div>

        </div>


        <c:choose>

            <c:when test="${empty historique}">
                <div class="history-empty">
                    <i class="bi bi-clock-history"></i>
                    <h3>Aucun événement pour le moment</h3>
                    <p>Le parcours de ce lot apparaîtra ici dès sa première transition.</p>
                </div>
            </c:when>

            <c:otherwise>
                <div class="history-timeline">

                    <c:forEach var="evenement" items="${historique}" varStatus="statut">

                        <div class="timeline-item">

                            <div class="timeline-marker">
                                <i class="bi bi-check-lg"></i>
                            </div>

                            <div class="timeline-card">

                                <div class="timeline-card-header">
                                    <span class="timeline-step">
                                        ÉVÉNEMENT ${statut.count}
                                    </span>

                                    <h3>
                                        <c:out value="${evenement.nouvelEtat}"/>
                                    </h3>

                                    <span class="timeline-date">
                                        <c:out value="${evenement.dateEvenement}"/>
                                    </span>
                                </div>

                                <div class="timeline-transition">

                                    <span class="transition-state">
                                        <c:choose>
                                            <c:when test="${empty evenement.ancienEtat}">
                                                Création
                                            </c:when>
                                            <c:otherwise>
                                                <c:out value="${evenement.ancienEtat}"/>
                                            </c:otherwise>
                                        </c:choose>
                                    </span>

                                    <i class="bi bi-arrow-right transition-arrow"></i>

                                    <span class="transition-state">
                                        <c:out value="${evenement.nouvelEtat}"/>
                                    </span>

                                </div>

                                <div class="timeline-actor">
                                    <i class="bi bi-person-circle"></i>
                                    <span>
                                        <c:out value="${evenement.acteur.nom}"/>
                                    </span>
                                </div>

                            </div>
                        </div>

                    </c:forEach>

                </div>
            </c:otherwise>

        </c:choose>

    </div>

</div>

<jsp:include page="/WEB-INF/footer.jspf" />