package cl.duoc.lukitas.dao;

import cl.duoc.lukitas.conexion.ConexionBD;
import cl.duoc.lukitas.model.Compra;
import cl.duoc.lukitas.model.ItemCompra;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


public class VentaDAOImpl implements VentaDAO {

    private static final String SQL_VENTA =
            "INSERT INTO venta (subtotal, porcentaje_descuento, descuento, total) VALUES (?, ?, ?, ?)";

    private static final String SQL_DETALLE =
            "INSERT INTO detalle_venta (id_venta, codigo_camiseta, cantidad, precio_unitario) VALUES (?, ?, ?, ?)";

    private static final String SQL_DESCONTAR_STOCK =
            "UPDATE camiseta SET stock = stock - ? WHERE codigo = ? AND stock > 1 AND stock >= ?";

    private static final String SQL_TIENE_VENTAS =
            "SELECT COUNT(*) FROM detalle_venta WHERE codigo_camiseta = ?";

    @Override
    public int registrarVenta(Compra compra) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try {
                int idVenta = insertarVenta(con, compra);
                try (PreparedStatement psDetalle = con.prepareStatement(SQL_DETALLE);
                     PreparedStatement psStock = con.prepareStatement(SQL_DESCONTAR_STOCK)) {
                    for (ItemCompra item : compra.getItems()) {
                        psStock.setInt(1, item.getCantidad());
                        psStock.setString(2, item.getCamiseta().getCodigo());
                        psStock.setInt(3, item.getCantidad());
                        if (psStock.executeUpdate() == 0) {
                            con.rollback();
                            throw new PersistenciaException("Stock insuficiente para " + item.getCamiseta().getCodigo() + ".");
                        }
                        psDetalle.setInt(1, idVenta);
                        psDetalle.setString(2, item.getCamiseta().getCodigo());
                        psDetalle.setInt(3, item.getCantidad());
                        psDetalle.setDouble(4, item.getCamiseta().getPrecio());
                        psDetalle.executeUpdate();
                    }
                }
                con.commit();
                return idVenta;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al registrar la venta", ex);
        }
    }

    private int insertarVenta(Connection con, Compra compra) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_VENTA, new String[] {"id"})) {
            ps.setDouble(1, compra.calcularSubtotal());
            ps.setDouble(2, compra.calcularPorcentajeDescuento());
            ps.setDouble(3, compra.calcularDescuento());
            ps.setDouble(4, compra.calcularTotal());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("No se obtuvo el número de la venta.");
    }

    @Override
    public boolean tieneVentas(String codigoCamiseta) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_TIENE_VENTAS)) {
            ps.setString(1, codigoCamiseta);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al consultar las ventas de la camiseta", ex);
        }
    }
}
