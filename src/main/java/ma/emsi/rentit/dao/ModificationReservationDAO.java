package ma.emsi.rentit.dao;

import ma.emsi.rentit.util.ConnexionBD;

import java.sql.*;
import java.time.LocalDate;

public class ModificationReservationDAO {

    public boolean modifier(Long id,
                            Long locataireId,
                            LocalDate debut,
                            LocalDate fin)
            throws SQLException {

        String sql = """
                UPDATE reservation
                SET date_debut = ?, date_fin = ?
                WHERE id = ?
                AND locataire_id = ?
                AND statut = 'EN_ATTENTE'
                """;

        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(debut));
            ps.setDate(2, Date.valueOf(fin));
            ps.setLong(3, id);
            ps.setLong(4, locataireId);

            return ps.executeUpdate() == 1;
        }
    }

    public boolean supprimer(Long id, Long locataireId)
            throws SQLException {

        String sql = """
                DELETE FROM reservation
                WHERE id = ?
                AND locataire_id = ?
                AND statut = 'EN_ATTENTE'
                """;

        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.setLong(2, locataireId);

            return ps.executeUpdate() == 1;
        }
    }
}