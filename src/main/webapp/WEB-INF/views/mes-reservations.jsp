<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Mes réservations | RentIt</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/espace.css">
</head>

<body>

<jsp:include page="components/navbar-locataire.jsp"/>

<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<main class="container page-espace">

    <div class="page-heading">
        <h1>Mes réservations</h1>
        <p>Retrouvez et gérez toutes vos demandes de location.</p>
    </div>

    <c:if test="${param.success eq '1'}">
        <div class="alert-success">
            Votre opération a été effectuée avec succès.
        </div>
    </c:if>

    <c:if test="${param.avis eq 'success'}">
        <div class="alert-success">
            Votre avis a été enregistré avec succès.
        </div>
    </c:if>

    <c:if test="${not empty erreur}">
        <div class="alert-error">
            <c:out value="${erreur}"/>
        </div>
    </c:if>

    <c:choose>

        <c:when test="${empty reservations}">

            <div class="empty-state">
                <h2>Aucune réservation</h2>

                <p>Vous n'avez pas encore effectué de réservation.</p>

                <a class="btn btn-primary" href="${ctx}/catalogue">
                    Explorer le catalogue
                </a>
            </div>

        </c:when>

        <c:otherwise>

            <c:forEach var="r" items="${reservations}">

                <article class="espace-card">

                    <div class="card-heading">

                        <div>
                            <h2>
                                <c:out value="${r.annonce.titre}"/>
                            </h2>

                            <p class="muted">
                                Propriétaire :
                                <c:out value="${r.annonce.proprietaire.nom}"/>
                            </p>
                        </div>

                        <span class="status status-${r.statut}">

                            <c:choose>
                                <c:when test="${r.statut eq 'EN_ATTENTE'}">
                                    En attente
                                </c:when>

                                <c:when test="${r.statut eq 'CONFIRMEE'}">
                                    Confirmée
                                </c:when>

                                <c:when test="${r.statut eq 'REFUSEE'}">
                                    Refusée
                                </c:when>

                                <c:otherwise>
                                    Terminée
                                </c:otherwise>
                            </c:choose>

                        </span>

                    </div>

                    <div class="reservation-info">

                        <div>
                            <span class="info-label">Date de début</span>
                            <span class="info-value">${r.dateDebut}</span>
                        </div>

                        <div>
                            <span class="info-label">Date de fin</span>
                            <span class="info-value">${r.dateFin}</span>
                        </div>

                        <div>
                            <span class="info-label">Durée</span>
                            <span class="info-value">${r.nombreJours} jour(s)</span>
                        </div>

                        <div>
                            <span class="info-label">Total hors caution</span>

                            <span class="price">
                                <fmt:formatNumber value="${r.montantTotal}"
                                                  minFractionDigits="2"
                                                  maxFractionDigits="2"/> DH
                            </span>
                        </div>

                    </div>

                    <div class="action-row">

                        <a class="btn btn-primary"
                           href="${ctx}/detail-reservation?id=${r.id}">
                            Voir les détails
                        </a>

                        <c:if test="${r.statut eq 'TERMINEE'}">

                            <a class="btn btn-outline"
                               href="${ctx}/avis?reservationId=${r.id}">
                                Gérer mon avis
                            </a>

                        </c:if>

                        <c:if test="${r.statut eq 'EN_ATTENTE'}">

                            <form action="${ctx}/modifier-reservation"
                                  method="post"
                                  onsubmit="return confirm('Supprimer cette demande de réservation ?');">

                                <input type="hidden" name="action" value="supprimer">
                                <input type="hidden" name="id" value="${r.id}">

                                <button class="btn btn-danger" type="submit">
                                    Annuler la demande
                                </button>

                            </form>

                        </c:if>

                    </div>

                    <c:if test="${r.statut eq 'EN_ATTENTE' and r.annonce.active}">

                        <details class="edit-box">

                            <summary>Modifier les dates</summary>

                            <form action="${ctx}/modifier-reservation"
                                  method="post"
                                  class="date-form">

                                <input type="hidden" name="action" value="modifier">
                                <input type="hidden" name="id" value="${r.id}">

                                <div class="espace-grid">

                                    <div class="field">
                                        <label for="debut-${r.id}">
                                            Nouvelle date de début
                                        </label>

                                        <input type="date"
                                               id="debut-${r.id}"
                                               name="dateDebut"
                                               value="${r.dateDebut}"
                                               required>
                                    </div>

                                    <div class="field">
                                        <label for="fin-${r.id}">
                                            Nouvelle date de fin
                                        </label>

                                        <input type="date"
                                               id="fin-${r.id}"
                                               name="dateFin"
                                               value="${r.dateFin}"
                                               required>
                                    </div>

                                </div>

                                <button class="btn btn-primary" type="submit">
                                    Enregistrer les dates
                                </button>

                            </form>

                        </details>

                    </c:if>

                </article>

            </c:forEach>

        </c:otherwise>

    </c:choose>

</main>

<script>
    const now = new Date();

    const today =
        now.getFullYear() + '-' +
        String(now.getMonth() + 1).padStart(2, '0') + '-' +
        String(now.getDate()).padStart(2, '0');

    document.querySelectorAll('.date-form').forEach(form => {

        const debut = form.querySelector('[name="dateDebut"]');
        const fin = form.querySelector('[name="dateFin"]');

        debut.min = today;

        function actualiserDates() {
            fin.min = debut.value > today ? debut.value : today;

            if (fin.value && fin.value < fin.min) {
                fin.value = fin.min;
            }
        }

        debut.addEventListener('change', actualiserDates);

        actualiserDates();
    });
</script>

</body>
</html>