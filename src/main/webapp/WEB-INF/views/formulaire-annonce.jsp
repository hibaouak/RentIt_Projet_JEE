<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>RentIt - Formulaire annonce</title>
</head>
<body>

<c:set var="modification"
       value="${param.action eq 'modifier' or not empty annonce}" />

<h1>
    <c:choose>
        <c:when test="${modification}">
            Modifier mon annonce
        </c:when>
        <c:otherwise>
            Ajouter une annonce
        </c:otherwise>
    </c:choose>
</h1>

<p><c:out value="${erreur}" /></p>

<form method="post"
      action="${pageContext.request.contextPath}/annonces">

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

    <label for="titre">Titre</label><br>
    <input type="text"
           id="titre"
           name="titre"
           maxlength="150"
           value="<c:out value='${not empty erreur ? param.titre : annonce.titre}'/>"
           required>
    <br><br>

    <label for="description">Description</label><br>
    <textarea id="description"
              name="description"
              rows="5"
              cols="45"
              required><c:out value="${not empty erreur ? param.description : annonce.description}" /></textarea>
    <br><br>

    <label for="prixParJour">Prix par jour (DH)</label><br>
    <input type="number"
           id="prixParJour"
           name="prixParJour"
           min="0.01"
           max="99999999.99"
           step="0.01"
           value="<c:out value='${not empty erreur ? param.prixParJour : annonce.prixParJour}'/>"
           required>
    <br><br>

    <button type="submit">Enregistrer</button>
</form>

<p>
    <a href="${pageContext.request.contextPath}/annonces">
        Retour a mes annonces
    </a>
</p>

</body>
</html>