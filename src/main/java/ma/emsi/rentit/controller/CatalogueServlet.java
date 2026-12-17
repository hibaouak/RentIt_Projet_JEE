package ma.emsi.rentit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import ma.emsi.rentit.service.AnnonceService;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Collections;

@WebServlet("/catalogue")
public class CatalogueServlet extends HttpServlet {

    private final AnnonceService service =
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

        String id = request.getParameter("id");

        try {

            // Consulter le détail d'une annonce
            if (id != null && !id.isBlank()) {

                request.setAttribute(
                        "annonce",
                        service.consulterAnnonce(
                                Long.valueOf(id)
                        )
                );

                request.getRequestDispatcher(
                        "/WEB-INF/views/detail-annonce.jsp"
                ).forward(request, response);

                return;
            }

            // Récupérer les critères de recherche
            String motCle = request.getParameter("motCle");

            String tri = request.getParameter("tri");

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

            request.getRequestDispatcher(
                    "/WEB-INF/views/catalogue.jsp"
            ).forward(request, response);

        } catch (IllegalArgumentException e) {

            if (id != null && !id.isBlank()) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        e.getMessage()
                );

                return;
            }

            request.setAttribute("erreur", e.getMessage());

            request.setAttribute(
                    "annonces",
                    Collections.emptyList()
            );

            request.getRequestDispatcher(
                    "/WEB-INF/views/catalogue.jsp"
            ).forward(request, response);

        } catch (SQLException e) {

            log("Erreur de recherche des annonces", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Impossible de charger le catalogue."
            );
        }
    }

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