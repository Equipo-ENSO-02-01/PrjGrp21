package dao.impl;

import dao.HistorialDao;
import modelo.Historial;
import java.util.ArrayList;
import java.util.List;

public class HistorialDaoImpl implements HistorialDao {
    private final List<Historial> lista = new ArrayList<>();

    /**
     * Añade un registro al historial. No se comprueba si ya existe o no.
     * @param h
     */
    public void añadirHistorial(Historial h) {
        lista.add(h);
    }
    
    /**
     * Devuelve el historial de un producto en una máquina dada por sus IDs. Si no hay, devuelve lista vacía.
     * @param maquinaId
     * @param productoId
     * @return lista de historial del producto en la máquina
     */
    public List<Historial> consultarHistorialStock(int maquinaId, int productoId) {
        List<Historial> resultado = new ArrayList<>();
        for (Historial h : lista) {
            if (h.getMaquina().getId() == maquinaId &&
                h.getProducto().getId() == productoId) {
                resultado.add(h);
            }
        }
        return resultado;
    }
    
    public List<Historial> consultarHistorial() {
        return lista;
    }
    
    public List<Historial> consultarHistorialMaquina(int maquinaId) {
        List<Historial> resultado = new ArrayList<>();
        for (Historial h : lista) {
            if (h.getMaquina().getId() == maquinaId) {
                resultado.add(h);
            }
        }
        return resultado;
    }
}