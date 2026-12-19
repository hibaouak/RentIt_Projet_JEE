package ma.emsi.rentit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import ma.emsi.rentit.metier.Administrateur;
import ma.emsi.rentit.metier.Litige;
import ma.emsi.rentit.metier.Role;
import ma.emsi.rentit.service.AdministrateurService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

@WebServlet("/admin/litiges")
public class AdminLitigeServlet extends HttpServlet {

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

        if (session.getAttribute("csrfAdminLitige") == null) {

            session.setAttribute(
                    "csrfAdminLitige",
                    UUID.randomUUID().toString()
            );
        }

        try {

            String statut = request.getParameter("statut");

            List<Litige> tousLesLitiges =
                    service.consulterLitiges(admin);

            List<Litige> litiges = tousLesLitiges;

            if ("OUVERT".equals(statut)
                    || "CLOTURE".equals(statut)) {

                String filtre = statut;

                litiges = tousLesLitiges.stream()
                        .filter(l -> l.getStatut().name().equals(filtre))
                        .toList();

            } else {

                statut = "TOUS";
            }

            request.setAttribute("litiges", litiges);
            request.setAttribute("statut", statut);

            request.getRequestDispatcher(
                    "/WEB-INF/views/admin-litiges.jsp"
            ).forward(request, response);

        } catch (SQLException e) {

            log("Erreur de consultation des litiges", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Impossible de charger les litiges."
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
                .getAttribute("csrfAdminLitige");

        if (token == null
                || !token.equals(request.getParameter("csrfAdminLitige"))) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Formulaire invalide ou expiré."
            );

            return;
        }

        try {

            String action = request.getParameter("action");

            if (!"cloturer".equals(action)) {

                throw new IllegalArgumentException(
                        "Action inconnue."
                );
            }

            Long litigeId = Long.valueOf(
                    request.getParameter("litigeId")
            );

            service.cloturerLitige(admin, litigeId);

            response.sendRedirect(
                    request.getContextPath()
                            + "/admin/litiges?success=1"
            );

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (SQLException e) {

            log("Erreur de clôture du litige", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Impossible de clôturer le litige."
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
                    HttpServletResponse.SC_FORBIDDEN,
                    "Accès réservé aux administrateurs."
            );

            return null;
        }

        return admin;
    }
}