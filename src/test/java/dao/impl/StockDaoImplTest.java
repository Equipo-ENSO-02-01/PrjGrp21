package dao.impl;

import modelo.Maquina;
import modelo.Producto;
import modelo.Stock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StockDaoImplTest {

    private StockDaoImpl dao;

    private Maquina m1;
    private Maquina m2;
    private Producto p;

    @BeforeEach
    void setUp() {
        dao = new StockDaoImpl();

        m1 = new Maquina(1, "M1", 0.0, 0.0);
        m2 = new Maquina(2, "M2", 0.0, 0.0);
        p = new Producto(1, "Agua");
    }

    @Test
    void deberiaDevolverVariosStocksDeUnaMaquina() {

        dao.nuevoStock(new Stock(m1, p, 5, 10));
        dao.nuevoStock(new Stock(m1, p, 3, 10));
        dao.nuevoStock(new Stock(m2, p, 8, 10));

        List<Stock> resultado = dao.listarStockMaquina(1);

        assertEquals(2, resultado.size());
    }

    @Test
    void deberiaDevolverListaVaciaSiNoHayCoincidencias() {

        dao.nuevoStock(new Stock(m2, p, 5, 10));

        List<Stock> resultado = dao.listarStockMaquina(1);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deberiaDevolverListaVaciaSiNoHayDatos() {

        List<Stock> resultado = dao.listarStockMaquina(1);

        assertTrue(resultado.isEmpty());
    }
    
}