<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Mon profil | RentIt</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/espace.css">

    <link rel="stylesheet"
          href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.7.2/css/all.min.css">
</head>

<body>

<jsp:include page="components/navbar-espace.jsp"/>

<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<main class="container page-espace">

    <div class="page-heading">

        <h1>Mon profil</h1>

        <p>Gérez vos informations personnelles et votre compte.</p>

    </div>

    <c:if test="${param.success eq '1'}">

        <div class="alert-success">
            Votre profil a été mis à jour.
        </div>

    </c:if>

    <c:if test="${not empty erreur}">

        <div class="alert-error">
            <c:out value="${erreur}"/>
        </div>

    </c:if>

    <div class="espace-grid">

        <!-- INFORMATIONS DU PROFIL -->

        <section class="espace-card">

            <div class="profile-avatar">
                <i class="fa-solid fa-user" aria-hidden="true"></i>
            </div>

            <h2>
                <c:out value="${profil.nom}"/>
            </h2>

            <p class="muted">
                <c:out value="${profil.email}"/>
            </p>

            <div class="action-row">

                <span class="status status-CONFIRMEE">

                    ${profil.role eq 'LOCATAIRE'
                            ? 'Locataire'
                            : 'Propriétaire'}

                </span>

            </div>

        </section>

        <!-- MODIFICATION DU PROFIL -->

        <section class="espace-card">

            <h2>Informations personnelles</h2>

            <form action="${ctx}/profil" method="post">

                <input type="hidden" name="action" value="modifier">

                <div class="field">

                    <label for="nom">Nom complet</label>

                    <input type="text"
                           id="nom"
                           name="nom"
                           maxlength="100"
                           value="<c:out value='${profil.nom}'/>"
                           required>

                </div>

                <div class="field">

                    <label for="email">Adresse e-mail</label>

                    <input type="email"
                           id="email"
                           name="email"
                           maxlength="255"
                           value="<c:out value='${profil.email}'/>"
                           required>

                </div>

                <div class="field">

                    <label for="role">Type de compte</label>

                    <input type="text"
                           id="role"
                           value="${profil.role eq 'LOCATAIRE'
                                    ? 'Locataire'
                                    : 'Propriétaire'}"
                           readonly>

                </div>

                <button class="btn btn-primary" type="submit">
                    Enregistrer les modifications
                </button>

            </form>

        </section>

    </div>

    <!-- SUPPRESSION DU COMPTE -->

    <section class="espace-card danger-zone">

        <h2>Supprimer mon compte</h2>

        <p>
            Cette action est définitive.
            Confirmez votre mot de passe pour supprimer votre compte.
        </p>

        <form action="${ctx}/profil"
              method="post"
              onsubmit="return confirm('Voulez-vous vraiment supprimer définitivement votre compte ?');">

            <input type="hidden" name="action" value="supprimer">

            <div class="field">

                <label for="motDePasse">Mot de passe actuel</label>

                <input type="password"
                       id="motDePasse"
                       name="motDePasse"
                       autocomplete="current-password"
                       placeholder="Saisissez votre mot de passe"
                       required>

            </div>

            <button class="btn btn-danger" type="submit">
                Supprimer définitivement mon compte
            </button>

        </form>

    </section>

</main>

</body>
</html>