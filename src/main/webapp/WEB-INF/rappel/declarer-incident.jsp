<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Attributs attendus : lots (LotChoixDto), erreur, lotIdSaisi, descriptionSaisie --%>
<jsp:include page="/WEB-INF/partiec/header-c.jspf"/>
<div class="row g-4">
    <div class="col-lg-7">
        <form id="formIncident" method="post" action="${pageContext.request.contextPath}/rappel/declarer" class="card-custom">
            <div class="mb-4">
                <label for="lotId" class="form-label fw-bold">Lot concerné</label>
                <select id="lotId" name="lotId" class="form-select form-select-lg" required>
                    <option value="">-- Choisir un lot --</option>
                    <c:forEach var="lot" items="${lots}">
                        <option value="${lot.id}" ${lot.id == lotIdSaisi ? 'selected' : ''}>
                            <c:out value="${lot.numeroLot}"/> - <c:out value="${lot.produitNom}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="mb-3">
                <label for="description" class="form-label fw-bold">Description du problème</label>
                <textarea id="description" name="description" class="form-control mb-3" rows="5"
                          maxlength="2000" required><c:out value="${descriptionSaisie}"/></textarea>
            </div>
            <button type="submit" class="btn btn-danger btn-lg rounded-pill px-4">Déclarer l'incident et lancer le rappel</button>
        </form>
    </div>
    <div class="col-lg-5">
        <div class="card-custom bg-light border-0">
            <p class="mb-0 text-muted">
                <i class="bi bi-info-circle me-2"></i>Le système recherchera automatiquement le lot concerné, les lots finis qui en dépendent, puis les clients livrés.
            </p>
        </div>
    </div>
</div>

<script>
    document.addEventListener("DOMContentLoaded", function() {
        const form = document.getElementById('formIncident');
        if (form) {
            form.addEventListener('submit', function(e) {
                e.preventDefault();
                Swal.fire({
                    title: 'Déclarer cet incident ?',
                    text: "Le système recherchera les clients impactés.",
                    icon: 'warning',
                    showCancelButton: true,
                    confirmButtonColor: '#C2461F',
                    cancelButtonColor: '#64748B',
                    confirmButtonText: 'Oui, déclarer',
                    cancelButtonText: 'Annuler'
                }).then((result) => {
                    if (result.isConfirmed) {
                        form.submit();
                    }
                });
            });
        }
    });
</script>
<jsp:include page="/WEB-INF/footer.jspf"/>