package ma.emsi.rentit.dao;

import ma.emsi.rentit.metier.*;
import ma.emsi.rentit.util.ConnexionBD;

import java.sql.*;

public class CautionDAO {

    private final ReservationDAO reservationDAO =
            new ReservationDAO();

    // Créer une caution
    public void ajouter(Caution caution)
            throws SQLException {

        String sql = """
                INSERT INTO caution
                (reservation_id, montant, statut)
                SELECT id, ?, ?
                FROM reservation
                WHERE id = ?
                AND statut = 'CONFIRMEE'
                """;

        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setBigDecimal(1, caution.getMontant());
            ps.setString(2, caution.getStatut().name());
            ps.setLong(3, caution.getReservation().getId());

            if (ps.executeUpdate() != 1) {
                throw new IllegalArgumentException(
                        "Création de la caution impossible."
                );
            }
        }
    }

    // Consulter une caution
    public Caution trouverParReservation(Long reservationId)
            throws SQLException {

        String sql = """
                SELECT * FROM caution
                WHERE reservation_id = ?
                """;

        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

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
                            StatutCaution.valueOf(
                                    rs.getString("statut")
                            )
                    );

                    return caution;
                }
            }
        }

        return null;
    }

    // Déposer une caution
    public boolean deposer(Long reservationId, Long locataireId)
            throws SQLException {

        String sql = """
                UPDATE caution c
                JOIN reservation r
                    ON r.id = c.reservation_id
                SET c.statut = 'DEPOSEE'
                WHERE c.reservation_id = ?
                AND r.locataire_id = ?
                AND r.statut = 'CONFIRMEE'
                AND c.statut = 'EN_ATTENTE'
                """;

        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, reservationId);
            ps.setLong(2, locataireId);

            return ps.executeUpdate() == 1;
        }
    }

    // Restituer une caution
    public boolean restituer(Long reservationId, Long proprietaireId)
            throws SQLException {

        String sql = """
                UPDATE caution c
                JOIN reservation r
                    ON r.id = c.reservation_id
                JOIN annonce a
                    ON a.id = r.annonce_id
                SET c.statut = 'RESTITUEE'
                WHERE c.reservation_id = ?
                AND a.proprietaire_id = ?
                AND r.statut = 'TERMINEE'
                AND c.statut = 'DEPOSEE'
                AND NOT EXISTS (
                    SELECT 1 FROM litige l
                    WHERE l.reservation_id = r.id
                    AND l.statut = 'OUVERT'
                )
                """;

        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, reservationId);
            ps.setLong(2, proprietaireId);

            return ps.executeUpdate() == 1;
        }
    }

    // Compatibilité avec les anciennes méthodes
    public void modifierStatut(Long reservationId,
                               StatutCaution statut)
            throws SQLException {

        String sql = """
                UPDATE caution
                SET statut = ?
                WHERE reservation_id = ?
                """;

        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, statut.name());
            ps.setLong(2, reservationId);

            ps.executeUpdate();
        }
    }
}