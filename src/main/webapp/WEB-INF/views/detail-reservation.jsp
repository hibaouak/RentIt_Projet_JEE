<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="fr">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Détail de réservation | RentIt</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/espace.css">

</head>

<body>

<jsp:include page="components/navbar-espace.jsp"/>

<c:set var="ctx"
       value="${pageContext.request.contextPath}"/>

<c:set var="proprietaire"
       value="${sessionScope.utilisateur.role eq 'PROPRIETAIRE'}"/>

<c:set var="locataire"
       value="${sessionScope.utilisateur.role eq 'LOCATAIRE'}"/>

<c:set var="litigeOuvert" value="${false}"/>

<c:forEach var="l" items="${litiges}">

    <c:if test="${l.statut eq 'OUVERT'}">

        <c:set var="litigeOuvert" value="${true}"/>

    </c:if>

</c:forEach>

<main class="container page-espace">

    <c:choose>

        <c:when test="${proprietaire}">

            <a class="back-link" href="${ctx}/demandes">
                ← Retour aux demandes
            </a>

        </c:when>

        <c:otherwise>

            <a class="back-link" href="${ctx}/reservations">
                ← Retour à mes réservations
            </a>

        </c:otherwise>

    </c:choose>

    <div class="page-heading">

        <h1>Détail de la réservation</h1>

        <p>Réservation n°${reservation.id}</p>

    </div>

    <c:if test="${param.success eq '1'}">

        <div class="alert-success">
            Opération effectuée avec succès.
        </div>

    </c:if>

    <c:if test="${not empty erreur}">

        <div class="alert-error">

            <c:out value="${erreur}"/>

        </div>

    </c:if>

    <%-- INFORMATIONS DE LA RESERVATION --%>

    <div class="espace-card">

        <div class="card-heading">

            <div>

                <h2>
                    <c:out value="${reservation.annonce.titre}"/>
                </h2>

                <p class="muted">

                    Propriétaire :

                    <c:out value="${reservation.annonce.proprietaire.nom}"/>

                </p>

                <p class="muted">

                    Locataire :

                    <c:out value="${reservation.locataire.nom}"/>

                </p>

            </div>

            <span class="status status-${reservation.statut}">

                <c:choose>

                    <c:when test="${reservation.statut eq 'EN_ATTENTE'}">
                        En attente
                    </c:when>

                    <c:when test="${reservation.statut eq 'CONFIRMEE'}">
                        Confirmée
                    </c:when>

                    <c:when test="${reservation.statut eq 'REFUSEE'}">
                        Refusée
                    </c:when>

                    <c:when test="${reservation.statut eq 'TERMINEE'}">
                        Terminée
                    </c:when>

                    <c:otherwise>
                        <c:out value="${reservation.statut}"/>
                    </c:otherwise>

                </c:choose>

            </span>

        </div>

        <p>

            <c:out value="${reservation.annonce.description}"/>

        </p>

        <div class="reservation-info">

            <div>

                <span class="info-label">
                    Date de début
                </span>

                ${reservation.dateDebut}

            </div>

            <div>

                <span class="info-label">
                    Date de fin
                </span>

                ${reservation.dateFin}

            </div>

            <div>

                <span class="info-label">
                    Durée
                </span>

                ${reservation.nombreJours} jour(s)

            </div>

            <div>

                <span class="info-label">
                    Total hors caution
                </span>

                <span class="price">

                    <fmt:formatNumber
                            value="${reservation.montantTotal}"
                            minFractionDigits="2"
                            maxFractionDigits="2"/> DH

                </span>

            </div>

        </div>

        <%-- AVIS DU LOCATAIRE --%>

        <c:if test="${locataire and reservation.statut eq 'TERMINEE'}">

            <a class="btn btn-primary"
               href="${ctx}/avis?reservationId=${reservation.id}">

                Gérer mon avis

            </a>

        </c:if>

    </div>

    <div class="espace-grid">

        <%-- GESTION DE LA CAUTION --%>

        <section class="espace-card">

            <h2>Caution</h2>

            <c:choose>

                <c:when test="${empty caution}">

                    <p class="muted">

                        Aucune caution n'a encore été définie.

                    </p>

                    <c:if test="${proprietaire and reservation.statut eq 'CONFIRMEE'}">

                        <form action="${ctx}/cautions" method="post">

                            <input type="hidden"
                                   name="action"
                                   value="creer">

                            <input type="hidden"
                                   name="reservationId"
                                   value="${reservation.id}">

                            <div class="field">

                                <label for="montant">
                                    Montant de la caution (DH)
                                </label>

                                <input type="number"
                                       id="montant"
                                       name="montant"
                                       min="0.01"
                                       max="99999999.99"
                                       step="0.01"
                                       required>

                            </div>

                            <button class="btn btn-primary"
                                    type="submit">

                                Définir la caution

                            </button>

                        </form>

                    </c:if>

                </c:when>

                <c:otherwise>

                    <div class="card-heading">

                        <span class="price">

                            <fmt:formatNumber
                                    value="${caution.montant}"
                                    minFractionDigits="2"
                                    maxFractionDigits="2"/> DH

                        </span>

                        <span class="status status-${caution.statut}">

                            <c:choose>

                                <c:when test="${caution.statut eq 'EN_ATTENTE'}">
                                    En attente
                                </c:when>

                                <c:when test="${caution.statut eq 'DEPOSEE'}">
                                    Déposée
                                </c:when>

                                <c:when test="${caution.statut eq 'RESTITUEE'}">
                                    Restituée
                                </c:when>

                                <c:otherwise>
                                    <c:out value="${caution.statut}"/>
                                </c:otherwise>

                            </c:choose>

                        </span>

                    </div>

                    <%-- Dépôt de la caution par le locataire --%>

                    <c:if test="${locataire
                                  and caution.statut eq 'EN_ATTENTE'
                                  and reservation.statut eq 'CONFIRMEE'}">

                        <form action="${ctx}/cautions" method="post">

                            <input type="hidden"
                                   name="action"
                                   value="deposer">

                            <input type="hidden"
                                   name="reservationId"
                                   value="${reservation.id}">

                            <button type="submit"
                                    class="btn btn-primary">

                                Déclarer la caution déposée

                            </button>

                        </form>

                    </c:if>

                    <%-- Restitution de la caution --%>

                    <c:if test="${proprietaire
                                  and caution.statut eq 'DEPOSEE'
                                  and reservation.statut eq 'TERMINEE'
                                  and not litigeOuvert}">

                        <form action="${ctx}/cautions" method="post">

                            <input type="hidden"
                                   name="action"
                                   value="restituer">

                            <input type="hidden"
                                   name="reservationId"
                                   value="${reservation.id}">

                            <button type="submit"
                                    class="btn btn-primary">

                                Restituer la caution

                            </button>

                        </form>

                    </c:if>

                    <c:if test="${litigeOuvert
                                  and caution.statut eq 'DEPOSEE'}">

                        <div class="alert-error">

                            La restitution est bloquée tant
                            qu'un litige reste ouvert.

                        </div>

                    </c:if>

                </c:otherwise>

            </c:choose>

        </section>

        <%-- GESTION DES LITIGES --%>

        <section class="espace-card">

            <h2>Litiges</h2>

            <c:if test="${empty litiges}">

                <p class="muted">

                    Aucun litige signalé pour cette réservation.

                </p>

            </c:if>

            <c:forEach var="litige" items="${litiges}">

                <article class="litige-item">

                    <div class="card-heading">

                        <strong>
                            Litige n°${litige.id}
                        </strong>

                        <span class="status status-${litige.statut}">

                            <c:choose>

                                <c:when test="${litige.statut eq 'OUVERT'}">
                                    Ouvert
                                </c:when>

                                <c:otherwise>
                                    Clôturé
                                </c:otherwise>

                            </c:choose>

                        </span>

                    </div>

                    <p>

                        <c:out value="${litige.description}"/>

                    </p>

                    <p class="muted">

                        Date :

                        <c:out value="${litige.dateCreation}"/>

                    </p>

                        <%-- Clôturer un litige --%>

                    <c:if test="${proprietaire and litige.statut eq 'OUVERT'}">

                        <form action="${ctx}/litiges"
                              method="post"
                              onsubmit="return confirm('Clôturer ce litige ?');">

                            <input type="hidden"
                                   name="action"
                                   value="cloturer">

                            <input type="hidden"
                                   name="litigeId"
                                   value="${litige.id}">

                            <input type="hidden"
                                   name="reservationId"
                                   value="${reservation.id}">

                            <button class="btn btn-outline"
                                    type="submit">

                                Clôturer le litige

                            </button>

                        </form>

                    </c:if>

                </article>

            </c:forEach>

            <%-- Signaler un litige --%>

            <c:if test="${(locataire or proprietaire)
                          and (reservation.statut eq 'CONFIRMEE'
                          or reservation.statut eq 'TERMINEE')}">

                <form action="${ctx}/litiges" method="post">

                    <input type="hidden"
                           name="action"
                           value="signaler">

                    <input type="hidden"
                           name="reservationId"
                           value="${reservation.id}">

                    <div class="field">

                        <label for="description">

                            Signaler un problème

                        </label>

                        <textarea id="description"
                                  name="description"
                                  rows="4"
                                  maxlength="2000"
                                  placeholder="Décrivez le problème rencontré..."
                                  required></textarea>

                    </div>

                    <button class="btn btn-danger"
                            type="submit">

                        Signaler un litige

                    </button>

                </form>

            </c:if>

        </section>

    </div>

</main>

</body>
</html>