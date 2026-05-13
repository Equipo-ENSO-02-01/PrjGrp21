package servicio;

import modelo.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SistemaExpendedorasTest {

    private SistemaExpendedoras sistema;

    @BeforeEach
    void setUp() {
        SistemaExpendedoras.resetInstancia();
        sistema = SistemaExpendedoras.getInstance();
    }

    @Test
    void integracion_flujoCompleto() {
        Maquina m1 = new Maquina(1, "Cafetería Planta 1", 42.2371, -8.7232);
        Maquina m2 = new Maquina(2, "Recepción", 42.2400, -8.7100);
        sistema.registrarMaquina(m1);
        sistema.registrarMaquina(m2);

        assertEquals(2, sistema.listarMaquinas().size());
        assertTrue(sistema.listarMaquinas().contains(m1));
        assertTrue(sistema.listarMaquinas().contains(m2));

        Producto p1 = new Producto(1, "Coca-Cola");
        Producto p2 = new Producto(2, "Agua");
        Producto p3 = new Producto(3, "Café");
        sistema.registrarProducto(p1);
        sistema.registrarProducto(p2);
        sistema.registrarProducto(p3);

        assertEquals(3, sistema.listarProductos().size());

        sistema.registrarStock(new Stock(m1, p1, 10, 20));
        sistema.registrarStock(new Stock(m1, p2, 15, 15));
        sistema.registrarStock(new Stock(m1, p3, 8, 10));
        sistema.registrarStock(new Stock(m2, p1, 5, 20));

        assertEquals(3, sistema.obtenerInventario(1).size());
        assertEquals(1, sistema.obtenerInventario(2).size());

        sistema.registrarVenta(1, 1, 4); // vender 4 Coca-Colas en m1
        sistema.registrarVenta(1, 1, 3); // vender 3 Coca-Colas más en m1
        sistema.registrarVenta(1, 3, 7); // vender 7 Cafés en m1
        sistema.registrarVenta(2, 1, 1); // vender 1 Coca-Cola en m2

        List<Stock> inventarioM1 = sistema.obtenerInventario(1);
        for (Stock s : inventarioM1) {
            if (s.getProducto().getId() == 1) {
                assertEquals(3, s.getCantidad());
            }
            if (s.getProducto().getId() == 3) {
                assertEquals(1, s.getCantidad());
            }
            if (s.getProducto().getId() == 2) {
                assertEquals(15, s.getCantidad());
            }
        }

        List<Stock> inventarioM2 = sistema.obtenerInventario(2);
        for (Stock s : inventarioM2) {
            if (s.getProducto().getId() == 1) {
                assertEquals(4, s.getCantidad());
            }
        }

        List<Stock> reposicionM1 = sistema.detectarReposicion(1);
        assertFalse(reposicionM1.isEmpty());

        for (Stock s : reposicionM1) {
            assertNotNull(sistema.fechaLimiteReposicion(s));
            assertTrue(sistema.necesitaReposicion(s));
        }

        sistema.reponerMaquina(1);

        List<Stock> inventarioM1TrasMaquina = sistema.obtenerInventario(1);
        for (Stock s : inventarioM1TrasMaquina) {
            if (sistema.necesitaReposicion(s)) {
                assertEquals(s.getCapacidadMaxima(), s.getCantidad());
            }
        }

        assertThrows(IllegalStateException.class,
            () -> sistema.registrarVenta(1, 1, 9999));

        assertThrows(java.util.NoSuchElementException.class,
            () -> sistema.obtenerInventario(99));

        assertThrows(IllegalArgumentException.class,
            () -> new Stock(m1, p1, -1, 10));
    }
}