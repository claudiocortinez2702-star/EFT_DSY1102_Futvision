package cl.duoc.futvision.dao;

import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionOracle {
    private static final String URL = "jdbc:oracle:thin:@basedatospoo_low";
    private static final String USER = "ADMIN";
    private static final String PASS = "Gaspar.120919";

    static {
        String walletPath = Paths.get("Wallet_BaseDatosPOO").toAbsolutePath().toString();
        System.setProperty("oracle.net.tns_admin", walletPath);
    }

    public static Connection getConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}