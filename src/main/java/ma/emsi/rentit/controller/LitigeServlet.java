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

        if (session == null
                || session.getAttribute("utilisateur") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/connexion"
            );

            return;
        }

        Utilisateur utilisateur =
                (Utilisateur) session.getAttribute("utilisateur");

        try {

            Long reservationId = lireId(
                    request, "reservationId"
            );

            String action = request.getParameter("action");

            if ("signaler".equals(action)) {

                String description =
                        request.getParameter("description");

                service.signaler(
                        utilisateur,
                        reservationId,
                        description
                );

            } else if ("cloturer".equals(action)) {

                Long litigeId = lireId(
                        request, "litigeId"
                );

                service.cloturer(
                        utilisateur,
                        reservationId,
                        litigeId
                );

            } else {

                throw new IllegalArgumentException(
                        "Action inconnue."
                );
            }

            response.sendRedirect(
                    request.getContextPath()
                            + "/detail-reservation?id="
                            + reservationId
                            + "&success=1"
            );

        } catch (IllegalArgumentException e) {

            response.sendError(400, e.getMessage());

        } catch (SQLException e) {

            log("Erreur de gestion des litiges", e);

            response.sendError(
                    500,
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