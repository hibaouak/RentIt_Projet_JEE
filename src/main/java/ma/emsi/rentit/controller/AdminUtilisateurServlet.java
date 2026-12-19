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

@WebServlet("/admin/utilisateurs")
public class AdminUtilisateurServlet extends HttpServlet {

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

        if (session.getAttribute("csrfAdminUtilisateur") == null) {

            session.setAttribute(
                    "csrfAdminUtilisateur",
                    UUID.randomUUID().toString()
            );
        }

        try {

            String motCle = request.getParameter("motCle");
            String role = request.getParameter("role");
            String statut = request.getParameter("statut");

            if (role == null || role.isBlank()) {
                role = "TOUS";
            }

            if (!"ACTIF".equals(statut)
                    && !"SUSPENDU".equals(statut)) {

                statut = "TOUS";
            }

            request.setAttribute("motCle", motCle);
            request.setAttribute("role", role);
            request.setAttribute("statut", statut);

            request.setAttribute(
                    "utilisateurs",
                    service.consulterUtilisateurs(
                            admin,
                            motCle,
                            role,
                            statut
                    )
            );

            request.getRequestDispatcher(
                    "/WEB-INF/views/admin-utilisateurs.jsp"
            ).forward(request, response);

        } catch (IllegalArgumentException e) {

            response.sendError(400, e.getMessage());

        } catch (SQLException e) {

            log("Erreur consultation utilisateurs", e);

            response.sendError(
                    500,
                    "Impossible de charger les utilisateurs."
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
                .getAttribute("csrfAdminUtilisateur");

        if (token == null
                || !token.equals(
                request.getParameter("csrfAdminUtilisateur"))) {

            response.sendError(
                    403,
                    "Formulaire invalide ou expiré."
            );

            return;
        }

        try {

            Long utilisateurId = Long.valueOf(
                    request.getParameter("utilisateurId")
            );

            String action = request.getParameter("action");

            if ("suspendre".equals(action)) {

                service.modifierEtatUtilisateur(
                        admin,
                        utilisateurId,
                        false
                );

            } else if ("reactiver".equals(action)) {

                service.modifierEtatUtilisateur(
                        admin,
                        utilisateurId,
                        true
                );

            } else {

                throw new IllegalArgumentException(
                        "Action inconnue."
                );
            }

            response.sendRedirect(
                    request.getContextPath()
                            + "/admin/utilisateurs?success=1"
            );

        } catch (IllegalArgumentException e) {

            response.sendError(400, e.getMessage());

        } catch (SQLException e) {

            log("Erreur modification utilisateur", e);

            response.sendError(
                    500,
                    "Impossible de modifier le compte."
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