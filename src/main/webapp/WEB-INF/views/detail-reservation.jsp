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

<c:set var="litigeOuvert" value="${false}"/>

<c:forEach var="l" items="${litiges}">

    <c:if test="${l.statut eq 'OUVERT'}">

        <c:set var="litigeOuvert" value="${true}"/>

    </c:if>

</c:forEach>

<main class="container page-espace">

    <!-- NAVIGATION -->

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

    <!-- TITRE -->

    <div class="page-heading">

        <h1>Détail de la réservation</h1>

        <p>Réservation n°${reservation.id}</p>

    </div>

    <!-- MESSAGES -->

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

    <!-- INFORMATIONS DE LA RESERVATION -->

    <section class="espace-card">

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

                    <c:otherwise>
                        Terminée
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

                <span class="info-value">
                    ${reservation.dateDebut}
                </span>

            </div>

            <div>

                <span class="info-label">
                    Date de fin
                </span>

                <span class="info-value">
                    ${reservation.dateFin}
                </span>

            </div>

            <div>

                <span class="info-label">
                    Durée
                </span>

                <span class="info-value">
                    ${reservation.nombreJours} jour(s)
                </span>

            </div>

            <div>

                <span class="info-label">
                    Total hors caution
                </span>

                <span class="price">

                    <fmt:formatNumber
                            value="${reservation.montantTotal}"
                            minFractionDigits="2"
                            maxFractionDigits="2"/>

                    DH

                </span>

            </div>

        </div>

    </section>

    <div class="espace-grid">

        <!-- =========================
             GESTION DE LA CAUTION
        ========================== -->

        <section class="espace-card">

            <h2>Caution</h2>

            <c:choose>

                <!-- AUCUNE CAUTION -->

                <c:when test="${empty caution}">

                    <p class="muted">

                        Aucune caution n'a encore été définie.

                    </p>

                    <!-- CREATION PAR LE PROPRIETAIRE -->

                    <c:if test="${proprietaire
                                  and reservation.statut eq 'CONFIRMEE'}">

                        <form action="${ctx}/cautions"
                              method="post">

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
                                       name="montant"
                                       id="montant"
                                       min="0.01"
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

                <!-- CAUTION EXISTANTE -->

                <c:otherwise>

                    <div class="card-heading">

                        <span class="price">

                            <fmt:formatNumber
                                    value="${caution.montant}"
                                    minFractionDigits="2"
                                    maxFractionDigits="2"/>

                            DH

                        </span>

                        <span class="status status-${caution.statut}">

                            <c:choose>

                                <c:when test="${caution.statut eq 'EN_ATTENTE'}">
                                    En attente
                                </c:when>

                                <c:when test="${caution.statut eq 'DEPOSEE'}">
                                    Déposée
                                </c:when>

                                <c:otherwise>
                                    Restituée
                                </c:otherwise>

                            </c:choose>

                        </span>

                    </div>

                    <!-- DEPOT PAR LE LOCATAIRE -->

                    <c:if test="${not proprietaire
                                  and caution.statut eq 'EN_ATTENTE'
                                  and reservation.statut eq 'CONFIRMEE'}">

                        <form action="${ctx}/cautions"
                              method="post"
                              onsubmit="return confirm('Confirmer le dépôt de la caution ?');">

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

                    <!-- RESTITUTION PAR LE PROPRIETAIRE -->

                    <c:if test="${proprietaire
                                  and caution.statut eq 'DEPOSEE'
                                  and reservation.statut eq 'TERMINEE'
                                  and not litigeOuvert}">

                        <form action="${ctx}/cautions"
                              method="post"
                              onsubmit="return confirm('Confirmer la restitution de la caution ?');">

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

                    <!-- BLOCAGE EN CAS DE LITIGE -->

                    <c:if test="${litigeOuvert
                                  and caution.statut eq 'DEPOSEE'}">

                        <div class="alert-error">

                            La restitution de la caution est bloquée
                            tant qu'un litige reste ouvert.

                        </div>

                    </c:if>

                    <c:if test="${caution.statut eq 'RESTITUEE'}">

                        <p class="muted">

                            La caution a été restituée au locataire.

                        </p>

                    </c:if>

                </c:otherwise>

            </c:choose>

        </section>

        <!-- =========================
             GESTION DES LITIGES
        ========================== -->

        <section class="espace-card">

            <h2>Historique des litiges</h2>

            <c:choose>

                <c:when test="${empty litiges}">

                    <p class="muted">

                        Aucun litige signalé pour cette réservation.

                    </p>

                </c:when>

                <c:otherwise>

                    <c:forEach var="litige" items="${litiges}">

                        <article class="litige-item">

                            <div class="card-heading">

                                <h3>Litige n°${litige.id}</h3>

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

                            <p class="muted">

                                Signalé le
                                    ${litige.dateCreation.toLocalDate()}

                            </p>

                            <p>

                                <c:out value="${litige.description}"/>

                            </p>

                            <!-- CLOTURER UN LITIGE -->

                            <c:if test="${proprietaire
                                          and litige.statut eq 'OUVERT'}">

                                <form action="${ctx}/litiges"
                                      method="post"
                                      onsubmit="return confirm('Voulez-vous clôturer ce litige ?');">

                                    <input type="hidden"
                                           name="action"
                                           value="cloturer">

                                    <input type="hidden"
                                           name="litigeId"
                                           value="${litige.id}">

                                    <input type="hidden"
                                           name="reservationId"
                                           value="${reservation.id}">

                                    <button class="btn btn-primary"
                                            type="submit">

                                        Clôturer le litige

                                    </button>

                                </form>

                            </c:if>

                        </article>

                    </c:forEach>

                </c:otherwise>

            </c:choose>

            <!-- SIGNALER UN LITIGE -->

            <c:if test="${reservation.statut eq 'CONFIRMEE'
                          or reservation.statut eq 'TERMINEE'}">

                <form action="${ctx}/litiges"
                      method="post">

                    <input type="hidden"
                           name="action"
                           value="signaler">

                    <input type="hidden"
                           name="reservationId"
                           value="${reservation.id}">

                    <div class="field">

                        <label for="description-litige">

                            Signaler un problème

                        </label>

                        <textarea id="description-litige"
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

    <!-- =========================
         GESTION DES AVIS
    ========================== -->

    <section class="espace-card">

        <h2>Avis sur la location</h2>

        <c:choose>

            <!-- AVIS EXISTANT -->

            <c:when test="${not empty avis}">

                <article class="avis-card">

                    <div class="card-heading">

                        <div>

                            <strong>

                                <c:out value="${reservation.locataire.nom}"/>

                            </strong>

                            <p class="muted">

                                Locataire vérifié

                            </p>

                        </div>

                        <span class="muted">

                                ${avis.datePublication.toLocalDate()}

                        </span>

                    </div>

                    <!-- AFFICHAGE DES ETOILES -->

                    <div class="avis-stars">

                        <c:forEach var="etoile"
                                   begin="1"
                                   end="5">

                            <span class="${etoile le avis.note
                                          ? 'star-active'
                                          : 'star-empty'}"
                                  aria-hidden="true">

                                ★

                            </span>

                        </c:forEach>

                        <span class="avis-note">

                            ${avis.note}/5

                        </span>

                    </div>

                    <!-- COMMENTAIRE -->

                    <p class="avis-commentaire">

                        <c:out value="${avis.commentaire}"/>

                    </p>

                </article>

            </c:when>

            <!-- LOCATION NON TERMINEE -->

            <c:when test="${reservation.statut ne 'TERMINEE'}">

                <p class="muted">

                    Un avis pourra être publié une fois
                    la location terminée.

                </p>

            </c:when>

            <!-- AUCUN AVIS -->

            <c:otherwise>

                <p class="muted">

                    Aucun avis n'a encore été publié
                    pour cette réservation.

                </p>

            </c:otherwise>

        </c:choose>

        <!-- ACTIONS DU LOCATAIRE -->

        <c:if test="${not proprietaire
                      and reservation.statut eq 'TERMINEE'}">

            <div class="action-row">

                <a class="btn btn-primary"
                   href="${ctx}/avis?reservationId=${reservation.id}">

                        ${empty avis
                                ? 'Donner mon avis'
                                : 'Modifier mon avis'}

                </a>

                <c:if test="${not empty avis}">

                    <form action="${ctx}/avis"
                          method="post"
                          onsubmit="return confirm('Supprimer définitivement votre avis ?');">

                        <input type="hidden"
                               name="action"
                               value="supprimer">

                        <input type="hidden"
                               name="reservationId"
                               value="${reservation.id}">

                        <button class="btn btn-danger"
                                type="submit">

                            Supprimer mon avis

                        </button>

                    </form>

                </c:if>

            </div>

        </c:if>

    </section>

</main>

</body>
</html>