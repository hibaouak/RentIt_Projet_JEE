package ma.emsi.rentit.dao;

import jakarta.persistence.*;

import ma.emsi.rentit.metier.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ReservationDAO extends JpaDAO {

    // CREATE
    public void ajouter(Reservation reservation)
            throws SQLException {

        transaction(em -> {

            Annonce annonce = em.find(
                    Annonce.class,
                    reservation.getAnnonce().getId(),
                    LockModeType.PESSIMISTIC_WRITE
            );

            Locataire locataire = em.find(
                    Locataire.class,
                    reservation.getLocataire().getId()
            );

            if (annonce == null || !annonce.isActive()
                    || locataire == null) {

                throw new IllegalArgumentException(
                        "Annonce ou locataire invalide."
                );
            }

            reservation.setAnnonce(annonce);
            reservation.setLocataire(locataire);

            em.persist(reservation);

            return null;
        });
    }

    // READ
    public Reservation trouverParId(Long id)
            throws SQLException {

        return lire(em ->
                em.find(Reservation.class, id)
        );
    }

    public List<Reservation> listerParLocataire(
            Long locataireId)
            throws SQLException {

        return lire(em -> em.createQuery(
                        "SELECT r FROM Reservation r "
                                + "WHERE r.locataire.id = :id "
                                + "ORDER BY r.id DESC",
                        Reservation.class
                )
                .setParameter("id", locataireId)
                .getResultList());
    }

    public List<Reservation> listerParProprietaire(
            Long proprietaireId)
            throws SQLException {

        return lire(em -> em.createQuery(
                        "SELECT r FROM Reservation r "
                                + "WHERE r.annonce.proprietaire.id = :id "
                                + "ORDER BY r.id DESC",
                        Reservation.class
                )
                .setParameter("id", proprietaireId)
                .getResultList());
    }

    // Modifier le statut
    public void modifierStatut(
            Long reservationId,
            StatutReservation statut)
            throws SQLException {

        transaction(em -> {

            Reservation reservation = em.find(
                    Reservation.class,
                    reservationId,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (reservation == null) {

                throw new IllegalArgumentException(
                        "Réservation introuvable."
                );
            }

            if (statut == StatutReservation.TERMINEE) {

                if (reservation.getStatut()
                        != StatutReservation.CONFIRMEE
                        || !LocalDate.now().isAfter(
                        reservation.getDateFin())) {

                    throw new IllegalArgumentException(
                            "La réservation ne peut pas être terminée."
                    );
                }

                reservation.terminer();

            } else if (statut == StatutReservation.REFUSEE) {

                if (reservation.getStatut()
                        != StatutReservation.EN_ATTENTE) {

                    throw new IllegalArgumentException(
                            "La réservation n'est plus en attente."
                    );
                }

                reservation.refuser();

            } else if (reservation.getStatut() != statut) {

                throw new IllegalArgumentException(
                        "Transition de statut non autorisée."
                );
            }

            return null;
        });
    }

    // Refuser une réservation
    public boolean refuserSiEnAttente(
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
                    || reservation.getStatut()
                    != StatutReservation.EN_ATTENTE
                    || !reservation.getAnnonce()
                    .getProprietaire().getId()
                    .equals(proprietaireId)) {

                return false;
            }

            reservation.refuser();

            return true;
        });
    }

    // Vérifier le chevauchement
    public boolean existeChevauchementConfirme(
            Long annonceId,
            LocalDate debut,
            LocalDate fin,
            Long reservationIdExclue)
            throws SQLException {

        return lire(em -> {

            String jpql = """
                    SELECT COUNT(r)
                    FROM Reservation r
                    WHERE r.annonce.id = :annonceId
                    AND r.statut = :statut
                    AND r.dateDebut <= :fin
                    AND r.dateFin >= :debut
                    """;

            if (reservationIdExclue != null) {

                jpql += " AND r.id <> :exclue";
            }

            TypedQuery<Long> query =
                    em.createQuery(jpql, Long.class);

            query.setParameter("annonceId", annonceId);
            query.setParameter(
                    "statut",
                    StatutReservation.CONFIRMEE
            );

            query.setParameter("debut", debut);
            query.setParameter("fin", fin);

            if (reservationIdExclue != null) {

                query.setParameter(
                        "exclue", reservationIdExclue
                );
            }

            return query.getSingleResult() > 0;
        });
    }

    // Statistiques
    public long compterParProprietaireEtStatut(
            Long proprietaireId,
            StatutReservation statut)
            throws SQLException {

        return lire(em -> em.createQuery(
                        """
                        SELECT COUNT(r)
                        FROM Reservation r
                        WHERE r.annonce.proprietaire.id = :id
                        AND r.statut = :statut
                        """,
                        Long.class
                )
                .setParameter("id", proprietaireId)
                .setParameter("statut", statut)
                .getSingleResult());
    }

    // Confirmation avec contrôle de disponibilité
    public void confirmerSiDisponible(
            Long reservationId,
            Long annonceId,
            Long proprietaireId)
            throws SQLException {

        transaction(em -> {

            // Verrouiller l'annonce
            Annonce annonce = em.find(
                    Annonce.class,
                    annonceId,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (annonce == null
                    || !annonce.getProprietaire().getId()
                    .equals(proprietaireId)) {

                throw new IllegalArgumentException(
                        "Annonce introuvable ou accès interdit."
                );
            }

            if (!annonce.isActive()) {

                throw new IllegalArgumentException(
                        "Cette annonce a été retirée."
                );
            }

            // Verrouiller la réservation
            Reservation reservation = em.find(
                    Reservation.class,
                    reservationId,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (reservation == null
                    || !reservation.getAnnonce().getId()
                    .equals(annonceId)) {

                throw new IllegalArgumentException(
                        "Réservation introuvable."
                );
            }

            if (reservation.getStatut()
                    != StatutReservation.EN_ATTENTE) {

                throw new IllegalArgumentException(
                        "La réservation n'est plus en attente."
                );
            }

            if (reservation.getDateDebut()
                    .isBefore(LocalDate.now())) {

                throw new IllegalArgumentException(
                        "La date de début est déjà passée."
                );
            }

            // Rechercher les conflits
            List<Reservation> conflits = em.createQuery(
                            """
                            SELECT r FROM Reservation r
                            WHERE r.annonce.id = :annonceId
                            AND r.statut = :statut
                            AND r.id <> :reservationId
                            AND r.dateDebut <= :fin
                            AND r.dateFin >= :debut
                            """,
                            Reservation.class
                    )
                    .setParameter("annonceId", annonceId)
                    .setParameter(
                            "statut",
                            StatutReservation.CONFIRMEE
                    )
                    .setParameter("reservationId", reservationId)
                    .setParameter("debut", reservation.getDateDebut())
                    .setParameter("fin", reservation.getDateFin())
                    .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                    .getResultList();

            if (!conflits.isEmpty()) {

                throw new IllegalArgumentException(
                        "Le matériel est déjà réservé "
                                + "sur cette période."
                );
            }

            reservation.confirmer();

            return null;
        });
    }
}