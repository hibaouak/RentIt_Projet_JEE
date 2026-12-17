package ma.emsi.rentit.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import ma.emsi.rentit.metier.*;
import ma.emsi.rentit.service.SuppressionAnnonceService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/supprimer-annonce")
public class SuppressionAnnonceServlet extends HttpServlet {

    private final SuppressionAnnonceService service =
            new SuppressionAnnonceService();

    @Override
    protected void doPost(HttpServletRequest request,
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
            response.sendError(403);
            return;
        }

        try {

            Long id = Long.valueOf(request.getParameter("id"));

            service.supprimer(utilisateur, id);

            response.sendRedirect(
                    request.getContextPath() + "/annonces?success=1"
            );

        } catch (IllegalArgumentException e) {

            response.sendError(400, e.getMessage());

        } catch (SQLException e) {

            log("Erreur de suppression", e);

            response.sendError(
                    500,
                    "Impossible de supprimer cette annonce."
            );
        }
    }
}