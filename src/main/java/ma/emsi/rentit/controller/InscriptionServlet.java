package ma.emsi.rentit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.emsi.rentit.metier.Role;
import ma.emsi.rentit.service.AuthentificationService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/inscription")
public class InscriptionServlet extends HttpServlet {

    private final AuthentificationService service =
            new AuthentificationService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher(
                "/WEB-INF/views/inscription.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String nom = request.getParameter("nom");
        String email = request.getParameter("email");
        String motDePasse = request.getParameter("motDePasse");
        String role = request.getParameter("role");

        try {

            if (role == null) {
                throw new IllegalArgumentException(
                        "Veuillez choisir un rôle."
                );
            }

            service.inscrire(
                    nom,
                    email,
                    motDePasse,
                    Role.valueOf(role)
            );

            response.sendRedirect(
                    request.getContextPath()
                            + "/connexion?inscription=success"
            );

        } catch (IllegalArgumentException e) {

            request.setAttribute("erreur", e.getMessage());
            doGet(request, response);

        } catch (SQLException e) {

            log("Erreur pendant l'inscription", e);

            request.setAttribute(
                    "erreur",
                    "Impossible de créer le compte."
            );

            doGet(request, response);
        }
    }
}