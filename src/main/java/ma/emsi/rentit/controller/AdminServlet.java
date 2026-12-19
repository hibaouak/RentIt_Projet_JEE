package ma.emsi.rentit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import ma.emsi.rentit.metier.Administrateur;
import ma.emsi.rentit.metier.Role;
import ma.emsi.rentit.metier.Utilisateur;
import ma.emsi.rentit.service.AdministrateurService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {

    private final AdministrateurService service =
            new AdministrateurService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        Object compte = session == null
                ? null
                : session.getAttribute("utilisateur");

        // Vérifier la connexion
        if (compte == null) {

            response.sendRedirect(
                    request.getContextPath() + "/connexion"
            );

            return;
        }

        // Vérifier le rôle ADMIN
        if (!(compte instanceof Administrateur admin)
                || admin.getRole() != Role.ADMIN) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Accès réservé aux administrateurs."
            );

            return;
        }

        Utilisateur utilisateur = admin;

        try {

            // Statistiques globales
            request.setAttribute(
                    "stats",
                    service.consulterStatistiques(utilisateur)
            );

            // Réservations récentes
            request.setAttribute(
                    "reservationsRecentes",
                    service.consulterReservationsRecentes(utilisateur)
            );

            // Afficher le tableau de bord
            request.getRequestDispatcher(
                    "/WEB-INF/views/admin-dashboard.jsp"
            ).forward(request, response);

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    e.getMessage()
            );

        } catch (SQLException e) {

            log("Erreur du tableau de bord administrateur", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Impossible de charger le tableau de bord."
            );
        }
    }
}