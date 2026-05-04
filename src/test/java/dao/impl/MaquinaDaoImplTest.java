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

<<<<<<< HEAD
<<<<<<< HEAD
	private MaquinaDao maquinaDao;
=======
    private MaquinaDao maquinaDao;
>>>>>>> 89b04ee675d53dd7d36265ab5f81b2d72ad7f9ad
=======
    private MaquinaDao maquinaDao;
>>>>>>> 0029556a733520bb428359eaae61a3e1df8f5556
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
}
