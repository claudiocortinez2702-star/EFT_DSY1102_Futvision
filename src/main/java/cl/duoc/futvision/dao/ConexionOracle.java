package cl.duoc.futvision.dao;

import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionOracle {
    private static final String WALLET_PATH = Paths.get("Wallet_BaseDatosPOO").toAbsolutePath().toString();
    private static final String URL = "jdbc:oracle:thin:@basedatospoo_low?TNS_ADMIN=" + WALLET_PATH;
    private static final String USER = "ADMIN";
    private static final String PASS = "Gaspar.120919";

    public static Connection getConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}