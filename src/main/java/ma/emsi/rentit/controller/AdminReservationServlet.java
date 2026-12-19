package ma.emsi.rentit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import ma.emsi.rentit.metier.Administrateur;
import ma.emsi.rentit.metier.Role;
import ma.emsi.rentit.service.AdministrateurService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/reservations")
public class AdminReservationServlet extends HttpServlet {

    private final AdministrateurService service =
            new AdministrateurService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Cache-Control", "no-store");

        HttpSession session = request.getSession(false);

        Object compte = session == null
                ? null
                : session.getAttribute("utilisateur");

        if (compte == null) {

            response.sendRedirect(
                    request.getContextPath() + "/connexion"
            );

            return;
        }

        if (!(compte instanceof Administrateur admin)
                || admin.getRole() != Role.ADMIN
                || admin.getId() == null) {

            response.sendError(
                    403,
                    "Accès réservé aux administrateurs."
            );

            return;
        }

        try {

            String motCle = request.getParameter("motCle");
            String statut = request.getParameter("statut");

            if (statut == null || statut.isBlank()) {

                statut = "TOUS";
            }

            request.setAttribute("motCle", motCle);
            request.setAttribute("statut", statut);

            request.setAttribute(
                    "reservations",
                    service.consulterReservations(
                            admin,
                            motCle,
                            statut
                    )
            );

            request.getRequestDispatcher(
                    "/WEB-INF/views/admin-reservations.jsp"
            ).forward(request, response);

        } catch (IllegalArgumentException e) {

            response.sendError(400, e.getMessage());

        } catch (SQLException e) {

            log("Erreur de consultation des réservations", e);

            response.sendError(
                    500,
                    "Impossible de charger les réservations."
            );
        }
    }
}