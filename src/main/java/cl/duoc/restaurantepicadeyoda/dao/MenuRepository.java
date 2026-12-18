package cl.duoc.restaurantepicadeyoda.dao;

import cl.duoc.restaurantepicadeyoda.modelo.Menu;
import java.util.List;

public class MenuRepository {

    private final MenuDAO dao;

    public MenuRepository(MenuDAO dao) {
        if (dao == null) {
            throw new IllegalArgumentException("El DAO no puede ser nulo.");
        }
        this.dao = dao;
    }

    public List<Menu> obtenerTodos() throws PersistenciaException {
        return dao.obtenerTodos();
    }

    public void insertar(Menu menu) throws PersistenciaException {
        dao.insertar(menu);
    }

    public void actualizar(Menu menu) throws PersistenciaException {
        dao.actualizar(menu);
    }

    public void eliminar(int id) throws PersistenciaException {
        dao.eliminar(id);
    }
}