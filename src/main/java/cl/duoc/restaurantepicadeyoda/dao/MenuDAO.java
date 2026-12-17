package cl.duoc.restaurantepicadeyoda.dao;

import cl.duoc.restaurantepicadeyoda.modelo.Menu;
import java.util.List;

public interface MenuDAO {

    List<Menu> obtenerTodos() throws PersistenciaException;

    void insertar(Menu menu) throws PersistenciaException;

    void actualizar(Menu menu) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}