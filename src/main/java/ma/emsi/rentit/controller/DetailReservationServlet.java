package ma.emsi.rentit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import ma.emsi.rentit.metier.Utilisateur;
import ma.emsi.rentit.service.ReservationService;
import ma.emsi.rentit.service.CautionService;
import ma.emsi.rentit.service.LitigeService;
import ma.emsi.rentit.service.AvisService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/detail-reservation")
public class DetailReservationServlet extends HttpServlet {

    private final ReservationService reservationService =
            new ReservationService();

    private final CautionService cautionService =
            new CautionService();

    private final LitigeService litigeService =
            new LitigeService();

    private final AvisService avisService =
            new AvisService();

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

        try {

            String parametreId = request.getParameter("id");

            if (parametreId == null || parametreId.isBlank()) {

                throw new IllegalArgumentException(
                        "Identifiant de réservation obligatoire."
                );
            }

            Long id = Long.valueOf(parametreId);

            request.setAttribute(
                    "reservation",
                    reservationService.consulterDetail(utilisateur, id)
            );

            request.setAttribute(
                    "caution",
                    cautionService.consulter(utilisateur, id)
            );

            request.setAttribute(
                    "litiges",
                    litigeService.consulter(utilisateur, id)
            );

            request.setAttribute(
                    "avis",
                    avisService.consulter(utilisateur, id)
            );

            request.getRequestDispatcher(
                    "/WEB-INF/views/detail-reservation.jsp"
            ).forward(request, response);

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (SQLException e) {

            log("Erreur de consultation de la réservation", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Impossible de charger la réservation."
            );
        }
    }
}