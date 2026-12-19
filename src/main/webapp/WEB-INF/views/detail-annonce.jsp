<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html>
<html lang="fr">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Détail de l'annonce | RentIt</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/espace.css">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/detail-annonce.css">

</head>

<body>

<jsp:include page="components/navbar-locataire.jsp"/>

<c:set var="ctx"
       value="${pageContext.request.contextPath}"/>

<main class="container page-espace">

    <a class="back-link" href="${ctx}/catalogue">
        ← Retour au catalogue
    </a>

    <div class="detail-layout">

        <!-- INFORMATIONS DU PRODUIT -->

        <section class="espace-card">

            <div class="product-image">

                <c:choose>

                    <c:when test="${not empty annonce.image}">

                        <c:choose>

                            <c:when test="${annonce.image.matches('[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}[.]png')}">

                                <c:url var="imageUrl"
                                       value="/photos/${annonce.image}"/>

                            </c:when>

                            <c:otherwise>

                                <c:url var="imageUrl"
                                       value="/assets/images/${annonce.image}"/>

                            </c:otherwise>

                        </c:choose>

                        <img src="<c:out value='${imageUrl}'/>"
                             alt="<c:out value='${annonce.titre}'/>">

                    </c:when>

                    <c:otherwise>

                        <p class="muted">
                            Aucune image disponible
                        </p>

                    </c:otherwise>

                </c:choose>

            </div>

            <h1 class="product-title">

                <c:out value="${annonce.titre}"/>

            </h1>

            <span class="status status-CONFIRMEE">
                Annonce active
            </span>

            <div class="product-description">

                <h2>Description</h2>

                <p>

                    <c:out value="${annonce.description}"/>

                </p>

            </div>

            <div class="owner-info">

                <span class="muted">Publié par</span>

                <strong>

                    <c:out value="${annonce.proprietaire.nom}"/>

                </strong>

            </div>

        </section>

        <!-- FORMULAIRE DE RESERVATION -->

        <aside class="espace-card booking-card">

            <div class="booking-price">

                <fmt:formatNumber
                        value="${annonce.prixParJour}"
                        minFractionDigits="2"
                        maxFractionDigits="2"/>

                DH

                <span>/ jour</span>

            </div>

            <h2>Réserver ce matériel</h2>

            <c:if test="${sessionScope.utilisateur.role eq 'LOCATAIRE'}">

                <form action="${ctx}/reservations"
                      method="post"
                      id="reservationForm"
                      data-prix="${annonce.prixParJour}">

                    <input type="hidden"
                           name="action"
                           value="demander">

                    <input type="hidden"
                           name="annonceId"
                           value="${annonce.id}">

                    <div class="field">

                        <label for="dateDebut">
                            Date de début
                        </label>

                        <input type="date"
                               id="dateDebut"
                               name="dateDebut"
                               required>

                    </div>

                    <div class="field">

                        <label for="dateFin">
                            Date de fin
                        </label>

                        <input type="date"
                               id="dateFin"
                               name="dateFin"
                               required>

                    </div>

                    <div class="booking-summary">

                        <div>

                            <span>Durée</span>

                            <strong id="nombreJours">
                                0 jour
                            </strong>

                        </div>

                        <div>

                            <span>Total estimé</span>

                            <strong id="montantTotal">
                                0 DH
                            </strong>

                        </div>

                    </div>

                    <button class="btn btn-primary booking-button"
                            type="submit">

                        Demander une réservation

                    </button>

                    <p class="muted booking-note">

                        Votre demande sera soumise à la validation
                        du propriétaire.

                    </p>

                </form>

            </c:if>

        </aside>

    </div>

    <!-- =========================
         AVIS DES LOCATAIRES
    ========================== -->

    <section class="espace-card reviews-section">

        <div class="card-heading">

            <div>

                <h2>Avis des locataires</h2>

                <p class="muted">
                    Découvrez les expériences des autres locataires.
                </p>

            </div>

            <span class="reviews-count">

                ${fn:length(avisAnnonce)} avis

            </span>

        </div>

        <c:choose>



            <c:when test="${empty avisAnnonce}">

                <div class="reviews-empty">

                    <p>

                        Aucun avis n'a encore été publié
                        pour ce matériel.

                    </p>

                </div>

            </c:when>



            <c:otherwise>

                <!-- CALCUL DE LA NOTE MOYENNE -->

                <c:set var="sommeNotes" value="${0}"/>

                <c:forEach var="a" items="${avisAnnonce}">

                    <c:set var="sommeNotes"
                           value="${sommeNotes + a.note}"/>

                </c:forEach>

                <div class="reviews-summary">

                    <strong>

                        <fmt:formatNumber
                                value="${sommeNotes / fn:length(avisAnnonce)}"
                                maxFractionDigits="1"/>

                        /5

                    </strong>

                    <span class="star-active">★</span>

                    <span class="muted">

                        Note moyenne sur
                        ${fn:length(avisAnnonce)} avis

                    </span>

                </div>



                <c:forEach var="a" items="${avisAnnonce}">

                    <article class="avis-card">

                        <div class="card-heading">

                            <div>

                                <strong>
                                    Locataire vérifié
                                </strong>

                                <p class="muted">

                                        ${a.datePublication.toLocalDate()}

                                </p>

                            </div>

                            <span class="status status-CONFIRMEE">

                                Location terminée

                            </span>

                        </div>

                        <!-- ETOILES -->

                        <div class="avis-stars">

                            <c:forEach var="i" begin="1" end="5">

                                <span class="${i le a.note
                                              ? 'star-active'
                                              : 'star-empty'}">

                                    ★

                                </span>

                            </c:forEach>

                            <span class="avis-note">

                                ${a.note}/5

                            </span>

                        </div>

                        <!-- COMMENTAIRE -->

                        <p class="avis-commentaire">

                            <c:out value="${a.commentaire}"/>

                        </p>

                    </article>

                </c:forEach>

            </c:otherwise>

        </c:choose>

    </section>

</main>

<script>

    const form = document.getElementById("reservationForm");

    if (form) {

        const debut = document.getElementById("dateDebut");

        const fin = document.getElementById("dateFin");

        const jours = document.getElementById("nombreJours");

        const montant = document.getElementById("montantTotal");

        const prix = Number(form.dataset.prix);

        const now = new Date();

        const today =
            now.getFullYear() + "-" +
            String(now.getMonth() + 1).padStart(2, "0") + "-" +
            String(now.getDate()).padStart(2, "0");

        debut.min = today;

        fin.min = today;

        function calculerTotal() {

            fin.min = debut.value || today;

            if (debut.value && fin.value
                && fin.value < debut.value) {

                fin.value = debut.value;

            }

            if (!debut.value || !fin.value) {

                jours.textContent = "0 jour";

                montant.textContent = "0 DH";

                return;
            }

            const dateDebut = Date.parse(debut.value);

            const dateFin = Date.parse(fin.value);

            const nombreJours =
                (dateFin - dateDebut) / 86400000 + 1;

            jours.textContent = nombreJours + " jour(s)";

            montant.textContent =
                (nombreJours * prix).toFixed(2) + " DH";
        }

        debut.addEventListener("change", calculerTotal);

        fin.addEventListener("change", calculerTotal);

        calculerTotal();
    }

</script>

</body>
</html>