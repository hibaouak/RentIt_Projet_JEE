<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:choose>

  <c:when test="${sessionScope.utilisateur.role eq 'PROPRIETAIRE'}">

    <nav class="navbar">

      <div class="container navbar-content">

        <a class="logo"
           href="${pageContext.request.contextPath}/annonces">
          RentIt.
        </a>

        <div class="nav-links">

          <a href="${pageContext.request.contextPath}/annonces">
            Mes annonces
          </a>

          <a href="${pageContext.request.contextPath}/demandes">
            Demandes reçues
          </a>

          <a href="${pageContext.request.contextPath}/statistiques">
            Statistiques
          </a>

          <a href="${pageContext.request.contextPath}/profil">
            Mon profil
          </a>

        </div>

        <div class="nav-user">

          <form action="${pageContext.request.contextPath}/deconnexion"
                method="post">

            <button type="submit" class="btn btn-outline">
              Déconnexion
            </button>

          </form>

        </div>

      </div>

    </nav>

  </c:when>

  <c:otherwise>

    <jsp:include page="navbar-locataire.jsp"/>

  </c:otherwise>

</c:choose>