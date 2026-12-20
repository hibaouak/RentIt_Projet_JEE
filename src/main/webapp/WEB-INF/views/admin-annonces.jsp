<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Gestion des annonces | RentIt</title>

  <link rel="stylesheet"
        href="${pageContext.request.contextPath}/assets/css/style.css">
  <link rel="stylesheet"
        href="${pageContext.request.contextPath}/assets/css/espace.css">
  <link rel="stylesheet"
        href="${pageContext.request.contextPath}/assets/css/admin.css?v=2">
  <link rel="stylesheet"
        href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.7.2/css/all.min.css">
</head>

<body class="admin-page">

<jsp:include page="components/navbar-admin.jsp"/>

<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<main class="container page-espace admin-main">

  <a class="back-link" href="${ctx}/admin">
    ← Retour au tableau de bord
  </a>

  <div class="admin-welcome">
    <div>
      <h1>Gestion des annonces</h1>
      <p>Supervisez le matériel publié sur RentIt.</p>
    </div>

    <i class="fa-solid fa-box-open"></i>
  </div>

  <c:if test="${param.success eq '1'}">
    <div class="alert-success">
      L'annonce a été modifiée avec succès.
    </div>
  </c:if>

  <div class="admin-filter-bar">

    <form action="${ctx}/admin/annonces"
          method="get"
          class="admin-filter-form">

      <div class="admin-filter-field">
        <label for="motCle">Recherche</label>

        <input type="text"
               id="motCle"
               name="motCle"
               placeholder="Produit ou propriétaire..."
               value="<c:out value='${motCle}'/>">
      </div>

      <div class="admin-filter-field">
        <label for="statut">État de l'annonce</label>

        <select name="statut" id="statut">

          <option value="TOUS"
          ${statut eq 'TOUS' ? 'selected' : ''}>
            Toutes les annonces
          </option>

          <option value="ACTIVE"
          ${statut eq 'ACTIVE' ? 'selected' : ''}>
            Actives
          </option>

          <option value="INACTIVE"
          ${statut eq 'INACTIVE' ? 'selected' : ''}>
            Inactives
          </option>

        </select>
      </div>

      <button type="submit" class="btn btn-primary">
        <i class="fa-solid fa-magnifying-glass"></i>
        Rechercher
      </button>

    </form>

    <span class="admin-result-count">
            ${fn:length(annonces)} annonce(s)
        </span>

  </div>

  <section class="espace-card admin-table-card">

    <c:choose>

      <c:when test="${empty annonces}">
        <div class="admin-empty">
          <i class="fa-solid fa-box-open"></i>
          <h2>Aucune annonce trouvée</h2>
        </div>
      </c:when>

      <c:otherwise>

        <div class="admin-table-wrap" tabindex="0">

          <table class="admin-table admin-table-annonces">

            <thead>
            <tr>
              <th>Photo</th>
              <th>Matériel</th>
              <th>Propriétaire</th>
              <th>Prix / jour</th>
              <th>État</th>
              <th>Actions</th>
            </tr>
            </thead>

            <tbody>

            <c:forEach var="a" items="${annonces}">

              <tr>

                <td>

                  <c:choose>

                    <c:when test="${not empty a.image}">

                      <c:choose>

                        <c:when test="${a.image.matches('[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}[.]png')}">

                          <c:url var="imageUrl"
                                 value="/photos/${a.image}"/>

                        </c:when>

                        <c:otherwise>

                          <c:url var="imageUrl"
                                 value="/assets/images/${a.image}"/>

                        </c:otherwise>

                      </c:choose>

                      <img class="admin-product-image"
                           loading="lazy"
                           src="<c:out value='${imageUrl}'/>"
                           alt="<c:out value='${a.titre}'/>">

                    </c:when>

                    <c:otherwise>

                                            <span class="admin-product-placeholder">
                                                <i class="fa-solid fa-box"></i>
                                            </span>

                    </c:otherwise>

                  </c:choose>

                </td>

                <td>
                  <strong>
                    <c:out value="${a.titre}"/>
                  </strong>

                  <p class="muted">
                    Annonce #${a.id}
                  </p>
                </td>

                <td>
                  <c:out value="${a.proprietaire.nom}"/>
                </td>

                <td>

                  <strong>

                    <fmt:formatNumber
                            value="${a.prixParJour}"
                            minFractionDigits="2"
                            maxFractionDigits="2"/>

                    DH

                  </strong>

                </td>

                <td>

                                    <span class="admin-status ${a.active ? 'admin-status-cloture' : 'admin-status-ouvert'}">

                                        ${a.active ? 'Active' : 'Inactive'}

                                    </span>

                </td>

                <td>

                  <form method="post"
                        action="${ctx}/admin/annonces"
                        onsubmit="return confirm('Confirmer la modification de cette annonce ?');">

                    <input type="hidden"
                           name="annonceId"
                           value="${a.id}">

                    <input type="hidden"
                           name="csrfAdminAnnonce"
                           value="<c:out value='${sessionScope.csrfAdminAnnonce}'/>">

                    <input type="hidden"
                           name="action"
                           value="${a.active ? 'desactiver' : 'reactiver'}">

                    <button type="submit"
                            class="btn ${a.active ? 'btn-danger' : 'btn-primary'}">

                        ${a.active ? 'Désactiver' : 'Réactiver'}

                    </button>

                  </form>

                </td>

              </tr>

            </c:forEach>

            </tbody>

          </table>

        </div>

      </c:otherwise>

    </c:choose>

  </section>

</main>

</body>
</html>