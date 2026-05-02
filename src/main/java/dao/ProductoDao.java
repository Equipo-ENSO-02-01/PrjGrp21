package dao;

import modelo.Producto;
import java.util.List;

public interface ProductoDao {
    /**
     * Registra un nuevo producto en el sistema.
     * @param producto
     */
    void registrarProducto(Producto producto);
    
    /**
     * Lista todos los productos registrados en el sistema.
     * @return Lista de productos. Si no hay productos registrados, devuelve una lista vacía.
     */
    List<Producto> listarProductos();
}