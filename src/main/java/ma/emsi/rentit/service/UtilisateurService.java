package ma.emsi.rentit.service;

import ma.emsi.rentit.dao.UtilisateurDAO;
import ma.emsi.rentit.metier.Utilisateur;

import org.mindrot.jbcrypt.BCrypt;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Locale;

public class UtilisateurService {

    private final UtilisateurDAO utilisateurDAO =
            new UtilisateurDAO();

    // Consulter le profil
    public Utilisateur consulterProfil(Utilisateur utilisateur)
            throws SQLException {

        verifierUtilisateur(utilisateur);

        Utilisateur profil = utilisateurDAO.trouverParId(
                utilisateur.getId()
        );

        if (profil == null) {

            throw new IllegalArgumentException(
                    "Utilisateur introuvable."
            );
        }

        profil.setMotDePasseHash(null);

        return profil;
    }

    // Modifier le profil
    public void modifierProfil(Utilisateur utilisateur,
                               String nom,
                               String email)
            throws SQLException {

        verifierUtilisateur(utilisateur);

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

        if (email == null || email.isBlank()) {

            throw new IllegalArgumentException(
                    "L'adresse e-mail est obligatoire."
            );
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        if (email.length() > 255 ||
                !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new IllegalArgumentException(
                    "L'adresse e-mail est invalide."
            );
        }

        Utilisateur existant =
                utilisateurDAO.trouverParEmail(email);

        if (existant != null &&
                !existant.getId().equals(utilisateur.getId())) {

            throw new IllegalArgumentException(
                    "Cette adresse e-mail est déjà utilisée."
            );
        }

        try {

            boolean modifie = utilisateurDAO.modifierProfil(
                    utilisateur.getId(),
                    nom,
                    email
            );

            if (!modifie) {

                throw new IllegalArgumentException(
                        "Impossible de modifier le profil."
                );
            }

            utilisateur.modifierProfil(nom, email);

        } catch (SQLIntegrityConstraintViolationException e) {

            if (e.getErrorCode() == 1062) {

                throw new IllegalArgumentException(
                        "Cette adresse e-mail est déjà utilisée."
                );
            }

            throw e;
        }
    }

    // Supprimer le compte
    public void supprimerCompte(Utilisateur utilisateur,
                                String motDePasse)
            throws SQLException {

        verifierUtilisateur(utilisateur);

        Utilisateur compte = utilisateurDAO.trouverParId(
                utilisateur.getId()
        );

        if (compte == null) {

            throw new IllegalArgumentException(
                    "Utilisateur introuvable."
            );
        }

        if (motDePasse == null || motDePasse.isBlank()
                || motDePasse.getBytes(StandardCharsets.UTF_8)
                .length > 72) {

            throw new IllegalArgumentException(
                    "Mot de passe invalide."
            );
        }

        if (!BCrypt.checkpw(
                motDePasse, compte.getMotDePasseHash())) {

            throw new IllegalArgumentException(
                    "Mot de passe incorrect."
            );
        }

        try {

            boolean supprime = utilisateurDAO.supprimer(
                    utilisateur.getId()
            );

            if (!supprime) {

                throw new IllegalArgumentException(
                        "Impossible de supprimer le compte."
                );
            }

        } catch (SQLIntegrityConstraintViolationException e) {

            if (e.getErrorCode() == 1451) {

                throw new IllegalArgumentException(
                        "Ce compte possède des données liées. "
                                + "Sa suppression est impossible."
                );
            }

            throw e;
        }
    }

    // Vérification de l'utilisateur
    private void verifierUtilisateur(Utilisateur utilisateur) {

        if (utilisateur == null || utilisateur.getId() == null) {

            throw new IllegalArgumentException(
                    "Utilisateur non identifié."
            );
        }
    }
}