package ma.emsi.rentit.dao;

import jakarta.persistence.*;
import ma.emsi.rentit.util.JPAUtil;

import java.sql.SQLException;
import java.util.function.Function;

public abstract class JpaDAO {

    protected <T> T lire(Function<EntityManager, T> operation)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return operation.apply(em);

        } catch (PersistenceException e) {
            throw convertirException(e);

        } finally {
            em.close();
        }
    }

    protected <T> T transaction(
            Function<EntityManager, T> operation)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {

            tx.begin();

            T resultat = operation.apply(em);

            tx.commit();

            return resultat;

        } catch (RuntimeException e) {

            if (tx.isActive()) {
                tx.rollback();
            }

            if (e instanceof PersistenceException pe) {
                throw convertirException(pe);
            }

            throw e;

        } finally {
            em.close();
        }
    }

    private SQLException convertirException(
            PersistenceException e) {

        Throwable cause = e;

        while (cause != null) {

            if (cause instanceof SQLException sql) {
                return sql;
            }

            cause = cause.getCause();
        }

        return new SQLException(
                "Erreur de persistance JPA.", e
        );
    }
}