package ma.emsi.rentit.service;

import ma.emsi.rentit.dao.LitigeDAO;
import ma.emsi.rentit.metier.Litige;
import ma.emsi.rentit.metier.Utilisateur;

import java.sql.SQLException;
import java.util.List;

public class LitigeService {

    private final LitigeDAO litigeDAO =
            new LitigeDAO();

    private final ReservationService reservationService =
            new ReservationService();

    public List<Litige> consulter(
            Utilisateur utilisateur,
            Long reservationId
    ) throws SQLException {

        reservationService.consulterDetail(
                utilisateur,
                reservationId
        );

        return litigeDAO.listerParReservation(
                reservationId
        );
    }
}