<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<nav class="navbar">

  <div class="container navbar-content">

    <a class="logo"
       href="${pageContext.request.contextPath}/admin">

      RentIt.

    </a>

    <div class="nav-links">

      <a href="${pageContext.request.contextPath}/admin">

        Tableau de bord

      </a>

    </div>

    <div class="nav-user">

            <span class="admin-role">

                Administrateur

            </span>

      <form action="${pageContext.request.contextPath}/deconnexion"
            method="post">

        <button type="submit"
                class="btn btn-outline">

          Déconnexion

        </button>

      </form>

    </div>

  </div>

</nav>