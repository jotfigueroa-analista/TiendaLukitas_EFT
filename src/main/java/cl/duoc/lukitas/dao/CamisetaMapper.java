package cl.duoc.lukitas.dao;

import cl.duoc.lukitas.model.CamisetaLigaMayor;
import cl.duoc.lukitas.model.CamisetaLigaMenor;
import cl.duoc.lukitas.model.Camisetas;
import cl.duoc.lukitas.model.EquipoLocal;
import cl.duoc.lukitas.model.Talla;
import java.sql.ResultSet;
import java.sql.SQLException;


public final class CamisetaMapper {

    private CamisetaMapper() {
    }

    public static Camisetas desdeResultSet(ResultSet rs) throws SQLException {
        int idTipo = rs.getInt("id_tipo");
        String codigo = rs.getString("codigo");
        String equipo = rs.getString("equipo");
        Talla talla = Talla.desdeCodigo(rs.getString("talla"));
        double precio = rs.getDouble("precio");
        int stock = rs.getInt("stock");
        switch (idTipo) {
            case CamisetaLigaMenor.ID_TIPO:
                return new CamisetaLigaMenor(codigo, equipo, talla, precio, stock, rs.getString("categoria"));
            case CamisetaLigaMayor.ID_TIPO:
                return new CamisetaLigaMayor(codigo, equipo, talla, precio, stock, rs.getInt("temporada"));
            case EquipoLocal.ID_TIPO:
                return new EquipoLocal(codigo, equipo, talla, precio, stock, rs.getInt("es_visita") == 1);
            default:
                throw new SQLException("Tipo de camiseta desconocido: " + idTipo);
        }
    }
}
