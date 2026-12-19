<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html>
<html lang="fr">

<head>

  <meta charset="UTF-8">
  <meta name="viewport"
        content="width=device-width, initial-scale=1.0">

  <title>Gestion des utilisateurs | RentIt</title>

  <link rel="stylesheet"
        href="${pageContext.request.contextPath}/assets/css/style.css">

  <link rel="stylesheet"
        href="${pageContext.request.contextPath}/assets/css/espace.css">

  <link rel="stylesheet"
        href="${pageContext.request.contextPath}/assets/css/admin.css">

  <link rel="stylesheet"
        href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.7.2/css/all.min.css">

</head>

<body>

<jsp:include page="components/navbar-admin.jsp"/>

<c:set var="ctx"
       value="${pageContext.request.contextPath}"/>

<main class="container page-espace">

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
          class="admin-filter-form">

      <input type="text"
             name="motCle"
             placeholder="Nom ou adresse e-mail..."
             value="<c:out value='${motCle}'/>">

      <select name="role">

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

      <select name="statut">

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

      <button type="submit"
              class="btn btn-primary">

        Rechercher

      </button>

    </form>

    <span class="muted">
            ${fn:length(utilisateurs)} utilisateur(s)
        </span>

  </div>

  <section class="espace-card">

    <c:choose>

      <c:when test="${empty utilisateurs}">

        <div class="admin-empty">

          <i class="fa-solid fa-users"></i>

          <h2>Aucun utilisateur trouvé</h2>

        </div>

      </c:when>

      <c:otherwise>

        <div class="admin-table-wrap">

          <table class="admin-table">

            <thead>

            <tr>

              <th>ID</th>
              <th>Nom</th>
              <th>Email</th>
              <th>Rôle</th>
              <th>État</th>
              <th>Actions</th>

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

                                    <span class="admin-role">
                                        <c:out value="${u.role}"/>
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

                        <c:choose>

                          <c:when test="${u.actif}">

                            <input type="hidden"
                                   name="action"
                                   value="suspendre">

                            <button type="submit"
                                    class="btn btn-danger">

                              Suspendre

                            </button>

                          </c:when>

                          <c:otherwise>

                            <input type="hidden"
                                   name="action"
                                   value="reactiver">

                            <button type="submit"
                                    class="btn btn-primary">

                              Réactiver

                            </button>

                          </c:otherwise>

                        </c:choose>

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