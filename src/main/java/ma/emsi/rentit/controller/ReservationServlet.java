package ma.emsi.rentit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import ma.emsi.rentit.metier.Locataire;
import ma.emsi.rentit.metier.Utilisateur;
import ma.emsi.rentit.service.ReservationService;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@WebServlet("/reservations")
public class ReservationServlet extends HttpServlet {

    private final ReservationService service =
            new ReservationService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        Utilisateur utilisateur = verifierAcces(request, response);

        if (utilisateur == null) {
            return;
        }

        try {

            request.setAttribute(
                    "reservations",
                    service.consulterMesReservations(utilisateur)
            );

            request.getRequestDispatcher(
                    "/WEB-INF/views/mes-reservations.jsp"
            ).forward(request, response);

        } catch (SQLException e) {

            log("Erreur de consultation des réservations", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Impossible de charger les réservations."
            );
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        Utilisateur utilisateur = verifierAcces(request, response);

        if (utilisateur == null) {
            return;
        }

        try {

            String action = request.getParameter("action");

            if (!"demander".equals(action)) {
                throw new IllegalArgumentException(
                        "Action inconnue."
                );
            }

            Long annonceId = Long.valueOf(
                    request.getParameter("annonceId")
            );

            LocalDate debut = lireDate(request, "dateDebut");
            LocalDate fin = lireDate(request, "dateFin");

            service.demander(
                    utilisateur,
                    annonceId,
                    debut,
                    fin
            );

            response.sendRedirect(
                    request.getContextPath()
                            + "/reservations?success=1"
            );

        } catch (IllegalArgumentException e) {

            request.setAttribute("erreur", e.getMessage());
            doGet(request, response);

        } catch (SQLException e) {

            log("Erreur de création de réservation", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Impossible d'enregistrer la réservation."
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
                    "Le format de la date est invalide."
            );
        }
    }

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

        if (!(utilisateur instanceof Locataire)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Accès réservé aux locataires."
            );

            return null;
        }

        return utilisateur;
    }
}