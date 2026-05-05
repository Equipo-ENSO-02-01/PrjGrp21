package dao.impl;

import dao.ProductoDao;
import modelo.Producto;

import java.util.ArrayList;
import java.util.List;

public class ProductoDaoImpl implements ProductoDao {
    private final List<Producto> lista = new ArrayList<>();

    @Override
    public void registrarProducto(Producto producto) {
        lista.add(producto);
    }
    
    @Override
    public List<Producto> listarProductos() {
        return lista;
    }
    
     @Override
     public void eliminarProducto(int id) {
        lista.removeIf(p -> p.getId() == id);
     }
}