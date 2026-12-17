package ma.emsi.rentit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import ma.emsi.rentit.metier.Utilisateur;
import ma.emsi.rentit.metier.Proprietaire;
import ma.emsi.rentit.metier.StatutReservation;
import ma.emsi.rentit.service.ReservationService;
import ma.emsi.rentit.service.AnnonceService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/statistiques")
public class StatistiqueServlet extends HttpServlet {

    private final ReservationService reservationService =
            new ReservationService();

    private final AnnonceService annonceService =
            new AnnonceService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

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

        if (!(utilisateur instanceof Proprietaire)) {

            response.sendError(403,
                    "Accès réservé aux propriétaires.");
            return;
        }

        try {

            long enAttente = reservationService.compterParStatut(
                    utilisateur, StatutReservation.EN_ATTENTE
            );

            long confirmees = reservationService.compterParStatut(
                    utilisateur, StatutReservation.CONFIRMEE
            );

            long terminees = reservationService.compterParStatut(
                    utilisateur, StatutReservation.TERMINEE
            );

            int nbAnnonces = annonceService
                    .consulterMesAnnonces(utilisateur).size();

            request.setAttribute("enAttente", enAttente);
            request.setAttribute("confirmees", confirmees);
            request.setAttribute("terminees", terminees);
            request.setAttribute("nbAnnonces", nbAnnonces);

            request.getRequestDispatcher(
                    "/WEB-INF/views/statistiques.jsp"
            ).forward(request, response);

        } catch (SQLException e) {

            log("Erreur des statistiques", e);

            response.sendError(500,
                    "Impossible de charger les statistiques.");
        }
    }
}