package ma.emsi.rentit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import ma.emsi.rentit.metier.Utilisateur;
import ma.emsi.rentit.service.UtilisateurService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/profil")
public class ProfilServlet extends HttpServlet {

    private final UtilisateurService service =
            new UtilisateurService();

    // Afficher le profil
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("utilisateur") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/connexion"
            );

            return;
        }

        Utilisateur utilisateur =
                (Utilisateur) session.getAttribute("utilisateur");

        try {

            request.setAttribute(
                    "profil",
                    service.consulterProfil(utilisateur)
            );

            request.getRequestDispatcher(
                    "/WEB-INF/views/profil.jsp"
            ).forward(request, response);

        } catch (IllegalArgumentException e) {

            response.sendError(404, e.getMessage());

        } catch (SQLException e) {

            log("Erreur de consultation du profil", e);

            response.sendError(
                    500,
                    "Impossible de charger le profil."
            );
        }
    }

    // Modifier ou supprimer le profil
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("utilisateur") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/connexion"
            );

            return;
        }

        Utilisateur utilisateur =
                (Utilisateur) session.getAttribute("utilisateur");

        String action = request.getParameter("action");

        try {

            if ("modifier".equals(action)) {

                String nom = request.getParameter("nom");
                String email = request.getParameter("email");

                service.modifierProfil(
                        utilisateur,
                        nom,
                        email
                );

                session.setAttribute(
                        "utilisateur", utilisateur
                );

                response.sendRedirect(
                        request.getContextPath()
                                + "/profil?success=1"
                );

            } else if ("supprimer".equals(action)) {

                String motDePasse =
                        request.getParameter("motDePasse");

                service.supprimerCompte(
                        utilisateur,
                        motDePasse
                );

                session.invalidate();

                response.sendRedirect(
                        request.getContextPath()
                                + "/connexion?supprime=1"
                );

            } else {

                throw new IllegalArgumentException(
                        "Action inconnue."
                );
            }

        } catch (IllegalArgumentException e) {

            request.setAttribute(
                    "erreur", e.getMessage()
            );

            doGet(request, response);

        } catch (SQLException e) {

            log("Erreur de gestion du profil", e);

            response.sendError(
                    500,
                    "Impossible d'effectuer cette opération."
            );
        }
    }
}