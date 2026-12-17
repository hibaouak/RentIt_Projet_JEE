package ma.emsi.rentit.util;

import jakarta.persistence.EntityManager;

public class TestJPA {

    public static void main(String[] args) {

        try (EntityManager em = JPAUtil.getEntityManager()) {

            System.out.println("Connexion JPA réussie !");

            String[] entites = {
                    "Utilisateur",
                    "Locataire",
                    "Proprietaire",
                    "Annonce",
                    "Reservation",
                    "Caution",
                    "Avis",
                    "Litige"
            };

            for (String entite : entites) {

                Long nombre = em.createQuery(
                        "SELECT COUNT(e) FROM " + entite + " e",
                        Long.class
                ).getSingleResult();

                System.out.println(
                        entite + " : " + nombre
                );
            }

            System.out.println(
                    "Toutes les requêtes JPA ont réussi !"
            );

        } catch (Exception e) {

            System.err.println("Erreur JPA : " + e.getMessage());

            e.printStackTrace();

        } finally {

            JPAUtil.fermer();
        }
    }
}