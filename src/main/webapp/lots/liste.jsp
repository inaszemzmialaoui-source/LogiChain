
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/partiec/header-c.jspf" />

<div class="lots-page">

    <!-- EN-TETE -->
    <div class="lots-header">
        <div class="lots-heading">
            <span class="lots-eyebrow">ESPACE LOGISTIQUE</span>
            <h1>Gestion des lots</h1>
            <p>Suivez les mouvements et l'évolution de vos lots en temps réel.</p>
        </div>

        <c:if test="${estAdmin or estFournisseur}">
            <a href="${pageContext.request.contextPath}/lots/creer"
               class="btn btn-primary-custom lots-create-btn">
                <i class="bi bi-plus-lg"></i>
                Créer un lot
            </a>
        </c:if>
    </div>

    <!-- STATISTIQUES -->
    <section class="lots-dashboard">
        <div class="section-heading">
            <div>
                <h2>Vue d'ensemble</h2>
                <p>Indicateurs de suivi des lots</p>
            </div>
            <span class="dashboard-period">
                <i class="bi bi-bar-chart-line"></i>
                Situation actuelle
            </span>
        </div>

        <div class="lots-stats">

            <div class="stat-card stat-total">
                <div class="stat-top">
                    <span class="stat-icon"><i class="bi bi-box-seam"></i></span>
                    <span class="stat-label">TOTAL DES LOTS</span>
                </div>
                <div class="stat-value">
                    <c:out value="${totalLots}"/>
                </div>
                <div class="stat-description">Lots enregistrés</div>
            </div>

            <div class="stat-card stat-fabrique">
                <div class="stat-top">
                    <span class="stat-icon"><i class="bi bi-building-gear"></i></span>
                    <span class="stat-label">FABRIQUÉS</span>
                </div>
                <div class="stat-value">
                    <c:out value="${lotsFabriques}"/>
                </div>
                <div class="stat-description">En attente de transport</div>
            </div>

            <div class="stat-card stat-transit">
                <div class="stat-top">
                    <span class="stat-icon"><i class="bi bi-truck"></i></span>
                    <span class="stat-label">EN TRANSIT</span>
                </div>
                <div class="stat-value">
                    <c:out value="${lotsEnTransit}"/>
                </div>
                <div class="stat-description">En cours d'acheminement</div>
            </div>

            <div class="stat-card stat-stock">
                <div class="stat-top">
                    <span class="stat-icon"><i class="bi bi-house-check"></i></span>
                    <span class="stat-label">EN STOCK</span>
                </div>
                <div class="stat-value">
                    <c:out value="${lotsEnStock}"/>
                </div>
                <div class="stat-description">Disponibles en entrepôt</div>
            </div>

            <div class="stat-card stat-livre">
                <div class="stat-top">
                    <span class="stat-icon"><i class="bi bi-check-circle"></i></span>
                    <span class="stat-label">LIVRÉS</span>
                </div>
                <div class="stat-value">
                    <c:out value="${lotsLivres}"/>
                </div>
                <div class="stat-description">Livraisons terminées</div>
            </div>

        </div>
    </section>

    <!-- LISTE DES LOTS -->
    <section class="lots-list-section">

        <div class="lots-list-heading">
            <div>
                <div class="lots-list-title">
                    <span class="list-title-icon">
                        <i class="bi bi-boxes"></i>
                    </span>
                    <div>
                        <h2>Registre des lots</h2>
                        <p>Consultez les informations et gérez les opérations.</p>
                    </div>
                </div>
            </div>

            <span class="lots-list-tag">
                <i class="bi bi-database"></i>
                Données des lots
            </span>
        </div>

        <!-- FILTRES -->
        <form method="get"
              action="${pageContext.request.contextPath}/lots"
              class="lots-filter-form">

            <div class="filter-search">
                <label for="numero">Recherche</label>
                <div class="filter-input-wrapper">
                    <i class="bi bi-search"></i>
                    <input type="text"
                           id="numero"
                           name="numero"
                           class="form-control"
                           placeholder="Numéro du lot..."
                           value="<c:out value='${numeroRecherche}'/>"/>
                </div>
            </div>

            <div class="filter-status">
                <label for="etat">État du lot</label>
                <select id="etat" name="etat" class="form-select">
                    <option value=""
                            <c:if test="${empty etatRecherche}">selected</c:if>>
                        Tous les états
                    </option>
                    <option value="FABRIQUE"
                            <c:if test="${etatRecherche == 'FABRIQUE'}">selected</c:if>>
                        Fabriqué
                    </option>
                    <option value="EN_TRANSIT"
                            <c:if test="${etatRecherche == 'EN_TRANSIT'}">selected</c:if>>
                        En transit
                    </option>
                    <option value="EN_STOCK"
                            <c:if test="${etatRecherche == 'EN_STOCK'}">selected</c:if>>
                        En stock
                    </option>
                    <option value="LIVRE"
                            <c:if test="${etatRecherche == 'LIVRE'}">selected</c:if>>
                        Livré
                    </option>
                </select>
            </div>

            <div class="filter-actions">
                <button type="submit" class="btn btn-primary-custom">
                    <i class="bi bi-search"></i>
                    Rechercher
                </button>
                <a href="${pageContext.request.contextPath}/lots"
                   class="btn btn-reset">
                    <i class="bi bi-arrow-counterclockwise"></i>
                    Réinitialiser
                </a>
            </div>

        </form>

        <!-- TABLEAU -->
        <div class="table-responsive lots-table-wrapper">
            <table class="table lots-table align-middle mb-0">

                <thead>
                <tr>
                    <th>NUMÉRO DU LOT</th>
                    <th>PRODUIT</th>
                    <th>RÉFÉRENCE</th>
                    <th>QUANTITÉ</th>
                    <th>FABRICATION</th>
                    <th>ÉTAT ACTUEL</th>
                    <th class="actions-heading">ACTIONS</th>
                </tr>
                </thead>

                <tbody>

                <c:forEach var="lot" items="${lots}">
                    <tr>

                        <td>
                            <span class="lot-number">
                                <i class="bi bi-upc-scan"></i>
                                <c:out value="${lot.numero}"/>
                            </span>
                        </td>

                        <td>
                            <strong class="lot-product">
                                <c:out value="${lot.produit.nom}"/>
                            </strong>
                        </td>

                        <td>
                            <span class="lot-reference">
                                <c:out value="${lot.produit.reference}"/>
                            </span>
                        </td>

                        <td>
                            <span class="lot-quantity">
                                <c:out value="${lot.quantite}"/>
                            </span>
                        </td>

                        <td>
                            <span class="lot-date">
                                <i class="bi bi-calendar3"></i>
                                <c:out value="${lot.dateFabrication}"/>
                            </span>
                        </td>

                        <td>
                            <c:set var="statusClass" value="status-other"/>

                            <c:choose>
                                <c:when test="${lot.etatCourant == 'FABRIQUE'}">
                                    <c:set var="statusClass" value="status-fabrique"/>
                                </c:when>
                                <c:when test="${lot.etatCourant == 'EN_TRANSIT'}">
                                    <c:set var="statusClass" value="status-transit"/>
                                </c:when>
                                <c:when test="${lot.etatCourant == 'EN_STOCK'}">
                                    <c:set var="statusClass" value="status-stock"/>
                                </c:when>
                                <c:when test="${lot.etatCourant == 'LIVRE'}">
                                    <c:set var="statusClass" value="status-livre"/>
                                </c:when>
                            </c:choose>

                            <span class="status-badge ${statusClass}">
                                <span class="status-dot"></span>
                                <c:out value="${lot.etatCourant}"/>
                            </span>
                        </td>

                        <td>
                            <div class="lot-actions">

                                <a class="action-button action-primary"
                                   href="${pageContext.request.contextPath}/lots/composition?lotId=${lot.id}"
                                   title="Voir les détails et la composition">
                                    <i class="bi bi-eye"></i>
                                    Voir détails
                                </a>

                                <a class="action-button action-history"
                                   href="${pageContext.request.contextPath}/lots/historique?lotId=${lot.id}"
                                   title="Consulter l'historique">
                                    <i class="bi bi-clock-history"></i>
                                    Historique
                                </a>

                                <c:if test="${estTransporteur and lot.etatCourant == 'FABRIQUE'}">
                                    <form method="post"
                                          action="${pageContext.request.contextPath}/transport/etape">
                                        <input type="hidden" name="lotId" value="${lot.id}"/>
                                        <button type="submit" class="action-button action-primary">
                                            <i class="bi bi-truck"></i>
                                            Transporter
                                        </button>
                                    </form>
                                </c:if>

                                <c:if test="${estEntrepot and lot.etatCourant == 'EN_TRANSIT'}">
                                    <form method="post"
                                          action="${pageContext.request.contextPath}/entrepot/reception">
                                        <input type="hidden" name="lotId" value="${lot.id}"/>
                                        <button type="submit" class="action-button action-warning">
                                            <i class="bi bi-box-arrow-in-down"></i>
                                            Réceptionner
                                        </button>
                                    </form>
                                </c:if>

                                <c:if test="${estEntrepot and lot.etatCourant == 'EN_STOCK'}">
                                    <form method="post"
                                          action="${pageContext.request.contextPath}/entrepot/livraison">
                                        <input type="hidden" name="lotId" value="${lot.id}"/>
                                        <button type="submit" class="action-button action-success">
                                            <i class="bi bi-check2-circle"></i>
                                            Livrer
                                        </button>
                                    </form>
                                </c:if>

                            </div>
                        </td>

                    </tr>
                </c:forEach>

                <c:if test="${empty lots}">
                    <tr>
                        <td colspan="7">
                            <div class="empty-lots">
                                <div class="empty-lots-icon">
                                    <i class="bi bi-inbox"></i>
                                </div>
                                <h3>Aucun lot trouvé</h3>
                                <p>
                                    Aucun lot ne correspond à votre recherche.
                                    Essayez de modifier les filtres.
                                </p>
                                <a href="${pageContext.request.contextPath}/lots"
                                   class="btn btn-reset">
                                    Afficher tous les lots
                                </a>
                            </div>
                        </td>
                    </tr>
                </c:if>

                </tbody>
            </table>
        </div>

        <div class="lots-table-footer">
            <span>
                <i class="bi bi-info-circle"></i>
                Les actions affichées dépendent de votre rôle et de l'état du lot.
            </span>
        </div>

    </section>

</div>

<jsp:include page="/WEB-INF/footer.jspf" />
