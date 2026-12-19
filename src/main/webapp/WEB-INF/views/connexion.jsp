<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Connexion | RentIt</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/auth.css">
</head>

<body>

<div class="auth-layout">

    <section class="auth-banner">

        <a class="brand">RentIt.</a>

        <div class="banner-content">
            <span>LOCATION ENTRE PARTICULIERS</span>

            <h1>Louez plus.<br>Achetez moins.</h1>

            <p>
                Découvrez une nouvelle façon de partager
                et de louer du matériel en toute simplicité.
            </p>
        </div>

        <p class="copyright">© 2026 RentIt</p>

    </section>

    <section class="auth-section">

        <div class="auth-card">

            <span class="auth-label">BIENVENUE</span>

            <h2>Connectez-vous</h2>

            <p class="auth-subtitle">
                Accédez à votre espace RentIt.
            </p>

            <c:if test="${not empty erreur}">
                <div class="alert-error" role="alert">
                    <c:out value="${erreur}" />
                </div>
            </c:if>

            <c:if test="${param.inscription eq 'success'}">
                <div class="alert-success">
                    Compte créé avec succès.
                    Vous pouvez vous connecter.
                </div>
            </c:if>

            <c:if test="${param.supprime eq '1'}">
                <div class="alert-success">
                    Votre compte a été supprimé.
                </div>
            </c:if>

            <form method="post"
                  action="${pageContext.request.contextPath}/connexion">

                <div class="form-group">
                    <label for="email">Adresse e-mail</label>

                    <input type="email"
                           id="email"
                           name="email"
                           placeholder="exemple@email.com"
                           autocomplete="username"
                           maxlength="255"
                           required>
                </div>

                <div class="form-group">
                    <label for="motDePasse">Mot de passe</label>

                    <input type="password"
                           id="motDePasse"
                           name="motDePasse"
                           placeholder="Votre mot de passe"
                           autocomplete="current-password"
                           required>
                </div>

                <button type="submit"
                        class="btn btn-primary auth-button">
                    Se connecter
                </button>

            </form>

            <p class="auth-bottom">
                Vous n'avez pas encore de compte ?

                <a href="${pageContext.request.contextPath}/inscription">
                    S'inscrire
                </a>
            </p>

        </div>

    </section>

</div>

</body>
</html>