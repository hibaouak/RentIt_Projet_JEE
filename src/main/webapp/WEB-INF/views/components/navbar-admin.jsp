<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="ctx"
       value="${pageContext.request.contextPath}"/>

<c:set var="routeAdmin"
       value="${requestScope['jakarta.servlet.forward.servlet_path']}"/>

<nav class="navbar admin-navbar">

  <div class="container navbar-content">

    <a class="logo" href="${ctx}/admin">
      RentIt.
    </a>

    <div class="nav-links admin-nav-links">

      <a href="${ctx}/admin"
         class="${routeAdmin eq '/admin' ? 'admin-nav-active' : ''}">

        <i class="fa-solid fa-chart-line"></i>
        Tableau de bord

      </a>

      <a href="${ctx}/admin/utilisateurs"
         class="${routeAdmin eq '/admin/utilisateurs' ? 'admin-nav-active' : ''}">

        <i class="fa-solid fa-users"></i>
        Utilisateurs

      </a>

      <a href="${ctx}/admin/annonces"
         class="${routeAdmin eq '/admin/annonces' ? 'admin-nav-active' : ''}">

        <i class="fa-solid fa-box-open"></i>
        Annonces

      </a>

      <a href="${ctx}/admin/reservations"
         class="${routeAdmin eq '/admin/reservations' ? 'admin-nav-active' : ''}">

        <i class="fa-solid fa-calendar-check"></i>
        Réservations

      </a>

      <a href="${ctx}/admin/litiges"
         class="${routeAdmin eq '/admin/litiges' ? 'admin-nav-active' : ''}">

        <i class="fa-solid fa-scale-balanced"></i>
        Litiges

      </a>

      <a href="${ctx}/admin/avis"
         class="${routeAdmin eq '/admin/avis' ? 'admin-nav-active' : ''}">

        <i class="fa-solid fa-star"></i>
        Avis

      </a>

    </div>

    <div class="nav-user">

            <span class="admin-role">

                <i class="fa-solid fa-shield-halved"></i>
                Administrateur

            </span>

      <form action="${ctx}/deconnexion"
            method="post">

        <button type="submit"
                class="btn btn-outline">

          <i class="fa-solid fa-right-from-bracket"></i>
          Déconnexion

        </button>

      </form>

    </div>

  </div>

</nav>