package modelo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StockTest {

    private Maquina m1;
    private Producto p1;

    @BeforeEach
    void setUp() {

        m1 = new Maquina(1, "M1", 0, 0);
        p1 = new Producto(1, "Agua");
    }


    @Test
    void deberiaLanzarExcepcionSiUnidadesSonNegativas() {

        Stock stock = new Stock(m1, p1, 10, 20);

        assertThrows(IllegalArgumentException.class, () -> {
            stock.vender(-1);
        });
    }

    @Test
    void deberiaLanzarExcepcionSiUnidadesSonCero() {

        Stock stock = new Stock(m1, p1, 10, 20);

        assertThrows(IllegalArgumentException.class, () -> {
            stock.vender(0);
        });
    }


    @Test
    void deberiaLanzarExcepcionSiUnidadesSuperanLimite() {

        Stock stock = new Stock(m1, p1, 10, 20);

        assertThrows(IllegalArgumentException.class, () -> {
            stock.vender(1000000000);
        });
    }


    @Test
    void deberiaLanzarExcepcionSiNoHayStockSuficiente() {

        Stock stock = new Stock(m1, p1, 5, 20);

        assertThrows(IllegalStateException.class, () -> {
            stock.vender(10);
        });
    }


    @Test
    void deberiaReducirCantidadTrasVentaCorrecta() {

        Stock stock = new Stock(m1, p1, 10, 20);

        stock.vender(3);

        assertEquals(7, stock.getCantidad());
    }
    
    @Test
    void testVender_CantidadLimiteNegativo() {
        Stock stock = new Stock(m1, p1, 10, 20);
        
        assertThrows(IllegalArgumentException.class, () -> {
            stock.vender(-1);
        });
    }

    @Test
    void testVender_CantidadLimiteCero() {
        Stock stock = new Stock(m1, p1, 10, 20);
        
        assertThrows(IllegalArgumentException.class, () -> {
            stock.vender(0);
        });
    }

    @Test
    void testVender_CantidadLimiteMinimoValido() {
        Stock stock = new Stock(m1, p1, 10, 20);
        
        stock.vender(1);
        
        assertEquals(9, stock.getCantidad());
    }

    @Test
    void testVender_CantidadLimiteStockDisponible() {
        Stock stock = new Stock(m1, p1, 10, 20);
        
        stock.vender(10);
        
        assertEquals(0, stock.getCantidad());
    }

    @Test
    void testVender_CantidadLimiteStockExcedido() {
        Stock stock = new Stock(m1, p1, 10, 20);
        
        assertThrows(IllegalStateException.class, () -> {
            stock.vender(11);
        });
    }

    @Test
    void testVender_CantidadLimiteSuperior() {
        Stock stock = new Stock(m1, p1, 999999999, 999999999);
        
        stock.vender(999999999);
        
        assertEquals(0, stock.getCantidad());
    }

    @Test
    void testVender_CantidadLimiteSuperiorExcedido() {
        Stock stock = new Stock(m1, p1, 999999999, 999999999);
        
        assertThrows(IllegalArgumentException.class, () -> {
            stock.vender(1000000000);
        });
    }
    
    @Test
    void testReponer_StockParcial_AumentaHastaCapacidadMaxima() {
        Stock stock = new Stock(m1, p1, 5, 20);
        
        stock.reponer();
        
        assertEquals(20, stock.getCantidad());
    }

    @Test
    void testReponer_StockVacio_AumentaHastaCapacidadMaxima() {
        Stock stock = new Stock(m1, p1, 0, 20);
        
        stock.reponer();
        
        assertEquals(20, stock.getCantidad());
    }

    @Test
    void testReponer_StockLleno_SeMantieneEnCapacidadMaxima() {
        Stock stock = new Stock(m1, p1, 20, 20);
        
        stock.reponer();
        
        assertEquals(20, stock.getCantidad());
    }
}