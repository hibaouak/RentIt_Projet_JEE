package ma.emsi.rentit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import ma.emsi.rentit.service.AnnonceService;
import ma.emsi.rentit.service.AvisService;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Collections;

@WebServlet("/catalogue")
public class CatalogueServlet extends HttpServlet {

    private final AnnonceService service =
            new AnnonceService();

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

        String id = request.getParameter("id");

        try {

            // Consulter le détail d'une annonce
            if (id != null && !id.isBlank()) {

                Long annonceId = Long.valueOf(id);

                // Récupérer l'annonce
                request.setAttribute(
                        "annonce",
                        service.consulterAnnonce(annonceId)
                );

                // Récupérer les avis de l'annonce
                request.setAttribute(
                        "avisAnnonce",
                        avisService.consulterAvisAnnonce(annonceId)
                );

                // Afficher le détail de l'annonce
                request.getRequestDispatcher(
                        "/WEB-INF/views/detail-annonce.jsp"
                ).forward(request, response);

                return;
            }

            // Récupérer les critères de recherche
            String motCle = request.getParameter("motCle");

            String tri = request.getParameter("tri");

            // Conserver les valeurs des filtres
            request.setAttribute("motCle", motCle);

            request.setAttribute(
                    "prixMin",
                    request.getParameter("prixMin")
            );

            request.setAttribute(
                    "prixMax",
                    request.getParameter("prixMax")
            );

            request.setAttribute("tri", tri);

            // Convertir les prix
            BigDecimal prixMin =
                    lirePrix(request, "prixMin");

            BigDecimal prixMax =
                    lirePrix(request, "prixMax");

            // Rechercher les annonces
            request.setAttribute(
                    "annonces",
                    service.rechercherAnnonces(
                            motCle,
                            prixMin,
                            prixMax,
                            tri
                    )
            );

            // Afficher le catalogue
            request.getRequestDispatcher(
                    "/WEB-INF/views/catalogue.jsp"
            ).forward(request, response);

        } catch (IllegalArgumentException e) {

            // Erreur de consultation d'une annonce
            if (id != null && !id.isBlank()) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        e.getMessage()
                );

                return;
            }

            // Erreur concernant les filtres
            request.setAttribute(
                    "erreur",
                    e.getMessage()
            );

            request.setAttribute(
                    "annonces",
                    Collections.emptyList()
            );

            request.getRequestDispatcher(
                    "/WEB-INF/views/catalogue.jsp"
            ).forward(request, response);

        } catch (SQLException e) {

            log("Erreur de consultation du catalogue", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Impossible de charger le catalogue."
            );
        }
    }

    // Convertir et valider un prix
    private BigDecimal lirePrix(
            HttpServletRequest request,
            String parametre) {

        String valeur = request.getParameter(parametre);

        if (valeur == null || valeur.isBlank()) {

            return null;
        }

        try {

            return new BigDecimal(
                    valeur.trim().replace(',', '.')
            );

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Le prix saisi est invalide."
            );
        }
    }
}