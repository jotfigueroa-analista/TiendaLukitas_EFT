package cl.duoc.lukitas.dao;

import cl.duoc.lukitas.model.Camisetas;
import cl.duoc.lukitas.model.Talla;
import java.util.List;


public interface CamisetaDAO {

    List<Camisetas> obtenerTodos() throws PersistenciaException;

    Camisetas buscarPorCodigo(String codigo) throws PersistenciaException;

    void insertar(Camisetas c) throws PersistenciaException;

    void actualizar(Camisetas c) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;

    List<Camisetas> filtrar(Integer idTipo, Talla talla, String equipo, boolean soloDisponibles) throws PersistenciaException;
}
