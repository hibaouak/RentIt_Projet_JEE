package ma.emsi.rentit.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import ma.emsi.rentit.metier.Utilisateur;
import ma.emsi.rentit.service.LitigeService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/litiges")
public class LitigeServlet extends HttpServlet {

    private final LitigeService service =
            new LitigeService();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        Object compte = session == null
                ? null
                : session.getAttribute("utilisateur");

        if (!(compte instanceof Utilisateur utilisateur)) {

            response.sendRedirect(
                    request.getContextPath() + "/connexion"
            );

            return;
        }

        try {

            String action = request.getParameter("action");

            // La clôture est exclusivement réservée
            // à l'espace administrateur.
            if ("cloturer".equals(action)) {

                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "Seul l'administrateur peut clôturer un litige."
                );

                return;
            }

            // Vérifier l'action demandée
            if (!"signaler".equals(action)) {

                throw new IllegalArgumentException(
                        "Action inconnue."
                );
            }

            // Récupérer l'identifiant de la réservation
            Long reservationId = lireId(
                    request, "reservationId"
            );

            // Signaler un litige
            String description =
                    request.getParameter("description");

            service.signaler(
                    utilisateur,
                    reservationId,
                    description
            );

            // Retourner vers le détail de la réservation
            response.sendRedirect(
                    request.getContextPath()
                            + "/detail-reservation?id="
                            + reservationId
                            + "&success=1"
            );

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (SQLException e) {

            log("Erreur de gestion des litiges", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Impossible de traiter le litige."
            );
        }
    }

    private Long lireId(HttpServletRequest request,
                        String parametre) {

        try {

            long id = Long.parseLong(
                    request.getParameter(parametre)
            );

            if (id > 0) {
                return id;
            }

        } catch (NumberFormatException e) {

            // Identifiant absent ou incorrect
        }

        throw new IllegalArgumentException(
                "Identifiant invalide : " + parametre
        );
    }
}