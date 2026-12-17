package ma.emsi.rentit.service;

import ma.emsi.rentit.dao.CautionDAO;
import ma.emsi.rentit.metier.Caution;
import ma.emsi.rentit.metier.Utilisateur;

import java.sql.SQLException;

public class CautionService {

    private final CautionDAO cautionDAO = new CautionDAO();

    private final ReservationService reservationService =
            new ReservationService();

    public Caution consulter(Utilisateur utilisateur, Long reservationId)
            throws SQLException {

        // Autorise uniquement le locataire ou le propriétaire concerné.
        reservationService.consulterDetail(
                utilisateur,
                reservationId
        );

        return cautionDAO.trouverParReservation(reservationId);
    }
}