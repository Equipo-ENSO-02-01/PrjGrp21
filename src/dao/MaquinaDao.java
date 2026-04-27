package dao;

import modelo.Maquina;

public interface MaquinaDao {
    /**
     * Registra una nueva máquina en el sistema.
     * @param maquina El objeto Maquina que se desea registrar. El ID de la máquina debe ser único.
     */
    void registrarMaquina(Maquina maquina);
}
