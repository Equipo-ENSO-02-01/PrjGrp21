package dao;

import modelo.Stock;
import java.util.List;

public interface StockDao {
    List<Stock> listarStockMaquina(int maquinaId);
    void nuevoStock(Stock stock);
    void actualizarStock(Stock stock);
}
