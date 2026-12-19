package ma.emsi.rentit.metier;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "avis")
public class Avis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "note", nullable = false)
    private int note;

    @Column(name = "commentaire", nullable = false,
            columnDefinition = "TEXT")
    private String commentaire;

    @Column(name = "date_publication", nullable = false)
    private LocalDateTime datePublication =
            LocalDateTime.now();

    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "reservation_id",
            nullable = false, unique = true)
    private Reservation reservation;
    @Column(name = "visible", nullable = false)
    private boolean visible = true;

    public Avis() {
    }

    public Avis(Long id, int note, String commentaire,
                Reservation reservation) {

        this.id = id;
        setNote(note);
        this.commentaire = commentaire;
        setReservation(reservation);
    }

    public void modifier(int note, String commentaire) {

        setNote(note);
        this.commentaire = commentaire;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getNote() {
        return note;
    }

    public void setNote(int note) {

        if (note < 1 || note > 5) {

            throw new IllegalArgumentException(
                    "La note doit être comprise entre 1 et 5."
            );
        }

        this.note = note;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public LocalDateTime getDatePublication() {
        return datePublication;
    }

    public void setDatePublication(
            LocalDateTime datePublication) {

        if (datePublication == null) {

            throw new IllegalArgumentException(
                    "La date de publication est obligatoire."
            );
        }

        this.datePublication = datePublication;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public void setReservation(Reservation reservation) {

        if (reservation == null) {

            throw new IllegalArgumentException(
                    "L'avis doit être lié à une réservation."
            );
        }

        this.reservation = reservation;
    }
    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }
}