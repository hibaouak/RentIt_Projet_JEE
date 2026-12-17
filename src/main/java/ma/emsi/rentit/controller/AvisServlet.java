package ma.emsi.rentit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import ma.emsi.rentit.metier.Avis;
import ma.emsi.rentit.metier.Locataire;
import ma.emsi.rentit.service.AvisService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/avis")
public class AvisServlet extends HttpServlet {

    private final AvisService service = new AvisService();

    // Afficher le formulaire d'ajout ou de modification
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        Locataire locataire =
                verifierAcces(request, response);

        if (locataire == null) {
            return;
        }

        try {

            Long id = lireReservationId(request);

            Avis avis = service.consulterPourFormulaire(
                    locataire,
                    id
            );

            request.setAttribute("reservationId", id);

            request.setAttribute("avis", avis);

            request.setAttribute(
                    "mode",
                    avis == null ? "ajouter" : "modifier"
            );

            request.getRequestDispatcher(
                    "/WEB-INF/views/formulaire-avis.jsp"
            ).forward(request, response);

        } catch (IllegalArgumentException e) {

            response.sendError(
                    400,
                    e.getMessage()
            );

        } catch (SQLException e) {

            log("Erreur de consultation de l'avis", e);

            response.sendError(
                    500,
                    "Impossible de charger l'avis."
            );
        }
    }

    // Ajouter, modifier ou supprimer un avis
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        Locataire locataire =
                verifierAcces(request, response);

        if (locataire == null) {
            return;
        }

        try {

            Long id = lireReservationId(request);

            String action = request.getParameter("action");

            // Compatibilité avec le formulaire d'ajout initial
            if (action == null) {
                action = "ajouter";
            }

            switch (action) {

                case "ajouter" -> service.ajouter(
                        locataire,
                        id,
                        lireNote(request),
                        request.getParameter("commentaire")
                );

                case "modifier" -> service.modifier(
                        locataire,
                        id,
                        lireNote(request),
                        request.getParameter("commentaire")
                );

                case "supprimer" -> service.supprimer(
                        locataire,
                        id
                );

                default -> throw new IllegalArgumentException(
                        "Action inconnue."
                );
            }

            response.sendRedirect(
                    request.getContextPath()
                            + "/reservations?avis=success"
            );

        } catch (IllegalArgumentException e) {

            request.setAttribute(
                    "erreur",
                    e.getMessage()
            );

            doGet(request, response);

        } catch (SQLException e) {

            log("Erreur de gestion de l'avis", e);

            response.sendError(
                    500,
                    "Impossible de traiter l'avis."
            );
        }
    }

    // Récupérer et valider l'identifiant de réservation
    private Long lireReservationId(
            HttpServletRequest request) {

        try {

            long id = Long.parseLong(
                    request.getParameter("reservationId")
            );

            if (id > 0) {
                return id;
            }

        } catch (NumberFormatException e) {

            // Identifiant absent ou incorrect
        }

        throw new IllegalArgumentException(
                "Identifiant de réservation invalide."
        );
    }

    // Récupérer et valider la note
    private int lireNote(HttpServletRequest request) {

        String note = request.getParameter("note");

        if (note == null || !note.matches("[1-5]")) {

            throw new IllegalArgumentException(
                    "La note doit être comprise entre 1 et 5."
            );
        }

        return Integer.parseInt(note);
    }

    // Vérifier la connexion et le rôle
    private Locataire verifierAcces(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        Object utilisateur = session == null
                ? null
                : session.getAttribute("utilisateur");

        if (utilisateur == null) {

            response.sendRedirect(
                    request.getContextPath() + "/connexion"
            );

            return null;
        }

        if (!(utilisateur instanceof Locataire locataire)) {

            response.sendError(
                    403,
                    "Accès réservé aux locataires."
            );

            return null;
        }

        return locataire;
    }
}