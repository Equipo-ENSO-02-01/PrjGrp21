package dao;

import modelo.Historial;
import java.util.List;

public interface HistorialDao {
    public List<Historial> consultarHistorialStock(int maquinaId, int productoId);
}
