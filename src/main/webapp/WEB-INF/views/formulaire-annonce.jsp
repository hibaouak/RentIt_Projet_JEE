<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="modification"
       value="${param.action eq 'modifier' or not empty annonce}" />

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Formulaire annonce | RentIt</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css">
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/proprietaire.css">
</head>

<body class="owner-page">

<%@ include file="components/navbar-proprietaire.jsp" %>

<main class="container owner-main">

    <header class="owner-heading">
        <div>
            <span class="owner-eyebrow">Mon materiel</span>

            <h1>
                ${modification ? 'Modifier mon annonce' : 'Nouvelle annonce'}
            </h1>

            <p class="owner-subtitle">
                Presentez votre materiel et definissez son prix par jour.
            </p>
        </div>

        <a class="btn btn-outline"
           href="${pageContext.request.contextPath}/annonces">
            Retour aux annonces
        </a>
    </header>

    <section class="owner-panel">

        <c:if test="${not empty erreur}">
            <div class="alert-error">
                <c:out value="${erreur}" />
            </div>
        </c:if>

        <form method="post"
              action="${pageContext.request.contextPath}/annonces"
              enctype="multipart/form-data">

            <input type="hidden" name="csrfAnnonce"
                   value="<c:out value='${sessionScope.csrfAnnonce}'/>">

            <c:choose>
                <c:when test="${modification}">
                    <input type="hidden" name="action" value="modifier">

                    <input type="hidden" name="id"
                           value="<c:out value='${not empty annonce ? annonce.id : param.id}'/>">
                </c:when>

                <c:otherwise>
                    <input type="hidden" name="action" value="ajouter">
                </c:otherwise>
            </c:choose>

            <div>
                <label for="titre">Titre du materiel</label><br>

                <input type="text" id="titre" name="titre"
                       maxlength="150"
                       placeholder="Ex. Perceuse Bosch avec accessoires"
                       value="<c:out value='${not empty erreur ? param.titre : annonce.titre}'/>"
                       required>
            </div>

            <div>
                <label for="description">Description</label><br>

                <textarea id="description" name="description"
                          rows="5"
                          placeholder="Etat, accessoires et informations utiles..."
                          required><c:out value="${not empty erreur ? param.description : annonce.description}" /></textarea>
            </div>

            <div>
                <label for="prixParJour">Prix par jour (DH)</label><br>

                <input type="number" id="prixParJour" name="prixParJour"
                       min="0.01" max="99999999.99" step="0.01"
                       placeholder="60.00"
                       value="<c:out value='${not empty erreur ? param.prixParJour : annonce.prixParJour}'/>"
                       required>
            </div>

            <div class="owner-actions">
            <div>
            <c:if test="${not empty annonce.photo}">
                <div>
                    <p>Photo actuelle</p>

                    <img class="owner-photo-preview"
                         src="${pageContext.request.contextPath}/photos/${annonce.photo}"
                         alt="<c:out value='${annonce.titre}'/>">
                </div>
            </c:if>
                <label for="photo">Photo du materiel</label><br>

                <input type="file"
                       id="photo"
                       name="photo"
                       accept="image/jpeg,image/png">

                <p class="owner-subtitle">
                    JPG ou PNG, maximum 5 Mo et 12 megapixels.
                    En modification, laissez vide pour conserver la photo.
                    Apres une erreur, selectionnez de nouveau votre fichier.
                </p>
            </div>
                <button type="submit" class="btn btn-primary">

                    ${modification ? 'Enregistrer les modifications' : 'Publier mon annonce'}
                </button>

                <a class="btn btn-outline"
                   href="${pageContext.request.contextPath}/annonces">
                    Annuler
                </a>
            </div>

        </form>
    </section>

</main>

</body>
</html>