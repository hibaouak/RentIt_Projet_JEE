package ma.emsi.rentit.dao;

import jakarta.persistence.*;

import ma.emsi.rentit.metier.*;

import java.sql.SQLException;

import java.util.List;

public class AvisDAO extends JpaDAO {

    // CREATE
    public void ajouter(Avis avis)
            throws SQLException {

        transaction(em -> {

            Reservation reservation = em.find(
                    Reservation.class,
                    avis.getReservation().getId(),
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (reservation == null
                    || reservation.getStatut()
                    != StatutReservation.TERMINEE
                    || !reservation.getLocataire().getId()
                    .equals(avis.getReservation()
                            .getLocataire().getId())) {

                throw new IllegalArgumentException(
                        "Cette réservation ne permet pas "
                                + "de publier un avis."
                );
            }

            avis.setReservation(reservation);

            em.persist(avis);

            return null;
        });
    }

    // READ
    public Avis trouverParReservation(Long reservationId)
            throws SQLException {

        return lire(em -> em.createQuery(
                        """
                        SELECT a FROM Avis a
                        WHERE a.reservation.id = :id
                        """,
                        Avis.class
                )
                .setParameter("id", reservationId)
                .getResultStream()
                .findFirst()
                .orElse(null));
    }

    public Avis trouverPour(Reservation reservation)
            throws SQLException {

        return trouverParReservation(
                reservation.getId()
        );
    }

    // UPDATE
    public void modifier(Avis avis)
            throws SQLException {

        transaction(em -> {

            Avis existant = verifierAuteur(em, avis);

            existant.modifier(
                    avis.getNote(),
                    avis.getCommentaire()
            );

            return null;
        });
    }

    // DELETE
    public void supprimer(Avis avis)
            throws SQLException {

        transaction(em -> {

            Avis existant = verifierAuteur(em, avis);

            if (!existant.isVisible()) {

                throw new IllegalArgumentException(
                        "Cet avis fait l'objet d'une modération. "
                                + "Contactez l'administrateur."
                );
            }

            em.remove(existant);

            return null;
        });
    }

    private Avis verifierAuteur(
            EntityManager em,
            Avis avis) {

        Avis existant = em.find(
                Avis.class,
                avis.getId(),
                LockModeType.PESSIMISTIC_WRITE
        );

        if (existant == null
                || !existant.getReservation().getId()
                .equals(avis.getReservation().getId())
                || existant.getReservation().getStatut()
                != StatutReservation.TERMINEE
                || !existant.getReservation()
                .getLocataire().getId()
                .equals(avis.getReservation()
                        .getLocataire().getId())) {

            throw new IllegalArgumentException(
                    "Avis introuvable ou non modifiable."
            );
        }

        return existant;
    }
    public List<Avis> listerParAnnonce(Long annonceId)
            throws SQLException {

        return lire(em -> em.createQuery(
                        """
                        SELECT a FROM Avis a
                        WHERE a.reservation.annonce.id = :id
                        AND a.reservation.annonce.active = true
                        AND a.reservation.statut = :statut
                        AND a.visible = true
                        ORDER BY a.datePublication DESC
                        """,
                        Avis.class
                )
                .setParameter("id", annonceId)
                .setParameter(
                        "statut",
                        StatutReservation.TERMINEE
                )
                .getResultList());
    }
}