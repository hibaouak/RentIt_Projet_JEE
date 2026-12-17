package ma.emsi.rentit.service;

import ma.emsi.rentit.dao.SuppressionAnnonceDAO;
import ma.emsi.rentit.metier.*;

import java.sql.SQLException;

public class SuppressionAnnonceService {

    private final SuppressionAnnonceDAO dao =
            new SuppressionAnnonceDAO();

    public void supprimer(Utilisateur utilisateur,
                          Long annonceId)
            throws SQLException {

        if (!(utilisateur instanceof Proprietaire)
                || utilisateur.getId() == null) {

            throw new IllegalArgumentException(
                    "Accès réservé aux propriétaires."
            );
        }

        if (annonceId == null || annonceId <= 0) {

            throw new IllegalArgumentException(
                    "Identifiant invalide."
            );
        }

        if (!dao.supprimer(annonceId, utilisateur.getId())) {

            throw new IllegalArgumentException(
                    "Suppression impossible. Cette annonce possède "
                            + "des réservations ou ne vous appartient pas."
            );
        }
    }
}