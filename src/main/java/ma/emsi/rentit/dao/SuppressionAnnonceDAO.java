package ma.emsi.rentit.dao;

import jakarta.persistence.LockModeType;

import ma.emsi.rentit.metier.Annonce;

import java.sql.SQLException;

public class SuppressionAnnonceDAO extends JpaDAO {

    public boolean supprimer(
            Long annonceId,
            Long proprietaireId)
            throws SQLException {

        return transaction(em -> {

            Annonce annonce = em.find(
                    Annonce.class,
                    annonceId,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (annonce == null
                    || !annonce.getProprietaire().getId()
                    .equals(proprietaireId)) {

                return false;
            }

            Long nombreReservations = em.createQuery(
                            """
                            SELECT COUNT(r)
                            FROM Reservation r
                            WHERE r.annonce.id = :id
                            """,
                            Long.class
                    )
                    .setParameter("id", annonceId)
                    .getSingleResult();

            if (nombreReservations > 0) {
                return false;
            }

            em.remove(annonce);

            return true;
        });
    }
}