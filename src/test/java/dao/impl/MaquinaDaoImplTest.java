package dao.impl;

import dao.MaquinaDao;

import modelo.Maquina;
import modelo.Producto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import servicio.Gestor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

public class MaquinaDaoImplTest {

	private MaquinaDao maquinaDao;
    private Maquina m;

    @BeforeEach
    void setUp() {
        maquinaDao = new MaquinaDaoImpl();
        m = new Maquina(1, "M1", 0.0, 0.0);
    }

    //registrarMaquina
    @Test
    void registrarMaquina_anadirALista() {
        maquinaDao.registrarMaquina(m);

        List<Maquina> lista = maquinaDao.listarMaquinas();
        assertTrue(lista.contains(m));
    }
    
    @Test
    void deberiaDevolverListaVaciaSiNoHayMaquinas() {

        List<Maquina> resultado = maquinaDao.listarMaquinas();

        assertNotNull(resultado);
        assertEquals(0, resultado.size());
    }

    @Test
    void deberiaDevolverTodasLasMaquinasRegistradas() {

        maquinaDao.registrarMaquina(new Maquina(1, "Maquina Norte", 43.0, -2.0));
        maquinaDao.registrarMaquina(new Maquina(2, "Maquina Sur",   41.0, -3.0));
        maquinaDao.registrarMaquina(new Maquina(3, "Maquina Este",  40.5, -1.5));

        List<Maquina> resultado = maquinaDao.listarMaquinas();

        assertEquals(3, resultado.size());
        assertTrue(resultado.stream().anyMatch(m -> m.getId() == 1));
        assertTrue(resultado.stream().anyMatch(m -> m.getId() == 2));
        assertTrue(resultado.stream().anyMatch(m -> m.getId() == 3));
    }
    
    @Test
    void deberiaEliminarMaquinaSiExiste() {

        Maquina m1 = new Maquina(1, "M1", 0, 0);
        Maquina m2 = new Maquina(2, "M2", 0, 0);

        maquinaDao.registrarMaquina(m1);
        maquinaDao.registrarMaquina(m2);

        maquinaDao.eliminarMaquina(1);

        List<Maquina> resultado = maquinaDao.listarMaquinas();

        assertEquals(1, resultado.size());
        assertEquals(2, resultado.get(0).getId());
    }

    @Test
    void noDeberiaCambiarListaSiIdNoExiste() {

        Maquina m1 = new Maquina(1, "M1", 0, 0);

        maquinaDao.registrarMaquina(m1);

        maquinaDao.eliminarMaquina(99);

        List<Maquina> resultado = maquinaDao.listarMaquinas();

        assertEquals(1, resultado.size());
    }

    @Test
    void noDeberiaFallarsiListaEstaVacia() {

        maquinaDao.eliminarMaquina(1);

        List<Maquina> resultado = maquinaDao.listarMaquinas();

        assertTrue(resultado.isEmpty());
    }
    
    @Test
    void deberiaEncontrarMaquinaPorIDSiExiste() {
        maquinaDao.registrarMaquina(m);

        java.util.Optional<Maquina> resultado = maquinaDao.encontrarMaquinaPorID(1);

        assertTrue(resultado.isPresent());
        assertEquals(1, resultado.get().getId());
    }

    @Test
    void deberiaDevolverOptionalVacioSiMaquinaNoExiste() {
        maquinaDao.registrarMaquina(m);

        java.util.Optional<Maquina> resultado = maquinaDao.encontrarMaquinaPorID(99);

        assertTrue(resultado.isEmpty());
    }
}
