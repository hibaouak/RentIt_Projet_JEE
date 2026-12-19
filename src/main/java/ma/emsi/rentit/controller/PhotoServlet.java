package ma.emsi.rentit.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import ma.emsi.rentit.metier.Utilisateur;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@WebServlet("/photos/*")
public class PhotoServlet extends HttpServlet {

    private static final Path DOSSIER_PHOTOS = Path.of(
            System.getProperty("user.home"), "RentIt", "uploads"
    ).toAbsolutePath().normalize();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        Object compte = session == null
                ? null : session.getAttribute("utilisateur");

        if (!(compte instanceof Utilisateur)) {
            response.sendError(401);
            return;
        }

        String chemin = request.getPathInfo();

        // Accepter uniquement les noms PNG generes par notre upload.
        if (chemin == null || !chemin.matches(
                "/[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}"
                        + "-[0-9a-f]{4}-[0-9a-f]{12}\\.png")) {

            response.sendError(404);
            return;
        }

        Path fichier = DOSSIER_PHOTOS
                .resolve(chemin.substring(1))
                .normalize();

        if (!fichier.startsWith(DOSSIER_PHOTOS)
                || !Files.isRegularFile(
                fichier, java.nio.file.LinkOption.NOFOLLOW_LINKS)) {

            response.sendError(404);
            return;
        }

        response.setContentType("image/png");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Cache-Control", "private, no-store");
        response.setContentLengthLong(Files.size(fichier));

        try (InputStream entree = Files.newInputStream(fichier)) {
            entree.transferTo(response.getOutputStream());
        }
    }
}