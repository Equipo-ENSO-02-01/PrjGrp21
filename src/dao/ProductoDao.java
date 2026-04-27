package dao;

import modelo.Producto;

public interface ProductoDao {
    /**
     * Registra un nuevo producto en el sistema.
     * @param producto
     */
    void registrarProducto(Producto producto);
}