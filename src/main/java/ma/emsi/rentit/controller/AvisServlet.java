package ma.emsi.rentit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import ma.emsi.rentit.metier.Locataire;
import ma.emsi.rentit.metier.Utilisateur;
import ma.emsi.rentit.service.AvisService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/avis")
public class AvisServlet extends HttpServlet {

    private final AvisService service = new AvisService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        Utilisateur utilisateur = verifierAcces(request, response);

        if (utilisateur == null) {
            return;
        }

        try {

            Long reservationId = Long.valueOf(
                    request.getParameter("reservationId")
            );

            request.setAttribute("reservationId", reservationId);

            request.getRequestDispatcher(
                    "/WEB-INF/views/formulaire-avis.jsp"
            ).forward(request, response);

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant de réservation invalide."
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

            Long reservationId = Long.valueOf(
                    request.getParameter("reservationId")
            );

            int note = Integer.parseInt(
                    request.getParameter("note")
            );

            String commentaire = request.getParameter("commentaire");

            if (note < 1 || note > 5) {
                throw new IllegalArgumentException(
                        "La note doit être comprise entre 1 et 5."
                );
            }

            service.ajouter(
                    utilisateur,
                    reservationId,
                    note,
                    commentaire
            );

            response.sendRedirect(
                    request.getContextPath()
                            + "/reservations?avis=success"
            );

        } catch (IllegalArgumentException e) {

            request.setAttribute("erreur", e.getMessage());

            doGet(request, response);

        } catch (SQLException e) {

            log("Erreur pendant l'ajout de l'avis", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Impossible d'enregistrer l'avis."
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