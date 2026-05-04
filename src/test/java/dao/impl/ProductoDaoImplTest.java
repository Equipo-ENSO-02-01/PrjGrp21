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
import static org.mockito.Mockito.verify;

public class ProductoDaoImplTest {
    @Mock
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

        verify(productoDao).registrarProducto(p);
    }
}
