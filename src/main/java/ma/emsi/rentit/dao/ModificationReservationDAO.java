package ma.emsi.rentit.dao;

import jakarta.persistence.*;

import ma.emsi.rentit.metier.*;

import java.sql.SQLException;
import java.time.LocalDate;

public class ModificationReservationDAO extends JpaDAO {

    // Modifier les dates
    public boolean modifier(
            Long id,
            Long locataireId,
            LocalDate debut,
            LocalDate fin)
            throws SQLException {

        return transaction(em -> {

            Reservation reservation = em.find(
                    Reservation.class,
                    id,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (!estModifiable(reservation, locataireId)) {
                return false;
            }

            if (debut == null || fin == null
                    || debut.isAfter(fin)
                    || debut.isBefore(LocalDate.now())
                    || !reservation.getAnnonce().isActive()) {

                return false;
            }

            reservation.modifierDates(debut, fin);

            return true;
        });
    }

    // Supprimer une réservation
    public boolean supprimer(
            Long id,
            Long locataireId)
            throws SQLException {

        return transaction(em -> {

            Reservation reservation = em.find(
                    Reservation.class,
                    id,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (!estModifiable(reservation, locataireId)) {
                return false;
            }

            em.remove(reservation);

            return true;
        });
    }

    private boolean estModifiable(
            Reservation reservation,
            Long locataireId) {

        return reservation != null
                && reservation.getLocataire().getId()
                .equals(locataireId)
                && reservation.getStatut()
                == StatutReservation.EN_ATTENTE;
    }
}