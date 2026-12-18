package cl.duoc.lukitas.conexion;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String ALIAS_TNS = "tienda_medium";
    private static final String USUARIO = "ADMIN";
    private static final String CLAVE = "j.figueroa12JF";
    private static final String URL = "jdbc:oracle:thin:@" + ALIAS_TNS;

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        System.setProperty("oracle.net.tns_admin", Path.of("wallet").toAbsolutePath().toString());
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}