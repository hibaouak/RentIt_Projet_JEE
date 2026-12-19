package ma.emsi.rentit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import ma.emsi.rentit.metier.Proprietaire;
import ma.emsi.rentit.metier.Utilisateur;
import ma.emsi.rentit.service.AnnonceService;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Iterator;
import java.util.Locale;
import java.util.UUID;

@WebServlet("/annonces")
@MultipartConfig(
        fileSizeThreshold = 0,
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 6 * 1024 * 1024
)
public class AnnonceServlet extends HttpServlet {

    private final AnnonceService service = new AnnonceService();

    private static final Path DOSSIER_PHOTOS = Path.of(
            System.getProperty("user.home"), "RentIt", "uploads"
    );

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Cache-Control", "no-store");

        Utilisateur utilisateur = verifierAcces(request, response);

        if (utilisateur == null) {
            return;
        }

        if (request.getSession().getAttribute("csrfAnnonce") == null) {
            request.getSession().setAttribute(
                    "csrfAnnonce", UUID.randomUUID().toString()
            );
        }

        String action = request.getParameter("action");

        try {
            if ("ajouter".equals(action)) {
                afficherFormulaire(request, response);

            } else if ("modifier".equals(action)) {
                Long id = Long.valueOf(request.getParameter("id"));

                request.setAttribute(
                        "annonce",
                        service.consulterMonAnnonce(utilisateur, id)
                );

                afficherFormulaire(request, response);

            } else {
                request.setAttribute(
                        "annonces",
                        service.consulterMesAnnonces(utilisateur)
                );

                request.getRequestDispatcher(
                        "/WEB-INF/views/mes-annonces.jsp"
                ).forward(request, response);
            }

        } catch (IllegalArgumentException e) {
            response.sendError(400, e.getMessage());

        } catch (SQLException e) {
            log("Erreur consultation annonces", e);
            response.sendError(500, "Annonces indisponibles.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");

        Utilisateur utilisateur = verifierAcces(request, response);

        if (utilisateur == null) {
            return;
        }

        String nouvellePhoto = null;
        boolean sauvegardee = false;
        String action = null;

        try {
            action = request.getParameter("action");

            String token = (String) request.getSession()
                    .getAttribute("csrfAnnonce");

            if (token == null
                    || !token.equals(request.getParameter("csrfAnnonce"))) {
                response.sendError(403, "Formulaire expire. Rechargez la page.");
                return;
            }

            if ("ajouter".equals(action)) {
                BigDecimal prix = lirePrix(request);

                nouvellePhoto = enregistrerPhoto(request.getPart("photo"));

                service.ajouter(
                        utilisateur,
                        request.getParameter("titre"),
                        request.getParameter("description"),
                        prix,
                        nouvellePhoto
                );

                sauvegardee = true;

            } else if ("modifier".equals(action)) {
                Long id = Long.valueOf(request.getParameter("id"));

                // Verifier les droits avant de stocker une image.
                service.consulterMonAnnonce(utilisateur, id);

                BigDecimal prix = lirePrix(request);
                nouvellePhoto = enregistrerPhoto(request.getPart("photo"));

                service.modifier(
                        utilisateur,
                        id,
                        request.getParameter("titre"),
                        request.getParameter("description"),
                        prix,
                        nouvellePhoto
                );

                sauvegardee = true;

            } else if ("retirer".equals(action)) {
                service.retirer(
                        utilisateur,
                        Long.valueOf(request.getParameter("id"))
                );

            } else {
                throw new IllegalArgumentException("Action inconnue.");
            }

            response.sendRedirect(
                    request.getContextPath() + "/annonces"
            );

        } catch (IllegalStateException e) {
            response.sendError(
                    413, "Envoi trop volumineux. Photo : maximum 5 Mo."
            );

        } catch (IllegalArgumentException e) {
            if ("ajouter".equals(action) || "modifier".equals(action)) {
                request.setAttribute("erreur", e.getMessage());
                afficherFormulaire(request, response);
            } else {
                response.sendError(400, e.getMessage());
            }

        } catch (SQLException e) {
            log("Erreur sauvegarde annonce", e);
            response.sendError(500, "Impossible d'enregistrer l'annonce.");

        } catch (IOException e) {
            log("Erreur stockage photo", e);
            throw e;

        } finally {
            // Ne pas garder la nouvelle image si la sauvegarde a echoue.
            if (!sauvegardee && nouvellePhoto != null) {
                try {
                    Files.deleteIfExists(DOSSIER_PHOTOS.resolve(nouvellePhoto));
                } catch (IOException e) {
                    log("Nettoyage photo impossible", e);
                }
            }
        }
    }

    private String enregistrerPhoto(Part photo) throws IOException {

        if (photo == null || photo.getSize() == 0) {
            return null;
        }

        if (photo.getSize() > 5L * 1024 * 1024) {
            throw new IllegalArgumentException("Photo : maximum 5 Mo.");
        }

        BufferedImage image;

        // Verifier le contenu reel, pas uniquement le nom du fichier.
        try (InputStream entree = photo.getInputStream();
             ImageInputStream flux = ImageIO.createImageInputStream(entree)) {

            if (flux == null) {
                throw new IllegalArgumentException("Image invalide.");
            }

            Iterator<ImageReader> lecteurs = ImageIO.getImageReaders(flux);

            if (!lecteurs.hasNext()) {
                throw new IllegalArgumentException(
                        "Choisissez une image JPG ou PNG."
                );
            }

            ImageReader lecteur = lecteurs.next();

            try {
                lecteur.setInput(flux, true, true);

                String format = lecteur.getFormatName()
                        .toLowerCase(Locale.ROOT);

                if (!format.equals("jpeg") && !format.equals("png")) {
                    throw new IllegalArgumentException(
                            "Formats acceptes : JPG et PNG."
                    );
                }

                int largeur = lecteur.getWidth(0);
                int hauteur = lecteur.getHeight(0);

                if (largeur <= 0 || hauteur <= 0
                        || largeur > 6000 || hauteur > 6000
                        || (long) largeur * hauteur > 12_000_000L) {
                    throw new IllegalArgumentException(
                            "Image trop grande : maximum 12 megapixels "
                                    + "et 6000 pixels par cote."
                    );
                }

                image = lecteur.read(0);

            } finally {
                lecteur.dispose();
            }

        } catch (IOException e) {
            throw new IllegalArgumentException(
                    "Image illisible. Choisissez un autre fichier.", e
            );
        }

        if (image == null) {
            throw new IllegalArgumentException("Image invalide.");
        }

        Files.createDirectories(DOSSIER_PHOTOS);

        // Nom genere par le serveur et conversion en PNG.
        String nom = UUID.randomUUID() + ".png";
        Path destination = DOSSIER_PHOTOS.resolve(nom);

        try {
            if (!ImageIO.write(image, "png", destination.toFile())) {
                throw new IOException("Encodage PNG indisponible.");
            }
        } catch (IOException e) {
            Files.deleteIfExists(destination);
            throw e;
        }

        return nom;
    }

    private void afficherFormulaire(HttpServletRequest request,
                                    HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher(
                "/WEB-INF/views/formulaire-annonce.jsp"
        ).forward(request, response);
    }

    private BigDecimal lirePrix(HttpServletRequest request) {

        String prix = request.getParameter("prixParJour");

        if (prix == null || prix.isBlank()) {
            throw new IllegalArgumentException("Le prix est obligatoire.");
        }

        try {
            return new BigDecimal(prix.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Le prix est invalide.");
        }
    }

    private Utilisateur verifierAcces(HttpServletRequest request,
                                      HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        Object compte = session == null
                ? null : session.getAttribute("utilisateur");

        if (!(compte instanceof Utilisateur utilisateur)) {
            response.sendRedirect(request.getContextPath() + "/connexion");
            return null;
        }

        if (!(utilisateur instanceof Proprietaire)) {
            response.sendError(403, "Acces reserve aux proprietaires.");
            return null;
        }

        return utilisateur;
    }
}