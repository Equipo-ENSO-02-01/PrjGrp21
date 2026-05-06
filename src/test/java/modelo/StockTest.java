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
}