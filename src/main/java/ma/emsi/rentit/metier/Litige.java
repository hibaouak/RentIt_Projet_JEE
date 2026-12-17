package ma.emsi.rentit.metier;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "litige")
public class Litige {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "description", nullable = false,
            columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutLitige statut = StatutLitige.OUVERT;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation =
            LocalDateTime.now();

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    public Litige() {
    }

    public Litige(Long id, String description,
                  Reservation reservation) {

        this.id = id;
        setDescription(description);
        setReservation(reservation);
    }

    public boolean estOuvert() {
        return statut == StatutLitige.OUVERT;
    }

    public void cloturer() {

        if (!estOuvert()) {

            throw new IllegalStateException(
                    "Ce litige est déjà clôturé."
            );
        }

        this.statut = StatutLitige.CLOTURE;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {

        if (description == null || description.isBlank()) {

            throw new IllegalArgumentException(
                    "La description du litige est obligatoire."
            );
        }

        this.description = description;
    }

    public StatutLitige getStatut() {
        return statut;
    }

    public void setStatut(StatutLitige statut) {

        if (statut == null) {

            throw new IllegalArgumentException(
                    "Le statut est obligatoire."
            );
        }

        this.statut = statut;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {

        if (dateCreation == null) {

            throw new IllegalArgumentException(
                    "La date de création est obligatoire."
            );
        }

        this.dateCreation = dateCreation;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public void setReservation(Reservation reservation) {

        if (reservation == null) {

            throw new IllegalArgumentException(
                    "Le litige doit être lié à une réservation."
            );
        }

        this.reservation = reservation;
    }
}