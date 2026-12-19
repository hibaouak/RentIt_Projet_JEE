<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Inscription | RentIt</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/auth.css">

    <link rel="stylesheet"
          href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.7.2/css/all.min.css">

</head>

<body>

<div class="auth-layout">

    <!-- Partie gauche -->

    <section class="auth-banner">

        <a class="brand"
           href="${pageContext.request.contextPath}/connexion">
            RentIt.
        </a>

        <div class="banner-content">

            <span>REJOIGNEZ NOTRE COMMUNAUTÉ</span>

            <h1>
                Partagez davantage.<br>
                Dépensez moins.
            </h1>

            <p>
                Louez le matériel dont vous avez besoin
                ou rentabilisez vos équipements.
            </p>

            <div class="auth-benefits">

                <div>
                    <i class="fa-solid fa-circle-check"></i>
                    Une inscription gratuite
                </div>

                <div>
                    <i class="fa-solid fa-circle-check"></i>
                    Une location simplifiée
                </div>

                <div>
                    <i class="fa-solid fa-circle-check"></i>
                    Une consommation responsable
                </div>

            </div>

        </div>

        <p class="copyright">© 2026 RentIt</p>

    </section>

    <!-- Partie droite -->

    <section class="auth-section">

        <div class="auth-card register-card">

            <span class="auth-label">COMMENCER</span>

            <h2>Créer un compte</h2>

            <p class="auth-subtitle">
                Rejoignez la communauté RentIt.
            </p>

            <!-- Message d'erreur -->

            <c:if test="${not empty erreur}">

                <div class="alert-error">
                    <c:out value="${erreur}"/>
                </div>

            </c:if>

            <!-- Formulaire -->

            <form method="post"
                  action="${pageContext.request.contextPath}/inscription">

                <div class="form-group">

                    <label for="nom">Nom complet</label>

                    <input type="text"
                           id="nom"
                           name="nom"
                           placeholder="Votre nom complet"
                           value="<c:out value='${param.nom}'/>"
                           maxlength="100"
                           autocomplete="name"
                           required>

                </div>

                <div class="form-group">

                    <label for="email">Adresse e-mail</label>

                    <input type="email"
                           id="email"
                           name="email"
                           placeholder="exemple@email.com"
                           value="<c:out value='${param.email}'/>"
                           maxlength="255"
                           autocomplete="email"
                           required>

                </div>

                <div class="form-group">

                    <label for="motDePasse">Mot de passe</label>

                    <div class="password-field">

                        <input type="password"
                               id="motDePasse"
                               name="motDePasse"
                               placeholder="Votre mot de passe"
                               minlength="8"
                               maxlength="72"
                               autocomplete="new-password"
                               required>

                        <button type="button"
                                id="togglePassword"
                                class="password-toggle"
                                aria-label="Afficher le mot de passe">

                            <i class="fa-regular fa-eye"></i>

                        </button>

                    </div>

                    <small class="form-hint">
                        Au moins 8 caractères.
                    </small>

                </div>

                <!-- Choix du rôle -->

                <fieldset class="role-fieldset">

                    <legend>Je souhaite</legend>

                    <div class="role-options">

                        <!-- Locataire -->

                        <label class="role-option">

                            <input type="radio"
                                   name="role"
                                   value="LOCATAIRE"
                            ${param.role ne 'PROPRIETAIRE' ? 'checked' : ''}
                                   required>

                            <div class="role-card">

                                <i class="fa-solid fa-bag-shopping"></i>

                                <strong>Locataire</strong>

                                <small>Louer du matériel</small>

                            </div>

                        </label>

                        <!-- Propriétaire -->

                        <label class="role-option">

                            <input type="radio"
                                   name="role"
                                   value="PROPRIETAIRE"
                            ${param.role eq 'PROPRIETAIRE' ? 'checked' : ''}
                                   required>

                            <div class="role-card">

                                <i class="fa-solid fa-box-open"></i>

                                <strong>Propriétaire</strong>

                                <small>Proposer du matériel</small>

                            </div>

                        </label>

                    </div>

                </fieldset>

                <button type="submit"
                        class="btn btn-primary auth-button">

                    Créer mon compte

                </button>

            </form>

            <p class="auth-bottom">

                Vous avez déjà un compte ?

                <a href="${pageContext.request.contextPath}/connexion">
                    Se connecter
                </a>

            </p>

        </div>

    </section>

</div>

<script>

    const password = document.getElementById("motDePasse");
    const toggle = document.getElementById("togglePassword");

    toggle.addEventListener("click", function () {

        const visible = password.type === "password";

        password.type = visible ? "text" : "password";

        toggle.innerHTML = visible
            ? '<i class="fa-regular fa-eye-slash"></i>'
            : '<i class="fa-regular fa-eye"></i>';

        toggle.setAttribute(
            "aria-label",
            visible
                ? "Masquer le mot de passe"
                : "Afficher le mot de passe"
        );

    });

</script>

</body>

</html>