<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">

  <title>Gestion des utilisateurs | RentIt</title>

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
      <h1>Gestion des utilisateurs</h1>
      <p>Consultez et gérez les comptes RentIt.</p>
    </div>
    <i class="fa-solid fa-users"></i>
  </div>

  <c:if test="${param.success eq '1'}">
    <div class="alert-success">
      Le compte a été modifié avec succès.
    </div>
  </c:if>

  <div class="admin-filter-bar">

    <form method="get"
          action="${ctx}/admin/utilisateurs"
          class="admin-filter-form admin-filter-utilisateurs">

      <div class="admin-filter-field">
        <label for="motCle">Recherche</label>

        <input type="text"
               id="motCle"
               name="motCle"
               placeholder="Nom ou adresse e-mail..."
               value="<c:out value='${motCle}'/>">
      </div>

      <div class="admin-filter-field">
        <label for="role">Rôle</label>

        <select name="role" id="role">

          <option value="TOUS"
          ${role eq 'TOUS' ? 'selected' : ''}>
            Tous les rôles
          </option>

          <option value="LOCATAIRE"
          ${role eq 'LOCATAIRE' ? 'selected' : ''}>
            Locataires
          </option>

          <option value="PROPRIETAIRE"
          ${role eq 'PROPRIETAIRE' ? 'selected' : ''}>
            Propriétaires
          </option>

          <option value="ADMIN"
          ${role eq 'ADMIN' ? 'selected' : ''}>
            Administrateurs
          </option>

        </select>
      </div>

      <div class="admin-filter-field">
        <label for="statut">État du compte</label>

        <select name="statut" id="statut">

          <option value="TOUS"
          ${statut eq 'TOUS' ? 'selected' : ''}>
            Tous les états
          </option>

          <option value="ACTIF"
          ${statut eq 'ACTIF' ? 'selected' : ''}>
            Actifs
          </option>

          <option value="SUSPENDU"
          ${statut eq 'SUSPENDU' ? 'selected' : ''}>
            Suspendus
          </option>

        </select>
      </div>

      <button type="submit" class="btn btn-primary">
        <i class="fa-solid fa-magnifying-glass"></i>
        Rechercher
      </button>

    </form>

    <span class="admin-result-count">
            ${fn:length(utilisateurs)} utilisateur(s)
        </span>

  </div>

  <section class="espace-card admin-table-card">

    <c:choose>

      <c:when test="${empty utilisateurs}">
        <div class="admin-empty">
          <i class="fa-solid fa-users"></i>
          <h2>Aucun utilisateur trouvé</h2>
        </div>
      </c:when>

      <c:otherwise>

        <div class="admin-table-wrap" tabindex="0">

          <table class="admin-table admin-table-utilisateurs">

            <thead>
            <tr>
              <th scope="col">ID</th>
              <th scope="col">Nom</th>
              <th scope="col">Email</th>
              <th scope="col">Rôle</th>
              <th scope="col">État</th>
              <th scope="col">Actions</th>
            </tr>
            </thead>

            <tbody>

            <c:forEach var="u" items="${utilisateurs}">

              <tr>

                <td>#${u.id}</td>

                <td>
                  <strong>
                    <c:out value="${u.nom}"/>
                  </strong>
                </td>

                <td>
                  <c:out value="${u.email}"/>
                </td>

                <td>
                                    <span class="admin-user-role role-${u.role}">

                                        <c:choose>
                                          <c:when test="${u.role eq 'ADMIN'}">
                                            Administrateur
                                          </c:when>

                                          <c:when test="${u.role eq 'PROPRIETAIRE'}">
                                            Propriétaire
                                          </c:when>

                                          <c:otherwise>
                                            Locataire
                                          </c:otherwise>
                                        </c:choose>

                                    </span>
                </td>

                <td>

                  <c:choose>

                    <c:when test="${u.actif}">
                                            <span class="admin-status admin-status-cloture">
                                                Actif
                                            </span>
                    </c:when>

                    <c:otherwise>
                                            <span class="admin-status admin-status-ouvert">
                                                Suspendu
                                            </span>
                    </c:otherwise>

                  </c:choose>

                </td>

                <td>

                  <c:choose>

                    <c:when test="${u.role eq 'ADMIN'}">

                                            <span class="muted">
                                                <i class="fa-solid fa-shield-halved"></i>
                                                Protégé
                                            </span>

                    </c:when>

                    <c:otherwise>

                      <form method="post"
                            action="${ctx}/admin/utilisateurs"
                            onsubmit="return confirm('Confirmer cette modification du compte ?');">

                        <input type="hidden"
                               name="utilisateurId"
                               value="${u.id}">

                        <input type="hidden"
                               name="csrfAdminUtilisateur"
                               value="<c:out value='${sessionScope.csrfAdminUtilisateur}'/>">

                        <input type="hidden"
                               name="action"
                               value="${u.actif ? 'suspendre' : 'reactiver'}">

                        <button type="submit"
                                class="btn ${u.actif ? 'btn-danger' : 'btn-primary'}">

                            ${u.actif ? 'Suspendre' : 'Réactiver'}

                        </button>

                      </form>

                    </c:otherwise>

                  </c:choose>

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