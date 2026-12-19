package ma.emsi.rentit.dao;

import jakarta.persistence.EntityManager;

import ma.emsi.rentit.metier.StatutReservation;
import ma.emsi.rentit.metier.StatutLitige;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class AdministrateurDAO extends JpaDAO {

    public Map<String, Long> chargerStatistiques()
            throws SQLException {

        return lire(em -> {

            Map<String, Long> stats =
                    new LinkedHashMap<>();

            stats.put(
                    "nbLocataires",
                    em.createQuery(
                            "SELECT COUNT(l) FROM Locataire l",
                            Long.class
                    ).getSingleResult()
            );

            stats.put(
                    "nbProprietaires",
                    em.createQuery(
                            "SELECT COUNT(p) FROM Proprietaire p",
                            Long.class
                    ).getSingleResult()
            );

            stats.put(
                    "nbAnnonces",
                    em.createQuery(
                            "SELECT COUNT(a) FROM Annonce a",
                            Long.class
                    ).getSingleResult()
            );

            stats.put(
                    "nbAnnoncesActives",
                    em.createQuery(
                            """
                            SELECT COUNT(a)
                            FROM Annonce a
                            WHERE a.active = true
                            """,
                            Long.class
                    ).getSingleResult()
            );

            stats.put(
                    "nbReservations",
                    em.createQuery(
                            "SELECT COUNT(r) FROM Reservation r",
                            Long.class
                    ).getSingleResult()
            );

            stats.put(
                    "enAttente",
                    compterReservations(
                            em,
                            StatutReservation.EN_ATTENTE
                    )
            );

            stats.put(
                    "confirmees",
                    compterReservations(
                            em,
                            StatutReservation.CONFIRMEE
                    )
            );

            stats.put(
                    "refusees",
                    compterReservations(
                            em,
                            StatutReservation.REFUSEE
                    )
            );

            stats.put(
                    "terminees",
                    compterReservations(
                            em,
                            StatutReservation.TERMINEE
                    )
            );

            stats.put(
                    "nbLitigesOuverts",
                    em.createQuery(
                                    """
                                    SELECT COUNT(l)
                                    FROM Litige l
                                    WHERE l.statut = :statut
                                    """,
                                    Long.class
                            )
                            .setParameter(
                                    "statut",
                                    StatutLitige.OUVERT
                            )
                            .getSingleResult()
            );

            stats.put(
                    "nbAvis",
                    em.createQuery(
                            "SELECT COUNT(a) FROM Avis a",
                            Long.class
                    ).getSingleResult()
            );

            return stats;
        });
    }

    private long compterReservations(
            EntityManager em,
            StatutReservation statut) {

        return em.createQuery(
                        """
                        SELECT COUNT(r)
                        FROM Reservation r
                        WHERE r.statut = :statut
                        """,
                        Long.class
                )
                .setParameter("statut", statut)
                .getSingleResult();
    }
}