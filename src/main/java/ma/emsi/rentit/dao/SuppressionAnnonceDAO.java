package ma.emsi.rentit.dao;

import ma.emsi.rentit.util.ConnexionBD;
import java.sql.*;

public class SuppressionAnnonceDAO {

    public boolean supprimer(Long annonceId,
                             Long proprietaireId)
            throws SQLException {

        String sql = """
                DELETE FROM annonce
                WHERE id = ?
                AND proprietaire_id = ?
                AND NOT EXISTS (
                    SELECT 1 FROM reservation
                    WHERE annonce_id = annonce.id
                )
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setLong(1, annonceId);
            ps.setLong(2, proprietaireId);

            return ps.executeUpdate() == 1;
        }
    }
}