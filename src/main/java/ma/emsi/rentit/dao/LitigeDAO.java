package ma.emsi.rentit.dao;

import jakarta.persistence.*;

import ma.emsi.rentit.metier.*;

import java.sql.SQLException;
import java.util.List;

public class LitigeDAO extends JpaDAO {

    // Signaler un litige
    public void ajouter(Litige litige)
            throws SQLException {

        transaction(em -> {

            Reservation reservation = em.find(
                    Reservation.class,
                    litige.getReservation().getId(),
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (reservation == null
                    || (reservation.getStatut()
                    != StatutReservation.CONFIRMEE
                    && reservation.getStatut()
                    != StatutReservation.TERMINEE)) {

                throw new IllegalArgumentException(
                        "Signalement du litige impossible."
                );
            }

            litige.setReservation(reservation);

            em.persist(litige);

            return null;
        });
    }

    // Consulter les litiges
    public List<Litige> listerParReservation(
            Long reservationId)
            throws SQLException {

        return lire(em -> em.createQuery(
                        """
                        SELECT l FROM Litige l
                        WHERE l.reservation.id = :id
                        ORDER BY l.dateCreation DESC, l.id DESC
                        """,
                        Litige.class
                )
                .setParameter("id", reservationId)
                .getResultList());
    }

    // Clôturer un litige
    public boolean cloturer(
            Long litigeId,
            Long reservationId,
            Long proprietaireId)
            throws SQLException {

        return transaction(em -> {

            Reservation reservation = em.find(
                    Reservation.class,
                    reservationId,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (reservation == null
                    || !reservation.getAnnonce()
                    .getProprietaire().getId()
                    .equals(proprietaireId)) {

                return false;
            }

            Litige litige = em.find(
                    Litige.class,
                    litigeId,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (litige == null
                    || !litige.getReservation().getId()
                    .equals(reservationId)
                    || !litige.estOuvert()) {

                return false;
            }

            litige.cloturer();

            return true;
        });
    }

    // Vérifier l'existence d'un litige ouvert
    public boolean existeLitigeOuvert(Long reservationId)
            throws SQLException {

        return lire(em -> em.createQuery(
                        """
                        SELECT COUNT(l)
                        FROM Litige l
                        WHERE l.reservation.id = :id
                        AND l.statut = :statut
                        """,
                        Long.class
                )
                .setParameter("id", reservationId)
                .setParameter("statut", StatutLitige.OUVERT)
                .getSingleResult() > 0);
    }

    // Compatibilité avec les anciennes méthodes
    public void modifierStatut(
            Long litigeId,
            StatutLitige statut)
            throws SQLException {

        if (statut != StatutLitige.CLOTURE) {

            throw new IllegalArgumentException(
                    "Transition de litige non autorisée."
            );
        }

        Litige litige = lire(em ->
                em.find(Litige.class, litigeId)
        );

        if (litige == null || !cloturer(
                litigeId,
                litige.getReservation().getId(),
                litige.getReservation().getAnnonce()
                        .getProprietaire().getId())) {

            throw new IllegalArgumentException(
                    "Clôture impossible."
            );
        }
    }
}