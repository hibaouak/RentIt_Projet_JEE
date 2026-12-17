package ma.emsi.rentit.dao;

import jakarta.persistence.*;

import ma.emsi.rentit.metier.*;

import java.sql.SQLException;

public class CautionDAO extends JpaDAO {

    // Créer une caution
    public void ajouter(Caution caution)
            throws SQLException {

        transaction(em -> {

            Reservation reservation = em.find(
                    Reservation.class,
                    caution.getReservation().getId(),
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (reservation == null
                    || reservation.getStatut()
                    != StatutReservation.CONFIRMEE) {

                throw new IllegalArgumentException(
                        "La réservation doit être confirmée."
                );
            }

            if (em.find(Caution.class, reservation.getId())
                    != null) {

                throw new IllegalArgumentException(
                        "Une caution existe déjà."
                );
            }

            caution.setReservation(reservation);

            em.persist(caution);

            return null;
        });
    }

    // Consulter une caution
    public Caution trouverParReservation(Long reservationId)
            throws SQLException {

        return lire(em ->
                em.find(Caution.class, reservationId)
        );
    }

    // Déposer une caution
    public boolean deposer(Long reservationId,
                           Long locataireId)
            throws SQLException {

        return transaction(em -> {

            Reservation reservation = em.find(
                    Reservation.class,
                    reservationId,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (reservation == null
                    || reservation.getStatut()
                    != StatutReservation.CONFIRMEE
                    || !reservation.getLocataire().getId()
                    .equals(locataireId)) {

                return false;
            }

            Caution caution = em.find(
                    Caution.class,
                    reservationId,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (caution == null
                    || caution.getStatut()
                    != StatutCaution.EN_ATTENTE) {

                return false;
            }

            caution.deposer();

            return true;
        });
    }

    // Restituer une caution
    public boolean restituer(Long reservationId,
                             Long proprietaireId)
            throws SQLException {

        return transaction(em -> {

            Reservation reservation = em.find(
                    Reservation.class,
                    reservationId,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (reservation == null
                    || reservation.getStatut()
                    != StatutReservation.TERMINEE
                    || !reservation.getAnnonce()
                    .getProprietaire().getId()
                    .equals(proprietaireId)) {

                return false;
            }

            Caution caution = em.find(
                    Caution.class,
                    reservationId,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (caution == null
                    || caution.getStatut()
                    != StatutCaution.DEPOSEE) {

                return false;
            }

            boolean litigeOuvert = !em.createQuery(
                            """
                            SELECT l FROM Litige l
                            WHERE l.reservation.id = :id
                            AND l.statut = :statut
                            """,
                            Litige.class
                    )
                    .setParameter("id", reservationId)
                    .setParameter("statut", StatutLitige.OUVERT)
                    .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                    .getResultList()
                    .isEmpty();

            if (litigeOuvert) {
                return false;
            }

            caution.restituer();

            return true;
        });
    }

    // Compatibilité avec les anciennes méthodes
    public void modifierStatut(
            Long reservationId,
            StatutCaution statut)
            throws SQLException {

        if (statut == StatutCaution.DEPOSEE) {

            Caution caution =
                    trouverParReservation(reservationId);

            if (caution == null || !deposer(
                    reservationId,
                    caution.getReservation()
                            .getLocataire().getId())) {

                throw new IllegalArgumentException(
                        "Dépôt impossible."
                );
            }

        } else if (statut == StatutCaution.RESTITUEE) {

            Caution caution =
                    trouverParReservation(reservationId);

            if (caution == null || !restituer(
                    reservationId,
                    caution.getReservation().getAnnonce()
                            .getProprietaire().getId())) {

                throw new IllegalArgumentException(
                        "Restitution impossible."
                );
            }

        } else {

            throw new IllegalArgumentException(
                    "Transition de caution non autorisée."
            );
        }
    }
}