package ma.emsi.rentit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import ma.emsi.rentit.metier.Administrateur;
import ma.emsi.rentit.metier.Role;
import ma.emsi.rentit.service.AdministrateurService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

@WebServlet("/admin/avis")
public class AdminAvisServlet extends HttpServlet {

    private final AdministrateurService service =
            new AdministrateurService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Cache-Control", "no-store");

        Administrateur admin = verifierAcces(request, response);

        if (admin == null) {
            return;
        }

        HttpSession session = request.getSession(false);

        if (session.getAttribute("csrfAdminAvis") == null) {

            session.setAttribute(
                    "csrfAdminAvis",
                    UUID.randomUUID().toString()
            );
        }

        try {

            String statut = request.getParameter("statut");

            if (!"VISIBLE".equals(statut)
                    && !"MASQUE".equals(statut)) {

                statut = "TOUS";
            }

            request.setAttribute("statut", statut);

            request.setAttribute(
                    "avis",
                    service.consulterAvis(admin, statut)
            );

            request.getRequestDispatcher(
                    "/WEB-INF/views/admin-avis.jsp"
            ).forward(request, response);

        } catch (IllegalArgumentException e) {

            response.sendError(400, e.getMessage());

        } catch (SQLException e) {

            log("Erreur de consultation des avis", e);

            response.sendError(
                    500,
                    "Impossible de charger les avis."
            );
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        request.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");

        Administrateur admin = verifierAcces(request, response);

        if (admin == null) {
            return;
        }

        String token = (String) request.getSession(false)
                .getAttribute("csrfAdminAvis");

        if (token == null
                || !token.equals(
                request.getParameter("csrfAdminAvis"))) {

            response.sendError(
                    403,
                    "Formulaire invalide ou expiré."
            );

            return;
        }

        try {

            Long avisId = Long.valueOf(
                    request.getParameter("avisId")
            );

            String action = request.getParameter("action");

            if ("masquer".equals(action)) {

                service.modifierVisibiliteAvis(
                        admin,
                        avisId,
                        false
                );

            } else if ("publier".equals(action)) {

                service.modifierVisibiliteAvis(
                        admin,
                        avisId,
                        true
                );

            } else {

                throw new IllegalArgumentException(
                        "Action inconnue."
                );
            }

            response.sendRedirect(
                    request.getContextPath()
                            + "/admin/avis?success=1"
            );

        } catch (IllegalArgumentException e) {

            response.sendError(400, e.getMessage());

        } catch (SQLException e) {

            log("Erreur de modération de l'avis", e);

            response.sendError(
                    500,
                    "Impossible de modifier l'avis."
            );
        }
    }

    private Administrateur verifierAcces(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        Object compte = session == null
                ? null
                : session.getAttribute("utilisateur");

        if (compte == null) {

            response.sendRedirect(
                    request.getContextPath() + "/connexion"
            );

            return null;
        }

        if (!(compte instanceof Administrateur admin)
                || admin.getRole() != Role.ADMIN
                || admin.getId() == null) {

            response.sendError(
                    403,
                    "Accès réservé aux administrateurs."
            );

            return null;
        }

        return admin;
    }
}