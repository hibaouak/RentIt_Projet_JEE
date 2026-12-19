package ma.emsi.rentit.dao;

import jakarta.persistence.EntityManager;

import ma.emsi.rentit.metier.StatutReservation;
import ma.emsi.rentit.metier.StatutLitige;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import jakarta.persistence.LockModeType;
import ma.emsi.rentit.metier.Litige;
import ma.emsi.rentit.metier.Reservation;
import java.util.List;
import ma.emsi.rentit.metier.Annonce;
import ma.emsi.rentit.metier.Utilisateur;
import ma.emsi.rentit.metier.Role;
import ma.emsi.rentit.metier.Reservation;
import ma.emsi.rentit.metier.Avis;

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
            stats.put(
                    "nbComptesSuspendus",
                    em.createQuery(
                            """
                            SELECT COUNT(u)
                            FROM Utilisateur u
                            WHERE u.actif = false
                            """,
                            Long.class
                    ).getSingleResult()
            );

            stats.put(
                    "nbAvisMasques",
                    em.createQuery(
                            """
                            SELECT COUNT(a)
                            FROM Avis a
                            WHERE a.visible = false
                            """,
                            Long.class
                    ).getSingleResult()
            );

            stats.put(
                    "nbLitigesClotures",
                    em.createQuery(
                                    """
                                    SELECT COUNT(l)
                                    FROM Litige l
                                    WHERE l.statut = :statut
                                    """,
                                    Long.class
                            )
                            .setParameter("statut", StatutLitige.CLOTURE)
                            .getSingleResult()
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
    public List<Litige> listerLitiges() throws SQLException {

        return lire(em -> em.createQuery(
                """
                SELECT l FROM Litige l
                JOIN FETCH l.reservation r
                JOIN FETCH r.annonce a
                JOIN FETCH a.proprietaire
                JOIN FETCH r.locataire
                ORDER BY l.dateCreation DESC, l.id DESC
                """,
                Litige.class
        ).getResultList());
    }

    public boolean cloturerLitige(Long litigeId)
            throws SQLException {

        return transaction(em -> {

            List<Long> ids = em.createQuery(
                            """
                            SELECT l.reservation.id
                            FROM Litige l
                            WHERE l.id = :id
                            """,
                            Long.class
                    )
                    .setParameter("id", litigeId)
                    .getResultList();

            if (ids.isEmpty()) {
                return false;
            }

            Long reservationId = ids.get(0);

            Reservation reservation = em.find(
                    Reservation.class,
                    reservationId,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (reservation == null) {
                return false;
            }

            Litige litige = em.find(
                    Litige.class,
                    litigeId,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (litige == null
                    || !litige.getReservation().getId().equals(reservationId)
                    || !litige.estOuvert()) {

                return false;
            }

            litige.cloturer();

            return true;
        });
    }
    // Consulter toutes les annonces
    public List<Annonce> listerAnnonces()
            throws SQLException {

        return lire(em -> em.createQuery(
                """
                SELECT a FROM Annonce a
                JOIN FETCH a.proprietaire
                ORDER BY a.id DESC
                """,
                Annonce.class
        ).getResultList());
    }

    // Modifier l'état d'une annonce
    public boolean modifierEtatAnnonce(Long annonceId,
                                       boolean active)
            throws SQLException {

        return transaction(em -> {

            Annonce annonce = em.find(
                    Annonce.class,
                    annonceId,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (annonce == null) {
                return false;
            }

            annonce.setActive(active);

            return true;
        });
    }
    // Consulter tous les utilisateurs
    public List<Utilisateur> listerUtilisateurs()
            throws SQLException {

        return lire(em -> em.createQuery(
                """
                SELECT u FROM Utilisateur u
                ORDER BY u.id DESC
                """,
                Utilisateur.class
        ).getResultList());
    }

    // Suspendre ou réactiver un compte
    public boolean modifierEtatUtilisateur(
            Long utilisateurId,
            boolean actif)
            throws SQLException {

        return transaction(em -> {

            Utilisateur utilisateur = em.find(
                    Utilisateur.class,
                    utilisateurId,
                    LockModeType.PESSIMISTIC_WRITE
            );

            // Protéger les comptes administrateurs
            if (utilisateur == null
                    || utilisateur.getRole() == Role.ADMIN) {

                return false;
            }

            utilisateur.setActif(actif);

            return true;
        });
    }
    public List<Reservation> listerReservations()
            throws SQLException {

        return lire(em -> em.createQuery(
                """
                SELECT r FROM Reservation r
                JOIN FETCH r.annonce a
                JOIN FETCH a.proprietaire
                JOIN FETCH r.locataire
                ORDER BY r.id DESC
                """,
                Reservation.class
        ).getResultList());
    }
    // Consulter tous les avis
    public List<Avis> listerAvis()
            throws SQLException {

        return lire(em -> em.createQuery(
                """
                SELECT av FROM Avis av
                JOIN FETCH av.reservation r
                JOIN FETCH r.annonce
                JOIN FETCH r.locataire
                ORDER BY av.datePublication DESC, av.id DESC
                """,
                Avis.class
        ).getResultList());
    }

    // Masquer ou republier un avis
    public boolean modifierVisibiliteAvis(
            Long avisId,
            boolean visible)
            throws SQLException {

        return transaction(em -> {

            Avis avis = em.find(
                    Avis.class,
                    avisId,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (avis == null) {
                return false;
            }

            avis.setVisible(visible);

            return true;
        });
    }
    public List<Reservation> listerReservationsRecentes()
            throws SQLException {

        return lire(em -> em.createQuery(
                        """
                        SELECT r FROM Reservation r
                        JOIN FETCH r.annonce
                        JOIN FETCH r.locataire
                        ORDER BY r.id DESC
                        """,
                        Reservation.class
                )
                .setMaxResults(5)
                .getResultList());
    }
}