package ma.emsi.rentit.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnexionBD {

    private static final String URL =
            "jdbc:mysql://localhost:3306/rentit";

    private static final String UTILISATEUR = "root";
    private static final String MOT_DE_PASSE = "";

    private ConnexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                URL,
                UTILISATEUR,
                MOT_DE_PASSE
        );
    }
}