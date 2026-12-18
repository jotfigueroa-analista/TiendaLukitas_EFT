package cl.duoc.lukitas.dao;

import cl.duoc.lukitas.conexion.ConexionBD;
import cl.duoc.lukitas.model.CamisetaLigaMayor;
import cl.duoc.lukitas.model.CamisetaLigaMenor;
import cl.duoc.lukitas.model.Camisetas;
import cl.duoc.lukitas.model.EquipoLocal;
import cl.duoc.lukitas.model.Talla;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;


public class CamisetaDAOImpl implements CamisetaDAO {

    private static final String SELECT_BASE =
            "SELECT codigo, id_tipo, equipo, talla, precio, stock, categoria, temporada, es_visita FROM camiseta";

    private static final String SQL_INSERTAR =
            "INSERT INTO camiseta (codigo, id_tipo, equipo, talla, precio, stock, categoria, temporada, es_visita) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE camiseta SET id_tipo = ?, equipo = ?, talla = ?, precio = ?, stock = ?, "
            + "categoria = ?, temporada = ?, es_visita = ? WHERE codigo = ?";

    private static final String SQL_ELIMINAR = "DELETE FROM camiseta WHERE codigo = ?";

    @Override
    public List<Camisetas> obtenerTodos() throws PersistenciaException {
        List<Camisetas> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + " ORDER BY codigo");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(CamisetaMapper.desdeResultSet(rs));
            }
            return lista;
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al obtener las camisetas", ex);
        }
    }

    @Override
    public Camisetas buscarPorCodigo(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + " WHERE codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? CamisetaMapper.desdeResultSet(rs) : null;
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al buscar la camiseta", ex);
        }
    }

    @Override
    public void insertar(Camisetas c) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            int i = 1;
            ps.setString(i++, c.getCodigo());
            i = asignarDatos(ps, i, c);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw traducir(ex, "Error al insertar la camiseta");
        }
    }

    @Override
    public void actualizar(Camisetas c) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            int i = asignarDatos(ps, 1, c);
            ps.setString(i, c.getCodigo());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe la camiseta " + c.getCodigo() + ".");
            }
        } catch (SQLException ex) {
            throw traducir(ex, "Error al actualizar la camiseta");
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw traducir(ex, "Error al eliminar la camiseta");
        }
    }

    @Override
    public List<Camisetas> filtrar(Integer idTipo, Talla talla, String equipo, boolean soloDisponibles)
            throws PersistenciaException {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append(" WHERE 1 = 1");
        List<Object> parametros = new ArrayList<>();
        if (idTipo != null) {
            sql.append(" AND id_tipo = ?");
            parametros.add(idTipo);
        }
        if (talla != null) {
            sql.append(" AND talla = ?");
            parametros.add(talla.name());
        }
        if (equipo != null && !equipo.trim().isEmpty()) {
            sql.append(" AND UPPER(equipo) LIKE ?");
            parametros.add("%" + equipo.trim().toUpperCase() + "%");
        }
        if (soloDisponibles) {
            sql.append(" AND stock > ?");
            parametros.add(Camisetas.STOCK_MINIMO_VENTA);
        }
        sql.append(" ORDER BY codigo");

        List<Camisetas> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(CamisetaMapper.desdeResultSet(rs));
                }
            }
            return lista;
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al filtrar las camisetas", ex);
        }
    }

    private int asignarDatos(PreparedStatement ps, int i, Camisetas c) throws SQLException {
        ps.setInt(i++, c.getIdTipo());
        ps.setString(i++, c.getEquipo());
        ps.setString(i++, c.getTalla().name());
        ps.setDouble(i++, c.getPrecio());
        ps.setInt(i++, c.getStock());
        String categoria = null;
        Integer temporada = null;
        Integer esVisita = null;
        if (c instanceof CamisetaLigaMenor menor) {
            categoria = menor.getCategoria();
        } else if (c instanceof CamisetaLigaMayor mayor) {
            temporada = mayor.getTemporada();
        } else if (c instanceof EquipoLocal local) {
            esVisita = local.isEsVisita() ? 1 : 0;
        }
        ps.setObject(i++, categoria, Types.VARCHAR);
        ps.setObject(i++, temporada, Types.INTEGER);
        ps.setObject(i++, esVisita, Types.INTEGER);
        return i;
    }

    private PersistenciaException traducir(SQLException ex, String mensaje) {
        if (ex.getErrorCode() == 1) {
            return new PersistenciaException("Ya existe una camiseta con ese código.", ex);
        }
        if (ex.getErrorCode() == 2292) {
            return new PersistenciaException("No se puede eliminar: tiene ventas asociadas.", ex);
        }
        return new PersistenciaException(mensaje, ex);
    }
}
