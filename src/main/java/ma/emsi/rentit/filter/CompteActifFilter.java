package ma.emsi.rentit.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;

import ma.emsi.rentit.dao.UtilisateurDAO;
import ma.emsi.rentit.metier.Utilisateur;

import java.io.IOException;
import java.sql.SQLException;

@WebFilter("/*")
public class CompteActifFilter implements Filter {

    private final UtilisateurDAO utilisateurDAO =
            new UtilisateurDAO();

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req =
                (HttpServletRequest) request;

        HttpServletResponse res =
                (HttpServletResponse) response;

        String chemin = req.getRequestURI()
                .substring(req.getContextPath().length());

        // Ne pas interroger la base pour les ressources statiques
        if (chemin.startsWith("/assets/")) {

            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);

        if (session != null
                && session.getAttribute("utilisateur")
                instanceof Utilisateur utilisateur) {

            try {

                Utilisateur compte = utilisateur.getId() == null
                        ? null
                        : utilisateurDAO.trouverParId(
                        utilisateur.getId()
                );

                if (compte == null
                        || !compte.isActif()
                        || compte.getRole() != utilisateur.getRole()) {

                    session.invalidate();

                    res.sendRedirect(
                            req.getContextPath()
                                    + "/connexion?suspendu=1"
                    );

                    return;
                }

            } catch (SQLException e) {

                req.getServletContext().log(
                        "Erreur de vérification du compte",
                        e
                );

                res.sendError(
                        HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                        "Service temporairement indisponible."
                );

                return;
            }
        }

        chain.doFilter(request, response);
    }
}