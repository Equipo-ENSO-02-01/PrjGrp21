package servicio;

import dao.MaquinaDao;
import dao.StockDao;
import dao.ProductoDao;
import dao.HistorialDao;
import modelo.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.*;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class  GestorTest {

    @Mock
    private StockDao stockDao;

    @Mock
    private MaquinaDao maquinaDao;

    @Mock
    private ProductoDao productoDao;

    @Mock
    private HistorialDao historialDao;

    private Gestor gestor;
    private Maquina m;
    private Producto producto;

    @BeforeEach
    void setUp() {
        gestor = new Gestor(stockDao, maquinaDao, productoDao, historialDao);
        m = new Maquina(1, "M1", 0.0, 0.0);
        producto = new Producto(1, "Agua");
    }
    
    //CAJA NEGRA
    //obtenerInventario
    @Test
    void deberiaDevolverInventarioSiMaquinaExiste() {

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

        assertThrows(NoSuchElementException.class, 
        		() -> gestor.obtenerInventario(999));

        verify(maquinaDao).encontrarMaquinaPorID(999);
        verify(stockDao, never()).listarStockMaquina(anyInt());
    }
    
    //fechaLimiteReposicion
    @Test
    void sinHistorial_devuelveLocalDateMax() {
        Stock stock = new Stock(m, producto, 5, 10);
        List<Historial> lista = new ArrayList<>();

        when(historialDao.consultarHistorialStock(1, 1))
            .thenReturn(lista);

        assertEquals(LocalDate.MAX, gestor.fechaLimiteReposicion(stock));
        
        verify(historialDao).consultarHistorialStock(1, 1);
    }

    @Test
    void conHistorial_stockSuficiente_devuelveFechaFutura() {
        Stock stock = new Stock(m, producto, 10, 20);	//Se espera que el stock sea suficiente para hoy +`4 días -> Consumo aproximado de 2 uds/día

        Historial h1 = mock(Historial.class);
        Historial h2 = mock(Historial.class);
        LocalDate hoy = LocalDate.now();

        when(h1.getUnidadesVendidas()).thenReturn(2);
        when(h1.getFecha()).thenReturn(hoy);
        when(h2.getUnidadesVendidas()).thenReturn(2);
        when(h2.getFecha()).thenReturn(hoy.minusDays(1));

        when(historialDao.consultarHistorialStock(1, 1))
            .thenReturn(List.of(h1, h2));

        assertEquals(hoy.plusDays(4), gestor.fechaLimiteReposicion(stock));
        
        verify(historialDao).consultarHistorialStock(1, 1);
    }

    @Test
    void conHistorial_stockParaUnDia_devuelveHoy() {
        Stock stock = new Stock(m, producto, 3, 10);	//Se espera que el stock deba reponerse hoy

        Historial h1 = mock(Historial.class);
        LocalDate hoy = LocalDate.now();

        when(h1.getUnidadesVendidas()).thenReturn(3);
        when(h1.getFecha()).thenReturn(hoy);

        when(historialDao.consultarHistorialStock(1, 1))
            .thenReturn(List.of(h1));

        assertEquals(hoy, gestor.fechaLimiteReposicion(stock));
        
        verify(historialDao).consultarHistorialStock(1, 1);
    }

    @Test
    void conHistorial_stockAgotado_devuelveAyer() {
        Stock stock = new Stock(m, producto, 1, 10);
        stock.vender(1); 	//Vender todo
        
        Historial h1 = mock(Historial.class);
        LocalDate hoy = LocalDate.now();

        when(h1.getUnidadesVendidas()).thenReturn(5);
        when(h1.getFecha()).thenReturn(hoy);

        when(historialDao.consultarHistorialStock(1, 1))
            .thenReturn(List.of(h1));

        assertEquals(hoy.minusDays(1), gestor.fechaLimiteReposicion(stock));
        
        verify(historialDao).consultarHistorialStock(1, 1);
    }
    
    //necesitaReposicion
    @Test
    void necesitaReposicion_fechaLimiteHoyOAnterior_devuelveTrue() {
        Stock stock = new Stock(m, producto, 3, 10);

        Historial h1 = mock(Historial.class);
        LocalDate hoy = LocalDate.now();

        when(h1.getUnidadesVendidas()).thenReturn(3);
        when(h1.getFecha()).thenReturn(hoy);
        
        when(historialDao.consultarHistorialStock(1, 1))
            .thenReturn(List.of(h1));

        assertTrue(gestor.necesitaReposicion(stock));
        
        verify(historialDao).consultarHistorialStock(1, 1);
    }

    @Test
    void necesitaReposicion_fechaLimiteFutura_devuelveFalse() {
        Stock stock = new Stock(m, producto, 10, 20);

        Historial h1 = mock(Historial.class);
        Historial h2 = mock(Historial.class);
        LocalDate hoy = LocalDate.now();

        when(h1.getUnidadesVendidas()).thenReturn(2);
        when(h1.getFecha()).thenReturn(hoy);
        when(h2.getUnidadesVendidas()).thenReturn(2);
        when(h2.getFecha()).thenReturn(hoy.minusDays(1));
        
        when(historialDao.consultarHistorialStock(1, 1))
            .thenReturn(List.of(h1, h2));

        assertFalse(gestor.necesitaReposicion(stock));
        
        verify(historialDao).consultarHistorialStock(1, 1);
    }
    
    //detectarReposicion
    @Test
    void detectarReposicion_maquinaNoExiste_lanzaExcepcion() {
        when(maquinaDao.encontrarMaquinaPorID(999))
            .thenReturn(Optional.empty());

        try {
            gestor.detectarReposicion(999);
            fail("Debería lanzar NoSuchElementException");
        } catch (NoSuchElementException e) {
            assertNotNull(e);
        }
        
        verify(maquinaDao).encontrarMaquinaPorID(999);
        verify(stockDao, never()).listarStockMaquina(anyInt());
    }

    @Test
    void detectarReposicion_ningunProductoNecesitaReposicion() {
        Stock stock = new Stock(m, producto, 10, 20);

        Historial h1 = mock(Historial.class);
        Historial h2 = mock(Historial.class);
        LocalDate hoy = LocalDate.now();

        when(maquinaDao.encontrarMaquinaPorID(1)).thenReturn(Optional.of(m));
        when(stockDao.listarStockMaquina(1)).thenReturn(List.of(stock));

        when(h1.getUnidadesVendidas()).thenReturn(2);
        when(h1.getFecha()).thenReturn(hoy);
        when(h2.getUnidadesVendidas()).thenReturn(2);
        when(h2.getFecha()).thenReturn(hoy.minusDays(1));
        
        when(historialDao.consultarHistorialStock(1, 1))
            .thenReturn(List.of(h1, h2));

        List<Stock> resultado = gestor.detectarReposicion(1);

        assertTrue(resultado.isEmpty());
        verify(maquinaDao).encontrarMaquinaPorID(1);
        verify(stockDao).listarStockMaquina(1);
        verify(historialDao).consultarHistorialStock(1, 1);
    }

    @Test
    void detectarReposicion_algunosNecesitanReposicion() {
        Producto producto2 = new Producto(2, "Refresco");
        Stock stockNecesita = new Stock(m, producto, 3, 10);
        Stock stockNoNecesita = new Stock(m, producto2, 10, 20);

        Historial h1 = mock(Historial.class);
        Historial h2 = mock(Historial.class);
        Historial h3 = mock(Historial.class);
        LocalDate hoy = LocalDate.now();

        when(maquinaDao.encontrarMaquinaPorID(1)).thenReturn(Optional.of(m));
        when(stockDao.listarStockMaquina(1)).thenReturn(List.of(stockNecesita, stockNoNecesita));

        //Producto 1: Consumo de 3 uds/día: Necesita reposición
        when(h1.getUnidadesVendidas()).thenReturn(3);
        when(h1.getFecha()).thenReturn(hoy);
        when(historialDao.consultarHistorialStock(1, 1)).thenReturn(List.of(h1));

        //Producto 2: Consumo de 2 uds/día: No necesita reposición
        when(h2.getUnidadesVendidas()).thenReturn(2);
        when(h2.getFecha()).thenReturn(hoy);
        when(h3.getUnidadesVendidas()).thenReturn(2);
        when(h3.getFecha()).thenReturn(hoy.minusDays(1));
        when(historialDao.consultarHistorialStock(1, 2)).thenReturn(List.of(h2, h3));

        List<Stock> resultado = gestor.detectarReposicion(1);

        assertEquals(1, resultado.size());
        assertTrue(resultado.contains(stockNecesita));
        assertFalse(resultado.contains(stockNoNecesita));
        assertNotSame(stockNecesita, stockNoNecesita);
        verify(maquinaDao).encontrarMaquinaPorID(1);
        verify(stockDao).listarStockMaquina(1);
        verify(historialDao).consultarHistorialStock(1, 1);
        verify(historialDao).consultarHistorialStock(1, 2);
    }
    
    @Test
    void detectarReposicion_timeout() {

        Stock stock = new Stock(m, producto, 10, 20);

        when(maquinaDao.encontrarMaquinaPorID(1))
            .thenReturn(Optional.of(m));

        when(stockDao.listarStockMaquina(1))
            .thenReturn(List.of(stock));

        when(historialDao.consultarHistorialStock(1, 1))
            .thenReturn(List.of());

        assertTimeout(Duration.ofMillis(100), () -> {
            gestor.detectarReposicion(1);
        });
    }
    
    //reponerMaquina

    @Test
    void testReponerMaquina_Exito_ConProductos() {
        Stock stockAReponer = new Stock(m, producto, 5, 20);
        List<Stock> listaStock = new ArrayList<>();
        listaStock.add(stockAReponer);

        when(maquinaDao.encontrarMaquinaPorID(1)).thenReturn(Optional.of(m));
        when(stockDao.listarStockMaquina(1)).thenReturn(listaStock);

        Historial ventaMasiva = new Historial(m, producto, 10);
        List<Historial> listaVentas = new ArrayList<>();
        listaVentas.add(ventaMasiva);
        when(historialDao.consultarHistorialStock(1, 1)).thenReturn(listaVentas);

        gestor.reponerMaquina(1);

        assertEquals(20, stockAReponer.getCantidad());
        assertNotEquals(5, stockAReponer.getCantidad());
        verify(stockDao).actualizarStock(stockAReponer);
    }

    @Test
    void testReponerMaquina_Exito_SinProductos() {
        Stock stockSuficiente = new Stock(m, producto, 15, 20);
        List<Stock> listaStock = new ArrayList<>();
        listaStock.add(stockSuficiente);

        when(maquinaDao.encontrarMaquinaPorID(1)).thenReturn(Optional.of(m));
        when(stockDao.listarStockMaquina(1)).thenReturn(listaStock);
        when(historialDao.consultarHistorialStock(1, 1)).thenReturn(new ArrayList<>());

        gestor.reponerMaquina(1);

        assertEquals(15, stockSuficiente.getCantidad());
        verify(stockDao, never()).actualizarStock(any());
    }

    //registrarVenta
    
    @Test
    void testRegistrarVenta_Exito() {
        Stock stockMock = new Stock(m, producto, 10, 20); 
        List<Stock> listaStock = new ArrayList<>();
        listaStock.add(stockMock);

        when(maquinaDao.encontrarMaquinaPorID(1)).thenReturn(Optional.of(m));
        when(stockDao.listarStockMaquina(1)).thenReturn(listaStock);

        gestor.registrarVenta(1, 1, 4);

        assertEquals(6, stockMock.getCantidad());
        verify(stockDao).actualizarStock(stockMock);
        verify(historialDao).añadirHistorial(any(Historial.class));
    }

    @Test
    void testRegistrarVenta_MaquinaInexistente() {
        when(maquinaDao.encontrarMaquinaPorID(999))
        .thenReturn(Optional.empty());

        Maquina m = maquinaDao.encontrarMaquinaPorID(999).orElse(null);
    		
        try {
            gestor.registrarVenta(999, 1, 4);
            fail("Debería lanzar NoSuchElementException");
        } catch (NoSuchElementException e) {
            assertNotNull(e);
        }
    
        assertNull(m);

        verify(stockDao, never()).actualizarStock(any());
        verify(historialDao, never()).añadirHistorial(any());
    }


	@Test
	void testRegistrarVenta_ProductoInexistente() {
		Producto p = null;
		
		when(maquinaDao.encontrarMaquinaPorID(1)).thenReturn(Optional.of(m));
	    when(stockDao.listarStockMaquina(1)).thenReturn(List.of());
	    
	    assertThrows(NoSuchElementException.class, () -> gestor.registrarVenta(1, 999, 4));
		assertNull(p);
	    verify(maquinaDao).encontrarMaquinaPorID(1);
	    verify(stockDao).listarStockMaquina(1);
	    verify(historialDao, never()).añadirHistorial(any());
	}
	    
	@Test
	void testRegistrarVenta_CantidadLimiteCero() {
	    assertThrows(IllegalArgumentException.class, () -> gestor.registrarVenta(1, 1, 0));
	        
	    verify(maquinaDao, never()).encontrarMaquinaPorID(anyInt());
    }

    @Test
    void testRegistrarVenta_CantidadNegativa() {
    	assertThrows(IllegalArgumentException.class, () -> gestor.registrarVenta(1, 1, -1));
        
    	verify(maquinaDao, never()).encontrarMaquinaPorID(anyInt());
    }

    @Test
    void testRegistrarVenta_StockInsuficiente() {
        Stock stockMock = new Stock(m, producto, 10, 20); 
        List<Stock> listaStock = new ArrayList<>();
        listaStock.add(stockMock);

        when(maquinaDao.encontrarMaquinaPorID(1)).thenReturn(Optional.of(m));
        when(stockDao.listarStockMaquina(1)).thenReturn(listaStock);

        assertThrows(IllegalStateException.class, () -> gestor.registrarVenta(1, 1, 11));
        assertNotEquals(9, stockMock.getCantidad());
        
        verify(maquinaDao).encontrarMaquinaPorID(anyInt());
    }

    @Test
    void testRegistrarVenta_CantidadLimiteSuperior() {
        Stock stockMock = new Stock(m, producto, 999999999, 999999999); 
        List<Stock> listaStock = new ArrayList<>();
        listaStock.add(stockMock);

        when(maquinaDao.encontrarMaquinaPorID(1)).thenReturn(Optional.of(m));
        when(stockDao.listarStockMaquina(1)).thenReturn(listaStock);

        gestor.registrarVenta(1, 1, 999999999);

        assertEquals(0, stockMock.getCantidad());
        verify(stockDao).actualizarStock(stockMock);
        verify(historialDao).añadirHistorial(any(Historial.class));
    }

    @Test
    void testRegistrarVenta_CantidadLimiteSuperiorExcedido() {
        Stock stockMock = new Stock(m, producto, 999999999, 999999999); 
        List<Stock> listaStock = new ArrayList<>();
        listaStock.add(stockMock);

        when(maquinaDao.encontrarMaquinaPorID(1)).thenReturn(Optional.of(m));
        when(stockDao.listarStockMaquina(1)).thenReturn(listaStock);

        assertThrows(IllegalArgumentException.class, () -> gestor.registrarVenta(1, 1, 1000000000));

        verify(maquinaDao).encontrarMaquinaPorID(1);
        verify(stockDao).listarStockMaquina(1);
        verify(stockDao, never()).actualizarStock(any());
        verify(historialDao, never()).añadirHistorial(any());
    }
    
    @Test
    void registrarVenta_timeoutPreemptively() {

        Stock stock = new Stock(m, producto, 10, 20);

        when(maquinaDao.encontrarMaquinaPorID(1))
            .thenReturn(Optional.of(m));

        when(stockDao.listarStockMaquina(1))
            .thenReturn(List.of(stock));

        assertTimeoutPreemptively(Duration.ofMillis(100), () -> {
            gestor.registrarVenta(1, 1, 2);
        });
    }
    
    @Test
	void registrarStock_seAnadeCorrectamente() {
	    Stock stock = new Stock(m, producto, 5, 10);

	    gestor.registrarStock(stock);

	    verify(stockDao).nuevoStock(stock);
	}
    
    //CAJA BLANCA
    
    //detectarReposicion
    @Test
    void detectarReposicion_maquinaNoExiste_CB() {
	    	 when(maquinaDao.encontrarMaquinaPorID(999))
	         .thenReturn(Optional.empty());
	
	     assertThrows(NoSuchElementException.class,
	         () -> gestor.detectarReposicion(999));
	
	     verify(maquinaDao).encontrarMaquinaPorID(999);
	     verify(stockDao, never()).listarStockMaquina(anyInt());
	}
    
    @Test
    void detectarReposicion_capacidadMaximaCero_noSeAnade() {
        Stock stockMock = mock(Stock.class);
        when(stockMock.getCapacidadMaxima()).thenReturn(0);

        when(maquinaDao.encontrarMaquinaPorID(1)).thenReturn(Optional.of(m));
        when(stockDao.listarStockMaquina(1)).thenReturn(List.of(stockMock));

        List<Stock> resultado = gestor.detectarReposicion(1);

        assertTrue(resultado.isEmpty());
        verify(maquinaDao).encontrarMaquinaPorID(1);
        verify(stockDao).listarStockMaquina(1);
        verify(historialDao, never()).consultarHistorialStock(anyInt(), anyInt());
    }
    
    @Test
    void detectarReposicion_stockVacio_devuelveListaVacia() {
        when(maquinaDao.encontrarMaquinaPorID(1))
            .thenReturn(Optional.of(m));
        when(stockDao.listarStockMaquina(1))
            .thenReturn(List.of());

        List<Stock> resultado = gestor.detectarReposicion(1);

        assertTrue(resultado.isEmpty());
        verify(maquinaDao).encontrarMaquinaPorID(1);
        verify(stockDao).listarStockMaquina(1);
        verify(historialDao, never()).consultarHistorialStock(anyInt(), anyInt());
    }
    
    @Test
    void detectarReposicion_ningunProductoNecesitaReposicion_devuelveListaVacia() {
	    Stock stock = new Stock(m, producto, 10, 20);
		
	    Historial h1 = mock(Historial.class);
	    Historial h2 = mock(Historial.class);
	    LocalDate hoy = LocalDate.now();
	
	    when(maquinaDao.encontrarMaquinaPorID(1)).thenReturn(Optional.of(m));
	    when(stockDao.listarStockMaquina(1)).thenReturn(List.of(stock));
	
	    when(h1.getUnidadesVendidas()).thenReturn(2);
	    when(h1.getFecha()).thenReturn(hoy);
	    when(h2.getUnidadesVendidas()).thenReturn(2);
	    when(h2.getFecha()).thenReturn(hoy.minusDays(1));
	    
	    when(historialDao.consultarHistorialStock(1, 1))
	        .thenReturn(List.of(h1, h2));
	
	    List<Stock> resultado = gestor.detectarReposicion(1);
	
	    assertTrue(resultado.isEmpty());
	    verify(maquinaDao).encontrarMaquinaPorID(1);
	    verify(stockDao).listarStockMaquina(1);
	    verify(historialDao).consultarHistorialStock(1, 1);
    }

    @Test
    void detectarReposicion_NecesitanReposicion_devuelveListaNoVacia() {
    		Producto producto2 = new Producto(2, "Refresco");
        Stock stockNecesita = new Stock(m, producto, 3, 10);
        Stock stockNoNecesita = new Stock(m, producto2, 10, 20);

        Historial h1 = mock(Historial.class);
        Historial h2 = mock(Historial.class);
        Historial h3 = mock(Historial.class);
        LocalDate hoy = LocalDate.now();

        when(maquinaDao.encontrarMaquinaPorID(1)).thenReturn(Optional.of(m));
        when(stockDao.listarStockMaquina(1)).thenReturn(List.of(stockNecesita, stockNoNecesita));

        //Producto 1: Consumo de 3 uds/día: Necesita reposición
        when(h1.getUnidadesVendidas()).thenReturn(3);
        when(h1.getFecha()).thenReturn(hoy);
        when(historialDao.consultarHistorialStock(1, 1)).thenReturn(List.of(h1));

        //Producto 2: Consumo de 2 uds/día: No necesita reposición
        when(h2.getUnidadesVendidas()).thenReturn(2);
        when(h2.getFecha()).thenReturn(hoy);
        when(h3.getUnidadesVendidas()).thenReturn(2);
        when(h3.getFecha()).thenReturn(hoy.minusDays(1));
        when(historialDao.consultarHistorialStock(1, 2)).thenReturn(List.of(h2, h3));

        List<Stock> resultado = gestor.detectarReposicion(1);

        assertAll(
        		() -> assertEquals(1, resultado.size()),
        		() -> assertTrue(resultado.contains(stockNecesita)),
        		() -> assertFalse(resultado.contains(stockNoNecesita)),
        		() -> assertNotSame(stockNecesita, stockNoNecesita)
        	);
        
        verify(maquinaDao).encontrarMaquinaPorID(1);
        verify(stockDao).listarStockMaquina(1);
        verify(historialDao).consultarHistorialStock(1, 1);
        verify(historialDao).consultarHistorialStock(1, 2);
    }

    @Test
    void detectarReposicion_todosNecesitanReposicion_devuelveTodos() {
        Producto producto2 = new Producto(2, "Refresco");
        Stock stock1 = new Stock(m, producto, 3, 10);
        Stock stock2 = new Stock(m, producto2, 3, 10);

        Historial h1 = mock(Historial.class);
        Historial h2 = mock(Historial.class);
        LocalDate hoy = LocalDate.now();

        when(maquinaDao.encontrarMaquinaPorID(1)).thenReturn(Optional.of(m));
        when(stockDao.listarStockMaquina(1)).thenReturn(List.of(stock1, stock2));

        when(h1.getUnidadesVendidas()).thenReturn(3);
        when(h1.getFecha()).thenReturn(hoy);
        when(historialDao.consultarHistorialStock(1, 1)).thenReturn(List.of(h1));

        when(h2.getUnidadesVendidas()).thenReturn(3);
        when(h2.getFecha()).thenReturn(hoy);
        when(historialDao.consultarHistorialStock(1, 2)).thenReturn(List.of(h2));

        List<Stock> resultado = gestor.detectarReposicion(1);

        assertAll(
        		() -> assertEquals(2, resultado.size()),
        		() -> assertTrue(resultado.contains(stock1)),
        		() -> assertTrue(resultado.contains(stock2)),
        		() -> assertNotSame(stock1, stock2)
        	);
        verify(maquinaDao).encontrarMaquinaPorID(1);
        verify(stockDao).listarStockMaquina(1);
        verify(historialDao).consultarHistorialStock(1, 1);
        verify(historialDao).consultarHistorialStock(1, 2);
    }

    // CAJA BLANCA
    
    @Test
    void calcularConsumoDiario_historialVacio_devuelveCero() {
        when(historialDao.consultarHistorialStock(1, 1))
            .thenReturn(List.of());

        assertEquals(LocalDate.MAX, gestor.fechaLimiteReposicion(
            new Stock(m, producto, 5, 10)));

        verify(historialDao).consultarHistorialStock(1, 1);
    }

    @Test
    void calcularConsumoDiario_ceroUnidades_devuelveCero() {
        Historial h1 = mock(Historial.class);
        when(h1.getUnidadesVendidas()).thenReturn(0);

        when(historialDao.consultarHistorialStock(1, 1))
            .thenReturn(List.of(h1));

        assertEquals(LocalDate.MAX, gestor.fechaLimiteReposicion(
            new Stock(m, producto, 5, 10)));

        verify(historialDao).consultarHistorialStock(1, 1);
    }

    @Test
    void calcularConsumoDiario_listaNoVaciaForNoEjecuta() {
        Stock stock = new Stock(m, producto, 5, 10);
        
        List<Historial> listaMock = mock(List.class);
        when(listaMock.isEmpty()).thenReturn(false);
        when(listaMock.iterator()).thenReturn(Collections.emptyIterator());
        when(historialDao.consultarHistorialStock(1, 1))
            .thenReturn(listaMock);

        assertEquals(LocalDate.MAX, gestor.fechaLimiteReposicion(stock));

        verify(historialDao).consultarHistorialStock(1, 1);
    }

    @Test
    void calcularConsumoDiario_unDia_devuelveTotal() {
        Stock stock = new Stock(m, producto, 5, 10);
        Historial h1 = mock(Historial.class);
        LocalDate hoy = LocalDate.now();

        when(h1.getUnidadesVendidas()).thenReturn(5);
        when(h1.getFecha()).thenReturn(hoy);
        when(historialDao.consultarHistorialStock(1, 1))
            .thenReturn(List.of(h1));

        assertEquals(hoy, gestor.fechaLimiteReposicion(stock));

        verify(historialDao).consultarHistorialStock(1, 1);
    }

    @Test
    void calcularConsumoDiario_variosDias_devuelvePromedio() {
        Stock stock = new Stock(m, producto, 10, 20);
        Historial h1 = mock(Historial.class);
        Historial h2 = mock(Historial.class);
        LocalDate hoy = LocalDate.now();

        when(h1.getUnidadesVendidas()).thenReturn(4);
        when(h1.getFecha()).thenReturn(hoy);
        when(h2.getUnidadesVendidas()).thenReturn(6);
        when(h2.getFecha()).thenReturn(hoy.minusDays(1));
        when(historialDao.consultarHistorialStock(1, 1))
            .thenReturn(List.of(h1, h2));

        assertEquals(hoy.plusDays(1), gestor.fechaLimiteReposicion(stock));

        verify(historialDao).consultarHistorialStock(1, 1);
    }


    //CAJA BLANCA (IAGO)

    //reponerMaquina

    // IF: SI
    @Test
    void reponerMaquina_stockActualVacio_returnInmediato() {
        when(maquinaDao.encontrarMaquinaPorID(1)).thenReturn(Optional.of(m));
        when(stockDao.listarStockMaquina(1)).thenReturn(List.of()); //Como no tiene stock -> entra al return

        gestor.reponerMaquina(1);

        verify(stockDao, never()).actualizarStock(any());
    }

    // FOR: NO
    @Test
    void reponerMaquina_nadaNecesitaReposicion_FOR() {
        Stock stock = new Stock(m, producto, 5, 10);

        when(maquinaDao.encontrarMaquinaPorID(1)).thenReturn(Optional.of(m));
        when(stockDao.listarStockMaquina(1))
                .thenReturn(List.of(stock))             // primera llamada: stockActual no vacío
                .thenReturn(List.of());                 // segunda llamada (dentro de detectarReposicion): aReponer vacío

        gestor.reponerMaquina(1);

        verify(stockDao, never()).actualizarStock(any());
    }

    // FOR: SI, PRIMER IF: NO
    @Test
    void reponerMaquina_cantidadIgualACapacidadMaxima() {
        Stock stock = new Stock(m, producto, 10, 10);

        when(maquinaDao.encontrarMaquinaPorID(1)).thenReturn(Optional.of(m));
        when(stockDao.listarStockMaquina(1)).thenReturn(List.of(stock));

        Historial h1 = mock(Historial.class);
        LocalDate hoy = LocalDate.now();

        when(h1.getUnidadesVendidas()).thenReturn(10);
        when(h1.getFecha()).thenReturn(hoy);
        when(historialDao.consultarHistorialStock(1, 1)).thenReturn(List.of(h1));

        gestor.reponerMaquina(1);

        verify(stockDao, never()).actualizarStock(any());
    }

    @Test
    void reponerMaquina_stockNoEstaEnLista() {
        Stock stock = new Stock(m, producto, 3, 10);

        Historial h1 = mock(Historial.class);
        LocalDate hoy = LocalDate.now();

        when(maquinaDao.encontrarMaquinaPorID(1)).thenReturn(Optional.of(m));
        when(stockDao.listarStockMaquina(1))
                .thenReturn(List.of(stock))     // primera llamada: para listarStockMaquina
                .thenReturn(List.of(stock))     // segunda llamada: para detectarReposicion
                .thenReturn(List.of());         //segunda llamada: contains devuelve false (forzarlo porque sino creo que es imposible)

        when(h1.getUnidadesVendidas()).thenReturn(3);
        when(h1.getFecha()).thenReturn(hoy);
        when(historialDao.consultarHistorialStock(1, 1)).thenReturn(List.of(h1));

        gestor.reponerMaquina(1);

        verify(stockDao, never()).actualizarStock(any());
    }

    @Test
    void reponerMaquina_ambosIfTrue() {
        Stock stock = new Stock(m, producto, 3, 10);

        Historial h1 = mock(Historial.class);
        LocalDate hoy = LocalDate.now();

        when(maquinaDao.encontrarMaquinaPorID(1)).thenReturn(Optional.of(m));
        when(stockDao.listarStockMaquina(1)).thenReturn(List.of(stock));

        when(h1.getUnidadesVendidas()).thenReturn(3);
        when(h1.getFecha()).thenReturn(hoy);
        when(historialDao.consultarHistorialStock(1, 1)).thenReturn(List.of(h1));

        gestor.reponerMaquina(1);

        verify(stockDao).actualizarStock(stock);
        assertEquals(10, stock.getCantidad());
    }


    @Test
    void registrarVenta_cantidadNegativa_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> gestor.registrarVenta(1, 1, -5));

        verify(maquinaDao, never()).encontrarMaquinaPorID(anyInt());
    }


    @Test
    void registrarVenta_cantidadCero_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> gestor.registrarVenta(1, 1, 0));

        verify(maquinaDao, never()).encontrarMaquinaPorID(anyInt());
    }


    @Test
    void registrarVenta_maquinaNoExiste_lanzaExcepcion() {
        when(maquinaDao.encontrarMaquinaPorID(999))
                .thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> gestor.registrarVenta(999, 1, 2));

        verify(stockDao, never()).listarStockMaquina(anyInt());
    }


    @Test
    void registrarVenta_listaStocksVacia_lanzaExcepcion() {
        when(maquinaDao.encontrarMaquinaPorID(1))
                .thenReturn(Optional.of(m));
        when(stockDao.listarStockMaquina(1))
                .thenReturn(List.of());

        assertThrows(NoSuchElementException.class,
                () -> gestor.registrarVenta(1, 1, 2));

        verify(maquinaDao).encontrarMaquinaPorID(1);
        verify(stockDao).listarStockMaquina(1);
        verify(stockDao, never()).actualizarStock(any());
        verify(historialDao, never()).añadirHistorial(any());
    }

    @Test
    void registrarVenta_productoEncontrado_ventaOk() {
        Stock s = new Stock(m, producto, 10, 20);

        when(maquinaDao.encontrarMaquinaPorID(1))
                .thenReturn(Optional.of(m));
        when(stockDao.listarStockMaquina(1))
                .thenReturn(List.of(s));

        gestor.registrarVenta(1, 1, 2);

        assertNotEquals(10, s.getCantidad());
        verify(stockDao).actualizarStock(s);
        verify(historialDao).añadirHistorial(any(Historial.class));
    }


    @Test
    void registrarVenta_productoNoExiste_lanzaExcepcion() {
        Producto otro = new Producto(2, "Refresco");
        Stock s = new Stock(m, otro, 10, 20);

        when(maquinaDao.encontrarMaquinaPorID(1))
                .thenReturn(Optional.of(m));
        when(stockDao.listarStockMaquina(1))
                .thenReturn(List.of(s));

        assertThrows(NoSuchElementException.class,
                () -> gestor.registrarVenta(1, 1, 2));

        verify(stockDao, never()).actualizarStock(any());
        verify(historialDao, never()).añadirHistorial(any());
    }
}
