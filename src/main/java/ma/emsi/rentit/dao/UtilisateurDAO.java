package ma.emsi.rentit.dao;

import jakarta.persistence.LockModeType;
import ma.emsi.rentit.metier.Utilisateur;

import java.sql.SQLException;

public class UtilisateurDAO extends JpaDAO {

    public void ajouter(Utilisateur utilisateur)
            throws SQLException {

        transaction(em -> {

            em.persist(utilisateur);

            return null;
        });
    }

    public Utilisateur trouverParId(Long id)
            throws SQLException {

        return lire(em ->
                em.find(Utilisateur.class, id)
        );
    }

    public Utilisateur trouverParEmail(String email)
            throws SQLException {

        return lire(em -> em.createQuery(
                        "SELECT u FROM Utilisateur u "
                                + "WHERE u.email = :email",
                        Utilisateur.class
                )
                .setParameter("email", email)
                .getResultStream()
                .findFirst()
                .orElse(null));
    }

    public boolean modifierProfil(Long id,
                                  String nom,
                                  String email)
            throws SQLException {

        return transaction(em -> {

            Utilisateur utilisateur = em.find(
                    Utilisateur.class,
                    id,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (utilisateur == null) {
                return false;
            }

            utilisateur.modifierProfil(nom, email);

            return true;
        });
    }

    public boolean supprimer(Long id)
            throws SQLException {

        return transaction(em -> {

            Utilisateur utilisateur =
                    em.find(Utilisateur.class, id);

            if (utilisateur == null) {
                return false;
            }

            em.remove(utilisateur);

            return true;
        });
    }
}