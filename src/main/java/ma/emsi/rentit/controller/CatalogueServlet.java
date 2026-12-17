package ma.emsi.rentit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import ma.emsi.rentit.metier.Utilisateur;
import ma.emsi.rentit.service.AnnonceService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/catalogue")
public class CatalogueServlet extends HttpServlet {

    private final AnnonceService service = new AnnonceService();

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

            String id = request.getParameter("id");

            if (id != null && !id.isBlank()) {

                request.setAttribute(
                        "annonce",
                        service.consulterAnnonce(Long.valueOf(id))
                );

                request.getRequestDispatcher(
                        "/WEB-INF/views/detail-annonce.jsp"
                ).forward(request, response);

            } else {

                request.setAttribute(
                        "annonces",
                        service.consulterCatalogue()
                );

                request.getRequestDispatcher(
                        "/WEB-INF/views/catalogue.jsp"
                ).forward(request, response);
            }

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (SQLException e) {

            log("Erreur du catalogue", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Impossible de charger le catalogue."
            );
        }
    }
}