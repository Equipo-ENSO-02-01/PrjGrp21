package dao.impl;

import modelo.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HistorialDaoImplTest {
	
	private HistorialDaoImpl historialDao;
	private Maquina maquina;
	private Maquina maquina2;
	private Producto producto;
	
	@BeforeEach
	void setUp() {
	    historialDao = new HistorialDaoImpl();
	    maquina = new Maquina(1, "M1", 0.0, 0.0);
	    maquina2 = new Maquina(2, "M2", 0.0, 0.0);
	    producto = new Producto(1, "Agua");
	}
	
	//ConsultarHistorial
	@Test
	void consultarHistorial_devuelveTodosLosRegistros() {
	    Historial h1 = new Historial(maquina, producto, 3);
	    Historial h2 = new Historial(maquina, producto, 5);
	
	    historialDao.añadirHistorial(h1);
	    historialDao.añadirHistorial(h2);
	
	    List<Historial> resultado = historialDao.consultarHistorial();
	
	    assertEquals(2, resultado.size());
	    assertTrue(resultado.contains(h1));
	    assertTrue(resultado.contains(h2));
	    assertAll(
	    	    () -> assertSame(h1, resultado.get(0)),
	    	    () -> assertSame(h2, resultado.get(1))
	    	);
	}
	
	//ConsultarHistorialMaquina
	@Test
	void consultarHistorialMaquina_conRegistros() {
	    Historial h1 = new Historial(maquina, producto, 3);
	    Historial h2 = new Historial(maquina2, producto, 5);
	
	    historialDao.añadirHistorial(h1);
	    historialDao.añadirHistorial(h2);
	
	    List<Historial> resultado = historialDao.consultarHistorialMaquina(1);
	
	    assertAll(
	    		() -> assertEquals(1, resultado.size()),
	    		() -> assertTrue(resultado.contains(h1)),
	    		() -> assertSame(h1, resultado.get(0)),
	    		() -> assertFalse(resultado.contains(h2))
	    );
	}
	
	@Test
	void consultarHistorialMaquina_sinRegistros() {
	    List<Historial> resultado = historialDao.consultarHistorialMaquina(999);
	    assertTrue(resultado.isEmpty());
	}
	
	//ConsultarStock
    @Test
    void consultarHistorialStock_listaVacia_retornaListaVacia() {
        List<Historial> resultado = historialDao.consultarHistorialStock(1, 10);

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }

    @Test
    void consultarHistorialStock_ambasCoincidencias_retornaHistorial() {
        Historial h = new Historial(maquina, producto, 10);
        historialDao.añadirHistorial(h);

        List<Historial> resultado = historialDao.consultarHistorialStock(1, 1);

        assertEquals(1, resultado.size());
        assertSame(h, resultado.get(0));
    }
    
 
    @Test
    void consultarHistorialStock_maquinaCoincideProductoEnOtroHistorial_retornaVacio() {
        Historial h1 = new Historial(maquina, producto, 20);
        Historial h2 = new Historial(maquina2, producto, 12);
        
        historialDao.añadirHistorial(h1);
        historialDao.añadirHistorial(h2);

        List<Historial> resultado = historialDao.consultarHistorialStock(1, 2);

        assertTrue(resultado.isEmpty());
    }
    
    @Test
    void consultarHistorialStock_multiplesCoincidencias_retornaTodas() {
        Historial h1 = new Historial(maquina, producto, 10);
        Historial h2 = new Historial(maquina, producto, 20);

        historialDao.añadirHistorial(h1);
        historialDao.añadirHistorial(h2);

        List<Historial> resultado = historialDao.consultarHistorialStock(1, 1);

        assertEquals(2, resultado.size());
        assertTrue(resultado.containsAll(List.of(h1, h2)));
    }

    @Test
    void consultarHistorialStock_resultadoNuncaEsNull() {
        List<Historial> resultado = historialDao.consultarHistorialStock(1, 10);

        assertNotNull(resultado);
    }
}