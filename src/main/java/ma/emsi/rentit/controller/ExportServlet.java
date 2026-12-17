package ma.emsi.rentit.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import ma.emsi.rentit.metier.Utilisateur;
import ma.emsi.rentit.metier.Proprietaire;
import ma.emsi.rentit.metier.StatutReservation;
import ma.emsi.rentit.service.ReservationService;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;

@WebServlet("/export")
public class ExportServlet extends HttpServlet {

    private final ReservationService service =
            new ReservationService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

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

            long enAttente = service.compterParStatut(
                    utilisateur, StatutReservation.EN_ATTENTE
            );

            long confirmees = service.compterParStatut(
                    utilisateur, StatutReservation.CONFIRMEE
            );

            long terminees = service.compterParStatut(
                    utilisateur, StatutReservation.TERMINEE
            );

            response.setContentType("text/csv");
            response.setCharacterEncoding("UTF-8");

            response.setHeader(
                    "Content-Disposition",
                    "attachment; filename=\"statistiques_rentit.csv\""
            );

            PrintWriter writer = response.getWriter();

            writer.write('\uFEFF');

            writer.println("Statut;Nombre");
            writer.println("En attente;" + enAttente);
            writer.println("Confirmées;" + confirmees);
            writer.println("Terminées;" + terminees);

            writer.println("Total;" +
                    (enAttente + confirmees + terminees));

            writer.flush();

        } catch (SQLException e) {

            log("Erreur pendant l'export CSV", e);

            response.sendError(500,
                    "Impossible d'exporter les statistiques.");
        }
    }
}