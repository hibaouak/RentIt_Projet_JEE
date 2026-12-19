package ma.emsi.rentit.metier;

import jakarta.persistence.Entity;
import jakarta.persistence.DiscriminatorValue;

@Entity
@DiscriminatorValue("ADMIN")
public class Administrateur extends Utilisateur {

    public Administrateur() {

        super(Role.ADMIN);

    }

    public Administrateur(Long id,
                          String nom,
                          String email,
                          String motDePasseHash) {

        super(
                id,
                nom,
                email,
                motDePasseHash,
                Role.ADMIN
        );
    }
}