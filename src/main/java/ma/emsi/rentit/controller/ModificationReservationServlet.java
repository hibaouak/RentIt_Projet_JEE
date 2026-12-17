package ma.emsi.rentit.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import ma.emsi.rentit.metier.*;
import ma.emsi.rentit.service.ModificationReservationService;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@WebServlet("/modifier-reservation")
public class ModificationReservationServlet extends HttpServlet {

    private final ModificationReservationService service =
            new ModificationReservationService();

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

        if (!(utilisateur instanceof Locataire)) {
            response.sendError(403);
            return;
        }

        try {

            Long id = Long.valueOf(request.getParameter("id"));

            String action = request.getParameter("action");

            if ("modifier".equals(action)) {

                LocalDate debut = lireDate(request, "dateDebut");
                LocalDate fin = lireDate(request, "dateFin");

                service.modifier(utilisateur, id, debut, fin);

            } else if ("supprimer".equals(action)) {

                service.supprimer(utilisateur, id);

            } else {

                throw new IllegalArgumentException(
                        "Action inconnue."
                );
            }

            response.sendRedirect(
                    request.getContextPath()
                            + "/reservations?success=1"
            );

        } catch (IllegalArgumentException e) {

            response.sendError(400, e.getMessage());

        } catch (SQLException e) {

            log("Erreur de gestion des réservations", e);

            response.sendError(
                    500,
                    "Impossible de traiter la réservation."
            );
        }
    }

    private LocalDate lireDate(HttpServletRequest request,
                               String parametre) {

        String valeur = request.getParameter(parametre);

        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(
                    "Les dates sont obligatoires."
            );
        }

        try {
            return LocalDate.parse(valeur);

        } catch (DateTimeParseException e) {

            throw new IllegalArgumentException(
                    "Format de date invalide."
            );
        }
    }
}