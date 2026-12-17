package ma.emsi.rentit.util;

import java.sql.Connection;
import java.sql.SQLException;

public class TestConnexion {

    public static void main(String[] args) {

        try (Connection connexion = ConnexionBD.getConnection()) {

            System.out.println("Connexion réussie !");
            System.out.println("Base : " + connexion.getCatalog());

        } catch (SQLException e) {

            System.err.println("Échec de la connexion.");
            System.err.println(e.getMessage());
        }
    }
}