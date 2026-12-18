package cl.duoc.lukitas.dao;

import cl.duoc.lukitas.model.Compra;


public interface VentaDAO {

    int registrarVenta(Compra compra) throws PersistenciaException;

    boolean tieneVentas(String codigoCamiseta) throws PersistenciaException;
}
