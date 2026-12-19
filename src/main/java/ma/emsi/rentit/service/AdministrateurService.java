package ma.emsi.rentit.service;

import ma.emsi.rentit.dao.AdministrateurDAO;
import ma.emsi.rentit.metier.Administrateur;
import ma.emsi.rentit.metier.Role;
import ma.emsi.rentit.metier.Utilisateur;

import java.sql.SQLException;
import java.util.Map;

public class AdministrateurService {

    private final AdministrateurDAO administrateurDAO =
            new AdministrateurDAO();

    public Map<String, Long> consulterStatistiques(
            Utilisateur utilisateur)
            throws SQLException {

        verifierAdministrateur(utilisateur);

        return administrateurDAO.chargerStatistiques();
    }

    private void verifierAdministrateur(
            Utilisateur utilisateur) {

        if (!(utilisateur instanceof Administrateur)
                || utilisateur.getRole() != Role.ADMIN
                || utilisateur.getId() == null) {

            throw new IllegalArgumentException(
                    "Accès réservé aux administrateurs."
            );
        }
    }
}