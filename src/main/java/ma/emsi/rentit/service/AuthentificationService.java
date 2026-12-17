package ma.emsi.rentit.service;

import ma.emsi.rentit.dao.UtilisateurDAO;
import ma.emsi.rentit.metier.*;

import org.mindrot.jbcrypt.BCrypt;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Locale;

public class AuthentificationService {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    public Utilisateur inscrire(String nom, String email,
                                String motDePasse, Role role)
            throws SQLException {

        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom est obligatoire."
            );
        }

        nom = nom.trim();

        if (nom.length() > 100) {
            throw new IllegalArgumentException(
                    "Le nom ne doit pas dépasser 100 caractères."
            );
        }

        email = normaliserEmail(email);

        // Vérification simple du format.
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException(
                    "L'adresse e-mail est invalide."
            );
        }

        if (motDePasse == null || motDePasse.length() < 8) {
            throw new IllegalArgumentException(
                    "Le mot de passe doit contenir au moins 8 caractères."
            );
        }

        // BCrypt accepte au maximum 72 octets.
        if (motDePasse.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "Le mot de passe est trop long."
            );
        }

        if (role == null) {
            throw new IllegalArgumentException(
                    "Le rôle est obligatoire."
            );
        }

        if (utilisateurDAO.trouverParEmail(email) != null) {
            throw new IllegalArgumentException(
                    "Cette adresse e-mail est déjà utilisée."
            );
        }

        String hash = BCrypt.hashpw(
                motDePasse,
                BCrypt.gensalt(12)
        );

        Utilisateur utilisateur;

        if (role == Role.LOCATAIRE) {
            utilisateur = new Locataire(
                    null, nom, email, hash
            );
        } else {
            utilisateur = new Proprietaire(
                    null, nom, email, hash
            );
        }

        try {
            utilisateurDAO.ajouter(utilisateur);

        } catch (SQLIntegrityConstraintViolationException e) {
            // Gère aussi deux inscriptions simultanées avec le même e-mail.
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException(
                        "Cette adresse e-mail est déjà utilisée."
                );
            }

            throw e;
        }

        return utilisateur;
    }

    public Utilisateur connecter(String email, String motDePasse)
            throws SQLException {

        if (email == null || email.isBlank()
                || motDePasse == null || motDePasse.isEmpty()) {
            throw new IllegalArgumentException(
                    "L'e-mail et le mot de passe sont obligatoires."
            );
        }

        email = normaliserEmail(email);

        if (motDePasse.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "E-mail ou mot de passe incorrect."
            );
        }

        Utilisateur utilisateur =
                utilisateurDAO.trouverParEmail(email);

        if (utilisateur == null) {
            throw new IllegalArgumentException(
                    "E-mail ou mot de passe incorrect."
            );
        }

        boolean motDePasseValide;

        try {
            motDePasseValide = BCrypt.checkpw(
                    motDePasse,
                    utilisateur.getMotDePasseHash()
            );
        } catch (IllegalArgumentException e) {
            // Le contenu enregistré n'est pas un hachage BCrypt valide.
            motDePasseValide = false;
        }

        if (!motDePasseValide) {
            throw new IllegalArgumentException(
                    "E-mail ou mot de passe incorrect."
            );
        }

        return utilisateur;
    }

    private String normaliserEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "L'adresse e-mail est obligatoire."
            );
        }

        String resultat = email.trim().toLowerCase(Locale.ROOT);

        if (resultat.length() > 255) {
            throw new IllegalArgumentException(
                    "L'adresse e-mail est trop longue."
            );
        }

        return resultat;
    }
}