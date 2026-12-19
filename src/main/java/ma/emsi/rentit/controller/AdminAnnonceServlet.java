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

@WebServlet("/admin/annonces")
public class AdminAnnonceServlet extends HttpServlet {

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

        if (session.getAttribute("csrfAdminAnnonce") == null) {

            session.setAttribute(
                    "csrfAdminAnnonce",
                    UUID.randomUUID().toString()
            );
        }

        try {

            String motCle = request.getParameter("motCle");
            String statut = request.getParameter("statut");

            if (!"ACTIVE".equals(statut)
                    && !"INACTIVE".equals(statut)) {

                statut = "TOUS";
            }

            request.setAttribute("motCle", motCle);
            request.setAttribute("statut", statut);

            request.setAttribute(
                    "annonces",
                    service.consulterAnnonces(
                            admin,
                            motCle,
                            statut
                    )
            );

            request.getRequestDispatcher(
                    "/WEB-INF/views/admin-annonces.jsp"
            ).forward(request, response);

        } catch (IllegalArgumentException e) {

            response.sendError(400, e.getMessage());

        } catch (SQLException e) {

            log("Erreur de consultation des annonces", e);

            response.sendError(
                    500,
                    "Impossible de charger les annonces."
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
                .getAttribute("csrfAdminAnnonce");

        if (token == null
                || !token.equals(
                request.getParameter("csrfAdminAnnonce"))) {

            response.sendError(
                    403,
                    "Formulaire invalide ou expiré."
            );

            return;
        }

        try {

            Long annonceId = Long.valueOf(
                    request.getParameter("annonceId")
            );

            String action = request.getParameter("action");

            if ("desactiver".equals(action)) {

                service.modifierEtatAnnonce(
                        admin,
                        annonceId,
                        false
                );

            } else if ("reactiver".equals(action)) {

                service.modifierEtatAnnonce(
                        admin,
                        annonceId,
                        true
                );

            } else {

                throw new IllegalArgumentException(
                        "Action inconnue."
                );
            }

            response.sendRedirect(
                    request.getContextPath()
                            + "/admin/annonces?success=1"
            );

        } catch (IllegalArgumentException e) {

            response.sendError(400, e.getMessage());

        } catch (SQLException e) {

            log("Erreur de modification de l'annonce", e);

            response.sendError(
                    500,
                    "Impossible de modifier l'annonce."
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