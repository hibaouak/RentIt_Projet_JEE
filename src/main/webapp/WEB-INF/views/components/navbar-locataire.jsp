<%@ page contentType="text/html;charset=UTF-8" %>

<nav class="navbar">

    <div class="container navbar-content">

        <a class="logo"
           href="${pageContext.request.contextPath}/catalogue">
            RentIt.
        </a>

        <div class="nav-links">

            <a href="${pageContext.request.contextPath}/catalogue">
                Catalogue
            </a>

            <a href="${pageContext.request.contextPath}/reservations">
                Mes réservations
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