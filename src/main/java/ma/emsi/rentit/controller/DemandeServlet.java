package ma.emsi.rentit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import ma.emsi.rentit.metier.Proprietaire;
import ma.emsi.rentit.metier.Utilisateur;
import ma.emsi.rentit.service.ReservationService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/demandes")
public class DemandeServlet extends HttpServlet {

    private final ReservationService service =
            new ReservationService();

    // Afficher les demandes reçues
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        Utilisateur utilisateur =
                verifierAcces(request, response);

        if (utilisateur == null) {
            return;
        }

        try {

            request.setAttribute(
                    "reservations",
                    service.consulterDemandesRecues(utilisateur)
            );

            request.getRequestDispatcher(
                    "/WEB-INF/views/demandes-recues.jsp"
            ).forward(request, response);

        } catch (SQLException e) {

            log("Erreur de consultation des demandes", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Impossible de charger les demandes."
            );
        }
    }

    // Traiter une demande de réservation
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        Utilisateur utilisateur =
                verifierAcces(request, response);

        if (utilisateur == null) {
            return;
        }

        try {

            String action = request.getParameter("action");

            Long reservationId = Long.valueOf(
                    request.getParameter("id")
            );

            if ("confirmer".equals(action)) {

                service.confirmer(
                        utilisateur,
                        reservationId
                );

            } else if ("refuser".equals(action)) {

                service.refuser(
                        utilisateur,
                        reservationId
                );

            } else if ("terminer".equals(action)) {

                service.terminer(
                        utilisateur,
                        reservationId
                );

            } else {

                throw new IllegalArgumentException(
                        "Action inconnue."
                );
            }

            response.sendRedirect(
                    request.getContextPath()
                            + "/demandes?success=1"
            );

        } catch (IllegalArgumentException e) {

            request.setAttribute(
                    "erreur",
                    e.getMessage()
            );

            doGet(request, response);

        } catch (SQLException e) {

            log("Erreur de traitement de la demande", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Impossible de traiter la réservation."
            );
        }
    }

    // Vérifier les droits d'accès
    private Utilisateur verifierAcces(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null
                || session.getAttribute("utilisateur") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/connexion"
            );

            return null;
        }

        Utilisateur utilisateur =
                (Utilisateur) session.getAttribute("utilisateur");

        if (!(utilisateur instanceof Proprietaire)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Accès réservé aux propriétaires."
            );

            return null;
        }

        return utilisateur;
    }
}