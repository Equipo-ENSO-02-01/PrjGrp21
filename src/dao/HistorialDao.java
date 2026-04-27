package dao;

import modelo.Historial;
import java.util.List;

public interface HistorialDao {
    void añadirHistorial(Historial h);
    public List<Historial> consultarHistorialStock(int maquinaId, int productoId);
}
