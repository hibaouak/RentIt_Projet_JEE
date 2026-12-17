package ma.emsi.rentit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import ma.emsi.rentit.metier.Proprietaire;
import ma.emsi.rentit.metier.Utilisateur;
import ma.emsi.rentit.service.AnnonceService;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

@WebServlet("/annonces")
public class AnnonceServlet extends HttpServlet {

    private final AnnonceService service = new AnnonceService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        Utilisateur utilisateur = verifierAcces(request, response);

        if (utilisateur == null) {
            return;
        }

        String action = request.getParameter("action");

        try {

            if ("ajouter".equals(action)) {

                request.getRequestDispatcher(
                        "/WEB-INF/views/formulaire-annonce.jsp"
                ).forward(request, response);

            } else if ("modifier".equals(action)) {

                Long id = Long.valueOf(request.getParameter("id"));

                request.setAttribute(
                        "annonce",
                        service.consulterMonAnnonce(utilisateur, id)
                );

                request.getRequestDispatcher(
                        "/WEB-INF/views/formulaire-annonce.jsp"
                ).forward(request, response);

            } else {

                request.setAttribute(
                        "annonces",
                        service.consulterMesAnnonces(utilisateur)
                );

                request.getRequestDispatcher(
                        "/WEB-INF/views/mes-annonces.jsp"
                ).forward(request, response);
            }

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (SQLException e) {

            log("Erreur de consultation des annonces", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Impossible de charger les annonces."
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

        String action = request.getParameter("action");

        try {

            if ("ajouter".equals(action)) {

                String titre = request.getParameter("titre");
                String description = request.getParameter("description");

                BigDecimal prix = lirePrix(request);

                service.ajouter(
                        utilisateur,
                        titre,
                        description,
                        prix
                );

            } else if ("modifier".equals(action)) {

                Long id = Long.valueOf(request.getParameter("id"));

                String titre = request.getParameter("titre");
                String description = request.getParameter("description");

                BigDecimal prix = lirePrix(request);

                service.modifier(
                        utilisateur,
                        id,
                        titre,
                        description,
                        prix
                );

            } else if ("retirer".equals(action)) {

                Long id = Long.valueOf(request.getParameter("id"));

                service.retirer(utilisateur, id);

            } else {

                throw new IllegalArgumentException(
                        "Action inconnue."
                );
            }

            response.sendRedirect(
                    request.getContextPath() + "/annonces"
            );

        } catch (IllegalArgumentException e) {

            request.setAttribute("erreur", e.getMessage());

            if ("ajouter".equals(action)
                    || "modifier".equals(action)) {

                request.getRequestDispatcher(
                        "/WEB-INF/views/formulaire-annonce.jsp"
                ).forward(request, response);

            } else {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        e.getMessage()
                );
            }

        } catch (SQLException e) {

            log("Erreur de gestion des annonces", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Impossible d'enregistrer les modifications."
            );
        }
    }

    private BigDecimal lirePrix(HttpServletRequest request) {

        String prix = request.getParameter("prixParJour");

        if (prix == null || prix.isBlank()) {
            throw new IllegalArgumentException(
                    "Le prix est obligatoire."
            );
        }

        try {
            return new BigDecimal(prix.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Le prix est invalide."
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

        if (!(utilisateur instanceof Proprietaire)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Accès réservé aux propriétaires."
            );

            return null;
        }

        return utilisateur;
    }
}