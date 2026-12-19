package ma.emsi.rentit.service;

import ma.emsi.rentit.dao.UtilisateurDAO;
import ma.emsi.rentit.metier.*;

import org.mindrot.jbcrypt.BCrypt;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Locale;

public class AuthentificationService {

    private final UtilisateurDAO utilisateurDAO =
            new UtilisateurDAO();

    public Utilisateur inscrire(String nom,
                                String email,
                                String motDePasse,
                                Role role)
            throws SQLException {

        // Vérification du rôle autorisé
        if (role != Role.LOCATAIRE
                && role != Role.PROPRIETAIRE) {

            throw new IllegalArgumentException(
                    "Ce rôle n'est pas autorisé à l'inscription."
            );
        }

        // Vérification du nom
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

        // Vérification de l'adresse email
        email = normaliserEmail(email);

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new IllegalArgumentException(
                    "L'adresse e-mail est invalide."
            );
        }

        // Vérification du mot de passe
        if (motDePasse == null
                || motDePasse.length() < 8) {

            throw new IllegalArgumentException(
                    "Le mot de passe doit contenir au moins 8 caractères."
            );
        }

        if (motDePasse.getBytes(
                StandardCharsets.UTF_8).length > 72) {

            throw new IllegalArgumentException(
                    "Le mot de passe est trop long."
            );
        }

        // Vérifier si l'email existe déjà
        if (utilisateurDAO.trouverParEmail(email) != null) {

            throw new IllegalArgumentException(
                    "Cette adresse e-mail est déjà utilisée."
            );
        }

        // Hachage du mot de passe
        String hash = BCrypt.hashpw(
                motDePasse,
                BCrypt.gensalt(12)
        );

        Utilisateur utilisateur;

        // Création du compte selon le rôle
        if (role == Role.LOCATAIRE) {

            utilisateur = new Locataire(
                    null,
                    nom,
                    email,
                    hash
            );

        } else if (role == Role.PROPRIETAIRE) {

            utilisateur = new Proprietaire(
                    null,
                    nom,
                    email,
                    hash
            );

        } else {

            throw new IllegalArgumentException(
                    "Rôle invalide."
            );
        }

        try {

            utilisateurDAO.ajouter(utilisateur);

        } catch (SQLIntegrityConstraintViolationException e) {

            if (e.getErrorCode() == 1062) {

                throw new IllegalArgumentException(
                        "Cette adresse e-mail est déjà utilisée."
                );
            }

            throw e;
        }
        if (!utilisateur.isActif()) {

            throw new IllegalArgumentException(
                    "Votre compte est suspendu. "
                            + "Contactez l'administrateur."
            );
        }

        return utilisateur;
    }

    // CONNEXION

    public Utilisateur connecter(String email,
                                 String motDePasse)
            throws SQLException {

        if (email == null
                || email.isBlank()
                || motDePasse == null
                || motDePasse.isEmpty()) {

            throw new IllegalArgumentException(
                    "L'e-mail et le mot de passe sont obligatoires."
            );
        }

        email = normaliserEmail(email);

        if (motDePasse.getBytes(
                StandardCharsets.UTF_8).length > 72) {

            throw new IllegalArgumentException(
                    "E-mail ou mot de passe incorrect."
            );
        }

        // Rechercher l'utilisateur avec JPA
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

            motDePasseValide = false;

        }

        if (!motDePasseValide) {

            throw new IllegalArgumentException(
                    "E-mail ou mot de passe incorrect."
            );
        }

        // Compatible avec les trois types d'utilisateurs
        return utilisateur;
    }

    // NORMALISATION DE L'EMAIL

    private String normaliserEmail(String email) {

        if (email == null || email.isBlank()) {

            throw new IllegalArgumentException(
                    "L'adresse e-mail est obligatoire."
            );
        }

        String resultat =
                email.trim().toLowerCase(Locale.ROOT);

        if (resultat.length() > 255) {

            throw new IllegalArgumentException(
                    "L'adresse e-mail est trop longue."
            );
        }

        return resultat;
    }
}