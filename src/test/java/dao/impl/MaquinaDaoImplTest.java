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
import static org.mockito.Mockito.verify;

public class MaquinaDaoImplTest {
    @Mock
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

        verify(maquinaDao).registrarMaquina(m);
    }
}
