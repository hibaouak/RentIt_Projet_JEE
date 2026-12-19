<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<nav class="navbar" aria-label="Navigation proprietaire">
    <div class="container navbar-content">

        <a class="logo"
           href="${pageContext.request.contextPath}/statistiques">
            RentIt.
        </a>

        <div class="nav-links">
            <a href="${pageContext.request.contextPath}/statistiques"
               ${pageContext.request.servletPath eq '/statistiques'
                 ? 'aria-current="page"' : ''}>
                Tableau de bord
            </a>

            <a href="${pageContext.request.contextPath}/annonces"
               ${pageContext.request.servletPath eq '/annonces'
                 ? 'aria-current="page"' : ''}>
                Mes annonces
            </a>

            <a href="${pageContext.request.contextPath}/demandes"
               ${pageContext.request.servletPath eq '/demandes'
                 ? 'aria-current="page"' : ''}>
                Demandes
            </a>

            <a href="${pageContext.request.contextPath}/profil">
                Mon profil
            </a>
        </div>

        <div class="nav-user">
            <div class="owner-user-name">
                <c:out value="${sessionScope.utilisateur.nom}" />
                <span class="owner-role">Proprietaire</span>
            </div>

            <form method="post"
                  action="${pageContext.request.contextPath}/deconnexion">
                <button type="submit" class="btn btn-outline">
                    Se deconnecter
                </button>
            </form>
        </div>

    </div>
</nav>