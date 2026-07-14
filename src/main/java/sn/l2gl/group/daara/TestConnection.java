package sn.l2gl.group.daara;



import java.sql.*;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class TestConnection {

    public static void main(String[] args) {

        // 1. Charger la configuration depuis hibernate.cfg.xml
        Configuration configuration = new Configuration();
        configuration.configure("hibernate.cfg.xml");

        // 2. Construire la SessionFactory (connexion à la BD + création des tables)
        SessionFactory sessionFactory = configuration.buildSessionFactory();

        System.out.println("✅ SessionFactory créée avec succès !");
        System.out.println("✅ Connexion à la base de données établie !");

        // 3. Ouvrir une session pour tester
        Session session = sessionFactory.openSession();

        if (session.isConnected()) {
            System.out.println("✅ Session ouverte et connectée !");
        }

        // 4. Fermer proprement
        session.close();
        sessionFactory.close();

        System.out.println("🔒 Session et SessionFactory fermées.");
    }
}