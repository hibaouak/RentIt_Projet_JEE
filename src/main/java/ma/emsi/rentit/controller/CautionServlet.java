package ma.emsi.rentit.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import ma.emsi.rentit.metier.Utilisateur;
import ma.emsi.rentit.service.CautionService;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

@WebServlet("/cautions")
public class CautionServlet extends HttpServlet {

    private final CautionService service =
            new CautionService();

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

            Long reservationId = Long.valueOf(
                    request.getParameter("reservationId")
            );

            if (reservationId <= 0) {
                throw new IllegalArgumentException(
                        "Identifiant invalide."
                );
            }

            String action = request.getParameter("action");

            if ("creer".equals(action)) {

                BigDecimal montant = lireMontant(request);

                service.creer(
                        utilisateur, reservationId, montant
                );

            } else if ("deposer".equals(action)) {

                service.deposer(utilisateur, reservationId);

            } else if ("restituer".equals(action)) {

                service.restituer(utilisateur, reservationId);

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

            log("Erreur de gestion de la caution", e);

            response.sendError(
                    500,
                    "Impossible de traiter la caution."
            );
        }
    }

    private BigDecimal lireMontant(HttpServletRequest request) {

        String montant = request.getParameter("montant");

        if (montant == null || montant.isBlank()) {

            throw new IllegalArgumentException(
                    "Le montant est obligatoire."
            );
        }

        try {

            return new BigDecimal(
                    montant.trim().replace(',', '.')
            );

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Montant invalide."
            );
        }
    }
}