package servicio;

import dao.MaquinaDao;
import dao.ProductoDao;
import modelo.*;

public class Gestor {

    private final MaquinaDao maquinaDao;
    private final ProductoDao productoDao;

    public Gestor(MaquinaDao maquinaDao, ProductoDao productoDao) {
        this.maquinaDao = maquinaDao;
        this.productoDao = productoDao;
    }

    // ---Máquinas---

    public void registrarMaquina(Maquina maquina) {
        maquinaDao.registrarMaquina(maquina);
    }
    public List<Maquina> listarMaquinas() {
        return maquinaDao.listarMaquinas();
    }

    // ---Productos---

    public void registrarProducto(Producto producto) {
        productoDao.registrarProducto(producto);
    }
    
    
    @Override
    public List<Producto> listarProductos() {
        return lista;
    }
   
}