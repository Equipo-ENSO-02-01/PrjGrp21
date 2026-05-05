package dao;

import modelo.Maquina;
import java.util.List;
import java.util.Optional;

public interface MaquinaDao {
    /**
     * Registra una nueva máquina en el sistema.
     * @param maquina El objeto Maquina que se desea registrar. El ID de la máquina debe ser único.
     */
    void registrarMaquina(Maquina maquina);

     /**
     * Busca una máquina por su ID.
     * @param id El ID de la máquina a buscar.
     * @return Un Optional que contiene la máquina encontrada, o vacío si no se encuentra ninguna máquina con el ID proporcionado.
     */
    Optional<Maquina> encontrarMaquinaPorID(int id);
    
    /**
     * Lista todas las máquinas registradas en el sistema.
     * @return Una lista de objetos Maquina. Si no hay máquinas registradas, devuelve una lista vacía.
     */
    List<Maquina> listarMaquinas();

    /**
     * Elimina la máquina con id igual al introducido
     * @param id
     */
    public void eliminarMaquina(int id);
}
