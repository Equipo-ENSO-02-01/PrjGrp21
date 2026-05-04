package servicio;

import dao.MaquinaDao;
import dao.StockDao;
import dao.ProductoDao;
import dao.HistorialDao;
import modelo.Maquina;
import modelo.Stock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestorTest {

    @Mock
    private StockDao stockDao;

    @Mock
    private MaquinaDao maquinaDao;

    @Mock
    private ProductoDao productoDao;

    @Mock
    private HistorialDao historialDao;

    private Gestor gestor;

    @BeforeEach
    void setUp() {
        gestor = new Gestor(stockDao, maquinaDao, productoDao, historialDao);
    }

    @Test
    void deberiaDevolverInventarioSiMaquinaExiste() {

        Maquina m = new Maquina(1, "M1", 0.0, 0.0);
        List<Stock> lista = new ArrayList<>();

        when(maquinaDao.encontrarMaquinaPorID(1))
                .thenReturn(Optional.of(m));

        when(stockDao.listarStockMaquina(1))
                .thenReturn(lista);

        List<Stock> resultado = gestor.obtenerInventario(1);

        assertEquals(lista, resultado);

        verify(maquinaDao).encontrarMaquinaPorID(1);
        verify(stockDao).listarStockMaquina(1);
    }

    @Test
    void deberiaDevolverListaVaciaSiNoHayStock() {

        Maquina m = new Maquina(1, "M1", 0.0, 0.0);

        when(maquinaDao.encontrarMaquinaPorID(1))
                .thenReturn(Optional.of(m));

        when(stockDao.listarStockMaquina(1))
                .thenReturn(Collections.emptyList());

        List<Stock> resultado = gestor.obtenerInventario(1);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deberiaLanzarExcepcionSiMaquinaNoExiste() {

        when(maquinaDao.encontrarMaquinaPorID(999))
                .thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> {
            gestor.obtenerInventario(999);
        });

        verify(stockDao, never()).listarStockMaquina(anyInt());
    }
}
