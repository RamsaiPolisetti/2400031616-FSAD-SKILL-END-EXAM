package com.klef.fsad.exam;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

import java.util.Date;
import java.util.List;

public class ClientDemo {

    public static void main(String[] args) {

        // Build SessionFactory from hibernate.cfg.xml
        SessionFactory factory = new Configuration()
                .configure("hibernate.cfg.xml")
                .addAnnotatedClass(Movie.class)
                .buildSessionFactory();

        Session session = factory.openSession();
        Transaction tx = null;

        try {
            // -------------------------------------------------------
            // I. INSERT RECORDS using Persistent Object
            // -------------------------------------------------------
            tx = session.beginTransaction();

            Movie m1 = new Movie("Interstellar", new Date(), "Released", "Sci-Fi", "Christopher Nolan", 8.6);
            Movie m2 = new Movie("The Dark Knight", new Date(), "Released", "Action", "Christopher Nolan", 9.0);
            Movie m3 = new Movie("Inception", new Date(), "Released", "Sci-Fi", "Christopher Nolan", 8.8);

            session.save(m1);
            session.save(m2);
            session.save(m3);

            tx.commit();
            System.out.println("Records inserted successfully.");

            // -------------------------------------------------------
            // II. UPDATE Name and Status using HQL with Positional Parameters
            // -------------------------------------------------------
            tx = session.beginTransaction();

            // Update Name using positional parameter (?) based on ID
            String updateNameHQL = "UPDATE Movie SET name = ?1 WHERE id = ?2";
            Query<?> updateNameQuery = session.createQuery(updateNameHQL);
            updateNameQuery.setParameter(1, "Interstellar - Remastered");
            updateNameQuery.setParameter(2, m1.getId());
            int rowsUpdatedName = updateNameQuery.executeUpdate();
            System.out.println("Rows updated (Name): " + rowsUpdatedName);

            // Update Status using positional parameter (?) based on ID
            String updateStatusHQL = "UPDATE Movie SET status = ?1 WHERE id = ?2";
            Query<?> updateStatusQuery = session.createQuery(updateStatusHQL);
            updateStatusQuery.setParameter(1, "Re-Released");
            updateStatusQuery.setParameter(2, m1.getId());
            int rowsUpdatedStatus = updateStatusQuery.executeUpdate();
            System.out.println("Rows updated (Status): " + rowsUpdatedStatus);

            tx.commit();
            System.out.println("Records updated successfully.");

            // -------------------------------------------------------
            // SELECT ALL and Display Results
            // -------------------------------------------------------
            String selectHQL = "FROM Movie";
            Query<Movie> selectQuery = session.createQuery(selectHQL, Movie.class);
            List<Movie> movies = selectQuery.getResultList();

            System.out.println("\n--- All Movies ---");
            for (Movie m : movies) {
                System.out.println(m);
            }

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
            factory.close();
        }
    }
}
