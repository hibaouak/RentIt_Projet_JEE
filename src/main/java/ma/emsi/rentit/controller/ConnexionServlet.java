package ma.emsi.rentit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import ma.emsi.rentit.metier.Role;
import ma.emsi.rentit.metier.Utilisateur;
import ma.emsi.rentit.service.AuthentificationService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/connexion")
public class ConnexionServlet extends HttpServlet {

    private final AuthentificationService service =
            new AuthentificationService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher(
                "/WEB-INF/views/connexion.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String email = request.getParameter("email");

        String motDePasse =
                request.getParameter("motDePasse");

        try {

            Utilisateur utilisateur =
                    service.connecter(email, motDePasse);

            HttpSession ancienneSession =
                    request.getSession(false);

            if (ancienneSession != null) {

                ancienneSession.invalidate();

            }

            HttpSession session = request.getSession(true);

            // Ne pas conserver le hash en session
            utilisateur.setMotDePasseHash(null);

            session.setAttribute(
                    "utilisateur",
                    utilisateur
            );

            session.setAttribute(
                    "role",
                    utilisateur.getRole().name()
            );

            session.setMaxInactiveInterval(30 * 60);

            // Redirection selon le rôle
            if (utilisateur.getRole() == Role.ADMIN) {

                response.sendRedirect(
                        request.getContextPath() + "/admin"
                );

            } else if (utilisateur.getRole() == Role.PROPRIETAIRE) {

                response.sendRedirect(
                        request.getContextPath() + "/statistiques"
                );

            } else {

                response.sendRedirect(
                        request.getContextPath() + "/catalogue"
                );
            }

        } catch (IllegalArgumentException e) {

            request.setAttribute("erreur", e.getMessage());

            doGet(request, response);

        } catch (SQLException e) {

            log("Erreur pendant la connexion", e);

            request.setAttribute(
                    "erreur",
                    "Une erreur est survenue."
            );

            doGet(request, response);
        }
    }
}