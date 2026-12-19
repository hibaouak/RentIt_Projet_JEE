<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html>
<html lang="fr">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Catalogue | RentIt</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/catalogue.css">

    <link rel="stylesheet"
          href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.7.2/css/all.min.css">

</head>

<body>

<%@ include file="components/navbar-locataire.jsp" %>

<!-- Section principale -->

<section class="hero">

    <div class="container hero-content">

        <span class="hero-label">
            <i class="fa-solid fa-leaf"></i>
            LOUEZ PLUS, ACHETEZ MOINS
        </span>

        <h1>Trouvez ce dont vous avez besoin.</h1>

        <p>
            Louez du matériel auprès de particuliers,
            simplement et en toute confiance.
        </p>

        <form class="search-form"
              action="${pageContext.request.contextPath}/catalogue"
              method="get">

            <i class="fa-solid fa-magnifying-glass"></i>

            <input type="text"
                   name="motCle"
                   placeholder="Que souhaitez-vous louer ?"
                   value="<c:out value='${motCle}'/>">

            <button type="submit" class="btn btn-primary">
                Rechercher
            </button>

        </form>

    </div>

</section>

<!-- Catalogue -->

<main class="container catalogue">

    <div class="section-header">

        <div>

            <span class="section-label">EXPLORER</span>

            <h2>Annonces disponibles</h2>

            <p>Trouvez le matériel adapté à vos besoins.</p>

        </div>

        <span class="results-count">
            ${fn:length(annonces)} annonce(s)
        </span>

    </div>

    <!-- Messages d'erreur -->

    <c:if test="${not empty erreur}">

        <div class="alert-error">

            <c:out value="${erreur}"/>

        </div>

    </c:if>

    <div class="catalogue-layout">

        <!-- Filtres -->

        <aside class="filters">

            <h3>
                <i class="fa-solid fa-sliders"></i>
                Filtres
            </h3>

            <form action="${pageContext.request.contextPath}/catalogue"
                  method="get">

                <input type="hidden"
                       name="motCle"
                       value="<c:out value='${motCle}'/>">

                <div class="filter-group">

                    <label for="prixMin">
                        Prix minimum (DH)
                    </label>

                    <input type="number"
                           id="prixMin"
                           name="prixMin"
                           min="0"
                           step="0.01"
                           placeholder="0"
                           value="<c:out value='${prixMin}'/>">

                </div>

                <div class="filter-group">

                    <label for="prixMax">
                        Prix maximum (DH)
                    </label>

                    <input type="number"
                           id="prixMax"
                           name="prixMax"
                           min="0"
                           step="0.01"
                           placeholder="1000"
                           value="<c:out value='${prixMax}'/>">

                </div>

                <div class="filter-group">

                    <label for="tri">
                        Trier par
                    </label>

                    <select name="tri" id="tri">

                        <option value="normal"
                        ${empty tri or tri eq 'normal' ? 'selected' : ''}>
                            Plus récentes
                        </option>

                        <option value="asc"
                        ${tri eq 'asc' ? 'selected' : ''}>
                            Prix croissant
                        </option>

                        <option value="desc"
                        ${tri eq 'desc' ? 'selected' : ''}>
                            Prix décroissant
                        </option>

                    </select>

                </div>

                <button type="submit"
                        class="btn btn-primary full-width">

                    Appliquer les filtres

                </button>

                <a class="reset-link"
                   href="${pageContext.request.contextPath}/catalogue">

                    Réinitialiser

                </a>

            </form>

        </aside>

        <!-- Liste des annonces -->

        <section class="annonces-section">

            <c:choose>

                <c:when test="${empty annonces}">

                    <div class="empty-state">

                        <i class="fa-solid fa-box-open"></i>

                        <h3>Aucune annonce trouvée</h3>

                        <p>
                            Essayez de modifier vos critères
                            de recherche.
                        </p>

                        <a class="btn btn-primary"
                           href="${pageContext.request.contextPath}/catalogue">

                            Voir toutes les annonces

                        </a>

                    </div>

                </c:when>

                <c:otherwise>

                    <div class="annonces-grid">

                        <c:forEach var="annonce"
                                   items="${annonces}">

                            <article class="annonce-card">

                                <!-- Image du produit -->

                                <div class="annonce-image">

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

                                            <img class="catalogue-product-photo"
                                                 src="<c:out value='${imageUrl}'/>"
                                                 alt="<c:out value='${annonce.titre}'/>"
                                                 loading="lazy">

                                        </c:when>

                                        <c:otherwise>

                                            <i class="fa-solid fa-box"></i>

                                        </c:otherwise>

                                    </c:choose>

                                    <span class="available-badge">

                                        <i class="fa-solid fa-circle"></i>

                                        Active

                                    </span>

                                </div>

                                <!-- Informations du produit -->

                                <div class="annonce-content">

                                    <h3>

                                        <c:out value="${annonce.titre}"/>

                                    </h3>

                                    <p class="annonce-description">

                                        <c:out value="${annonce.description}"/>

                                    </p>

                                    <div class="annonce-owner">

                                        <i class="fa-regular fa-user"></i>

                                        <c:out value="${annonce.proprietaire.nom}"/>

                                    </div>

                                    <div class="annonce-footer">

                                        <div class="price">

                                            <strong>

                                                <fmt:formatNumber
                                                        value="${annonce.prixParJour}"
                                                        minFractionDigits="2"
                                                        maxFractionDigits="2"/>

                                                DH

                                            </strong>

                                            <span>/ jour</span>

                                        </div>

                                        <a class="btn btn-primary"
                                           href="${pageContext.request.contextPath}/catalogue?id=${annonce.id}">

                                            Voir

                                            <i class="fa-solid fa-arrow-right"></i>

                                        </a>

                                    </div>

                                </div>

                            </article>

                        </c:forEach>

                    </div>

                </c:otherwise>

            </c:choose>

        </section>

    </div>

</main>

<!-- Footer -->

<footer class="footer">

    <div class="container footer-content">

        <span class="logo">RentIt.</span>

        <p>La location entre particuliers, autrement.</p>

        <span>© 2026 RentIt</span>

    </div>

</footer>

</body>
</html>