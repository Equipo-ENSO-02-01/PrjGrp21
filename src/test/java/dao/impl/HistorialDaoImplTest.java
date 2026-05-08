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
	}
	
	@Test
	void consultarHistorialMaquina_conRegistros() {
	    Historial h1 = new Historial(maquina, producto, 3);
	    Historial h2 = new Historial(maquina2, producto, 5);
	
	    historialDao.añadirHistorial(h1);
	    historialDao.añadirHistorial(h2);
	
	    List<Historial> resultado = historialDao.consultarHistorialMaquina(1);
	
	    assertEquals(1, resultado.size());
	    assertTrue(resultado.contains(h1));
	    assertFalse(resultado.contains(h2));
	}
	
	@Test
	void consultarHistorialMaquina_sinRegistros() {
	    List<Historial> resultado = historialDao.consultarHistorialMaquina(999);
	    assertTrue(resultado.isEmpty());
	}
}