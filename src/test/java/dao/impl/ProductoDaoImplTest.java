package dao.impl;

import dao.MaquinaDao;



import dao.ProductoDao;
import modelo.Maquina;
import modelo.Producto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

public class ProductoDaoImplTest {
    private ProductoDao productoDao;
    private Producto p;

    @BeforeEach
    void setUp() {
        productoDao = new ProductoDaoImpl();
        p = new Producto(10, "Agua");
    }

    @Test
    void registrarProducto_casoNormal_apareceEnLista() {
        productoDao.registrarProducto(p);

        List<Producto> lista = productoDao.listarProductos();
        assertTrue(lista.contains(p));
    }
    
    @Test
    void deberiaDevolverListaVaciaSiNoHayProductos() {

        List<Producto> resultado = productoDao.listarProductos();

        assertNotNull(resultado);
        assertEquals(0, resultado.size());
    }

    @Test
    void deberiaDevolverTodosLosProductosRegistrados() {

        productoDao.registrarProducto(new Producto(1, "Agua"));
        productoDao.registrarProducto(new Producto(2, "Refresco"));
        productoDao.registrarProducto(new Producto(3, "Zumo"));

        List<Producto> resultado = productoDao.listarProductos();

        assertEquals(3, resultado.size());
        assertTrue(resultado.stream().anyMatch(p -> p.getId() == 1));
        assertTrue(resultado.stream().anyMatch(p -> p.getId() == 2));
        assertTrue(resultado.stream().anyMatch(p -> p.getId() == 3));
    }
    
    @Test
    void deberiaEliminarProductoSiExiste() {

        Producto p1 = new Producto(1, "Agua");
        Producto p2 = new Producto(2, "Refresco");

        productoDao.registrarProducto(p1);
        productoDao.registrarProducto(p2);

        productoDao.eliminarProducto(1);

        List<Producto> resultado = productoDao.listarProductos();

        assertEquals(1, resultado.size());
        assertEquals(2, resultado.get(0).getId());
    }

    @Test
    void noDeberiaCambiarListaSiProductoNoExiste() {

        Producto p1 = new Producto(1, "Agua");

        productoDao.registrarProducto(p1);

        productoDao.eliminarProducto(99);

        List<Producto> resultado = productoDao.listarProductos();

        assertEquals(1, resultado.size());
        assertEquals(1, resultado.get(0).getId());
    }

    @Test
    void noDeberiaFallarSiListaEstaVacia() {

        productoDao.eliminarProducto(1);

        List<Producto> resultado = productoDao.listarProductos();

        assertTrue(resultado.isEmpty());
    }
}
