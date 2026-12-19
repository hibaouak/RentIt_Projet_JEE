package ma.emsi.rentit.metier;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "annonce")
public class Annonce {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "titre", nullable = false)
    private String titre;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "prix_par_jour", nullable = false)
    private BigDecimal prixParJour;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "image")
    private String image;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "proprietaire_id", nullable = false)
    private Proprietaire proprietaire;

    public Annonce() {
    }

    public Annonce(Long id,
                   String titre,
                   String description,
                   BigDecimal prixParJour,
                   Proprietaire proprietaire) {

        this.id = id;
        this.titre = titre;
        this.description = description;
        setPrixParJour(prixParJour);
        this.proprietaire = proprietaire;
    }

    public void modifier(String titre,
                         String description,
                         BigDecimal prixParJour) {

        setPrixParJour(prixParJour);
        this.titre = titre;
        this.description = description;
    }

    public void retirer() {
        this.active = false;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrixParJour() {
        return prixParJour;
    }

    public void setPrixParJour(BigDecimal prixParJour) {

        if (prixParJour == null
                || prixParJour.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Le prix par jour doit être strictement positif."
            );
        }

        this.prixParJour = prixParJour;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Proprietaire getProprietaire() {
        return proprietaire;
    }

    public void setProprietaire(Proprietaire proprietaire) {
        this.proprietaire = proprietaire;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }
}