package ma.emsi.rentit.metier;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "caution")
public class Caution {

    @Id
    @Column(name = "reservation_id")
    private Long id;

    @Column(name = "montant", nullable = false,
            precision = 10, scale = 2)
    private BigDecimal montant;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutCaution statut =
            StatutCaution.EN_ATTENTE;

    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @MapsId
    @JoinColumn(name = "reservation_id")
    private Reservation reservation;

    public Caution() {
    }

    public Caution(BigDecimal montant,
                   Reservation reservation) {

        setMontant(montant);
        setReservation(reservation);
    }

    public void deposer() {

        if (statut != StatutCaution.EN_ATTENTE) {

            throw new IllegalStateException(
                    "Seule une caution en attente "
                            + "peut être déposée."
            );
        }

        this.statut = StatutCaution.DEPOSEE;
    }

    public void restituer() {

        if (statut != StatutCaution.DEPOSEE) {

            throw new IllegalStateException(
                    "Seule une caution déposée "
                            + "peut être restituée."
            );
        }

        this.statut = StatutCaution.RESTITUEE;
    }

    public boolean estRestituee() {
        return statut == StatutCaution.RESTITUEE;
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {

        if (montant == null
                || montant.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Le montant doit être strictement positif."
            );
        }

        this.montant = montant;
    }

    public StatutCaution getStatut() {
        return statut;
    }

    public void setStatut(StatutCaution statut) {

        if (statut == null) {

            throw new IllegalArgumentException(
                    "Le statut est obligatoire."
            );
        }

        this.statut = statut;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public void setReservation(Reservation reservation) {

        if (reservation == null) {

            throw new IllegalArgumentException(
                    "La caution doit être liée à une réservation."
            );
        }

        this.reservation = reservation;
        this.id = reservation.getId();
    }
}