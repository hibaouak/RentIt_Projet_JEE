package ma.emsi.rentit.dao;

import ma.emsi.rentit.metier.*;
import ma.emsi.rentit.util.ConnexionBD;

import java.sql.*;

public class CautionDAO {

    private final ReservationDAO reservationDAO = new ReservationDAO();

    public void ajouter(Caution caution) throws SQLException {
        String sql = """
                INSERT INTO caution
                    (reservation_id, montant, statut)
                VALUES (?, ?, ?)
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setLong(1, caution.getReservation().getId());
            ps.setBigDecimal(2, caution.getMontant());
            ps.setString(3, caution.getStatut().name());

            ps.executeUpdate();
        }
    }

    public Caution trouverParReservation(Long reservationId)
            throws SQLException {

        String sql = """
                SELECT * FROM caution
                WHERE reservation_id = ?
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setLong(1, reservationId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {

                    Reservation reservation =
                            reservationDAO.trouverParId(reservationId);

                    Caution caution = new Caution(
                            rs.getBigDecimal("montant"),
                            reservation
                    );

                    caution.setStatut(
                            StatutCaution.valueOf(rs.getString("statut"))
                    );

                    return caution;
                }
            }
        }

        return null;
    }

    public void modifierStatut(Long reservationId, StatutCaution statut)
            throws SQLException {

        String sql = """
                UPDATE caution
                SET statut = ?
                WHERE reservation_id = ?
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setString(1, statut.name());
            ps.setLong(2, reservationId);

            ps.executeUpdate();
        }
    }
}