package dao;

import modelo.Maquina;
import java.util.List;

public interface MaquinaDao {
    /**
     * Registra una nueva máquina en el sistema.
     * @param maquina El objeto Maquina que se desea registrar. El ID de la máquina debe ser único.
     */
    void registrarMaquina(Maquina maquina);
    
    /**
     * Lista todas las máquinas registradas en el sistema.
     * @return Una lista de objetos Maquina. Si no hay máquinas registradas, devuelve una lista vacía.
     */
    List<Maquina> listarMaquinas();

}
