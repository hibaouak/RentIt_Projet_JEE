package ma.emsi.rentit.dao;

import jakarta.persistence.*;
import jakarta.persistence.criteria.*;

import ma.emsi.rentit.metier.*;

import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class AnnonceDAO extends JpaDAO {

    // CREATE
    public void ajouter(Annonce annonce)
            throws SQLException {

        transaction(em -> {

            Proprietaire proprietaire = em.find(
                    Proprietaire.class,
                    annonce.getProprietaire().getId()
            );

            if (proprietaire == null) {
                throw new IllegalArgumentException(
                        "Propriétaire introuvable."
                );
            }

            annonce.setProprietaire(proprietaire);

            em.persist(annonce);

            return null;
        });
    }

    // READ
    public Annonce trouverParId(Long id)
            throws SQLException {

        return lire(em ->
                em.find(Annonce.class, id)
        );
    }

    public List<Annonce> listerActives()
            throws SQLException {

        return lire(em -> em.createQuery(
                "SELECT a FROM Annonce a "
                        + "WHERE a.active = true "
                        + "ORDER BY a.id DESC",
                Annonce.class
        ).getResultList());
    }

    public List<Annonce> listerParProprietaire(
            Long proprietaireId)
            throws SQLException {

        return lire(em -> em.createQuery(
                        "SELECT a FROM Annonce a "
                                + "WHERE a.proprietaire.id = :id "
                                + "ORDER BY a.id DESC",
                        Annonce.class
                )
                .setParameter("id", proprietaireId)
                .getResultList());
    }

    // UPDATE
    public void modifier(Annonce annonce)
            throws SQLException {

        transaction(em -> {

            Annonce existante = em.find(
                    Annonce.class,
                    annonce.getId(),
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (existante == null
                    || !existante.getProprietaire().getId()
                    .equals(annonce.getProprietaire().getId())) {

                throw new IllegalArgumentException(
                        "Annonce introuvable ou accès interdit."
                );
            }

            existante.modifier(
                    annonce.getTitre(),
                    annonce.getDescription(),
                    annonce.getPrixParJour()
            );
            existante.setPhoto(annonce.getPhoto());

            return null;
        });
    }

    // Désactivation
    public void retirer(Long annonceId,
                        Long proprietaireId)
            throws SQLException {

        transaction(em -> {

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

            annonce.retirer();

            return null;
        });
    }

    // Recherche et filtrage avec Criteria API
    public List<Annonce> rechercher(
            String motCle,
            BigDecimal prixMin,
            BigDecimal prixMax,
            String tri)
            throws SQLException {

        return lire(em -> {

            CriteriaBuilder cb =
                    em.getCriteriaBuilder();

            CriteriaQuery<Annonce> cq =
                    cb.createQuery(Annonce.class);

            Root<Annonce> annonce =
                    cq.from(Annonce.class);

            List<Predicate> conditions =
                    new ArrayList<>();

            conditions.add(
                    cb.isTrue(annonce.get("active"))
            );

            if (motCle != null && !motCle.isBlank()) {

                String recherche =
                        "%" + motCle.trim().toLowerCase(
                                java.util.Locale.ROOT
                        ) + "%";

                conditions.add(cb.or(

                        cb.like(
                                cb.lower(annonce.<String>get("titre")),
                                recherche
                        ),

                        cb.like(
                                cb.lower(annonce.<String>get("description")),
                                recherche
                        )
                ));
            }

            if (prixMin != null) {

                conditions.add(
                        cb.greaterThanOrEqualTo(
                                annonce.<BigDecimal>get("prixParJour"),
                                prixMin
                        )
                );
            }

            if (prixMax != null) {

                conditions.add(
                        cb.lessThanOrEqualTo(
                                annonce.<BigDecimal>get("prixParJour"),
                                prixMax
                        )
                );
            }

            cq.select(annonce);

            cq.where(
                    conditions.toArray(new Predicate[0])
            );

            if ("asc".equals(tri)) {

                cq.orderBy(
                        cb.asc(annonce.get("prixParJour")),
                        cb.desc(annonce.get("id"))
                );

            } else if ("desc".equals(tri)) {

                cq.orderBy(
                        cb.desc(annonce.get("prixParJour")),
                        cb.desc(annonce.get("id"))
                );

            } else {

                cq.orderBy(
                        cb.desc(annonce.get("id"))
                );
            }

            return em.createQuery(cq).getResultList();
        });
    }
}