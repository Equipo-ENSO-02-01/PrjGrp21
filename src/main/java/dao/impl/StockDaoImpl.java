package dao.impl;

import dao.StockDao;
import modelo.Stock;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class StockDaoImpl implements StockDao {
    private final List<Stock> lista = new ArrayList<>();

    /**
     * Lista el stock de todos los productos de una máquina dada por su ID. Si no hay, devuelve lista vacía.
     * @param maquinaId
     * @return lista de stock de la máquina
     */
    @Override
    public List<Stock> listarStockMaquina(int maquinaId) {
        List<Stock> resultado = new ArrayList<>();
        for (Stock s : lista) {
            if (s.getMaquina().getId() == maquinaId) {
                resultado.add(s);
            }
        }
        return resultado;
    }
    
    @Override
    public void nuevoStock(Stock stock) {
        lista.add(stock);
    }

    /**
     * Actualiza el stock de un producto en una máquina al valor indicado. Si no existe, lanza NoSuchElementException.
     * @param stock
     */
    @Override
    public void actualizarStock(Stock stock) {
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getMaquina().getId() == stock.getMaquina().getId() &&
                lista.get(i).getProducto().getId() == stock.getProducto().getId()) {
                lista.set(i, stock);
                return;
            }
        }
        throw new NoSuchElementException();
    }
}